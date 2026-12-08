# java-interrogation-blocks

A demo app for the three **interrogation block cases**: questions that interrogation answers in code, with no model
call. It is a small Spring Boot storefront, Tidewater Shop, with one endpoint per case. Each endpoint has one clear
answer, placed four application frames below the HTTP entry span, so a run walks down to it one round at a time.

| Case | Question | Endpoint | What the run should find |
| --- | --- | --- | --- |
| `latency_breakdown` | Where does the slowest transaction spend its time? | `GET /checkout/quote` | Most of its 235 ms is in `TaxTableLookup.resolveJurisdiction` |
| `error_breakdown` | Where do the failing requests fail? | `POST /orders` | The failures are in `StockLedger.debit` (1 order in 4), and fewer in `CardValidator.check` (1 in 10) |
| `tail_latency` | Why are some requests much slower than the rest? | `GET /search` | The tail is in `SegmentReader.readSegment`: 1 call in 12 takes 700 ms against 6 ms |

The cases do not overlap. The quote is the slowest transaction and has no tail and no errors. Orders are fast and are
the only transaction that fails. Search has a low average and the only wide tail. So a run started with a case and no
transaction picks the right endpoint by itself.

No `InstrumentationRule` ships with the app. Every span below the HTTP entry span is one an interrogation added.

## Call graph

Package `com.tidewater.shop`. Times are each method's own.

```
GET /checkout/quote                                  ~235 ms, steady
  quote.QuoteController.quote
    quote.QuoteService.buildQuote                    16 ms
      quote.PricingEngine.priceCart                  24 ms
        quote.TaxTableLookup.resolveJurisdiction     170 ms   <- latency_breakdown
      quote.ShippingEstimator.estimate               22 ms

POST /orders                                         ~20 ms, about 35% return 500
  orders.OrderController.place
    orders.OrderService.placeOrder                   3 ms
      orders.InventoryService.reserve                3 ms
        orders.StockLedger.debit                     5 ms, throws for 1 order in 4    <- error_breakdown
      orders.PaymentService.authorize                3 ms
        orders.CardValidator.check                   4 ms, throws for 1 order in 10

GET /search                                          ~20 ms, 1 in 12 takes ~700 ms
  search.SearchController.search
    search.SearchService.find                        3 ms
      search.CatalogIndex.lookup                     2 ms
        search.SegmentReader.readSegment             6 ms, or 700 ms for 1 call in 12   <- tail_latency
      search.ResultRanker.rank                       6 ms
```

How it is built, and why:

- **Four frames deep.** A run has at most 5 rounds, and each round probes one level further down: controller,
  service, the service's callees, the leaf. The fifth round measures the leaf and answers.
- **Five probes per case.** That is a run's default probe budget. The path to each answer has exactly five functions
  to probe, so do not add a callee on it without raising `max_probes`.
- **Every method burns CPU in a loop of its own.** The call graph comes from on-CPU profiles, which cannot see a
  thread that sleeps. Each loop runs for a set time, so latencies are the same on any machine.
- **Failures and slow calls come on a fixed rotation,** not at random, so every window has the same share of them.
- **Enough failures per round.** A round measures about 30 seconds, and a block does not count a transaction with
  fewer than 5 requests in it. Failed orders are a transaction of their own (`POST /orders` with status 500), so the
  failure rate and the load keep them at about 40 per round. With too few, the block hands the run to the model.
- **`-XX:CompileCommand=dontinline`** keeps every method its own frame.
- **No Spring proxies.** Classes are `@Component` or `@Service`; a proxied class shows up in profiles under another
  name than the probed method.

Each time and rate has an environment override, such as `TAX_LOOKUP_MS`, `STOCK_FAIL_EVERY` and
`COLD_SEGMENT_EVERY`. See the `Knobs` calls in each class.

## Running it

Needs a cluster with Odigos installed with `insights.interrogation.enabled=true` and `profiling.enabled=true`, and the
Depot CLI logged in.

```bash
make deploy
```

That builds the image in Depot, creates the `blocks-demo` namespace with a pull secret, deploys the app with an Odigos
`Source`, and starts the load generator (1 quote, 4 orders and 3 searches per second). Give it a few minutes of
traffic before starting an interrogation, so the call graphs and timings exist.

Start one interrogation per case on the `shop` Deployment, from the UI or the API. Allow custom instrumentation, or
the run cannot add probes and ends after its first round.

```bash
kubectl port-forward -n odigos-system svc/odigos-insights 8080:8080
```

```bash
curl -s -X POST localhost:8080/api/v1/interrogations -H 'content-type: application/json' -d '{"source":{"namespace":"blocks-demo","kind":"Deployment","name":"shop"},"case":"latency_breakdown","allow_changes":["custom_instrumentation"]}'
```

Other targets: `make loadgen-stop`, `make rollout`, `make status`, `make clean`.
