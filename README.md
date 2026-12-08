# synthetic-apps
synthetic applications used for testing, developing and evaluating odigos

## Supported Applications

### NodeJS HTTPServer

- `httpserver`: A simple HTTP server application written in NodeJS.
- `versionlatest`: The latest version of NodeJS.
- `versionminimum`: The minimum version of NodeJS odigos supports (14.0.0)
- `versionunsupported`: An unsupported version of NodeJS (12.13.0)
- `versionveryold`: A very old version of NodeJS (8.17.0)
- `envdockerfile`: Set NODE_OPTIONS in dockerfile
- `envmanifest`: Set NODE_OPTIONS in manifest

### Java HTTPServer

- `httpserver`: A simple HTTP server application written in Java (Spring Boot).
- `versionlatest`: The latest version of Java supported by the build system.
- `versionminimum`: The minimum version of Java supported by the build system.
- `envdockerfile`: Set JAVA options in Dockerfile.
- `envmanifest`: Set JAVA options in manifest.
- `claims-intake`: Spring Boot insurance claims service with a demo story for interrogation (AI-chosen custom probes across observability, security and performance), plus a load generator and a runtime "release" toggle that adds a new code path (`java/claims-intake`).
- `interrogation-blocks`: Spring Boot storefront with one endpoint per interrogation block case (latency breakdown, error breakdown, tail latency), each with one clear answer four frames below the entry span, plus a load generator (`java/interrogation-blocks`).

> **Note:** Java 8, released in 2014, is the minimum version supported by OpenTelemetry. Creating applications with older Java versions is not practical or supported, so only Java 8 and newer are included here.

### Python HTTPServer

- `httpserver`: A simple HTTP server application written in Python (Flask).
- `versionlatest`: The latest version of Python (3.x).
- `versionminimum`: The minimum version of Python odigos supports (3.8.0).
- `versionunsupported`: An unsupported version of Python (3.7.17).
- `versionveryold`: A very old version of Python.
- `envdockerfile`: Set Python options in Dockerfile.
- `envmanifest`: Set Python options in manifest.

### Golang HTTPServer

- `httpserver`: A simple HTTP server application written in Go.
- `versionlatest`: The latest version of Go (1.24.5).
- `versionminimum`: The minimum version of Go odigos supports (1.17.1).
- `versionunsupported`: An unsupported version of Go (1.16).
- `mtls-destination`: Go HTTP app plus in-cluster mTLS OTLP receiver for testing gateway client mTLS destinations (`golang/mtls-destination`).

> **Note:** Go 1.17.1 is used as the minimum version instead of 1.17.0 due to a bug in 1.17.0 that prevents odigos from detecting the correct version.

### Ruby HTTPServer

- `httpserver`: A simple HTTP server application written in Ruby (stdlib `TCPServer`).
- `versionminimum`: The minimum version of Ruby odigos supports (3.1.0).
- `versionunsupported`: An unsupported version of Ruby (3.0.0).
- `versionveryold`: A very old version of Ruby (2.7.8).

> **Note:** The app uses only the Ruby standard library, so the same source runs on every variant. `webrick` is not used because it was removed from the standard library in Ruby 3.0. Each deployment serves HTTP on port 8080 and also issues periodic outbound requests to its own Service, so both in-process and network level instrumentation have traffic to report.

> **Note:** Debian based images are used instead of alpine, because the Odigos Ruby agent ships a single gem bundle with no musl build.
