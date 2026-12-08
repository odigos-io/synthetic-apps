K8S_NAMESPACE ?= blocks-demo
PLATFORM ?= linux/amd64
DEPOT_PROJECT ?= 1q5fsx4z2g
DEPOT_REGISTRY ?= registry.depot.dev
IMAGE_TAG ?= interrogation-blocks
IMAGE ?= $(DEPOT_REGISTRY)/$(DEPOT_PROJECT):$(IMAGE_TAG)
DEPLOY_DIR := deployments/interrogation-blocks

.PHONY: build pull-secret apply rollout deploy loadgen loadgen-stop status clean

# Builds in Depot and saves the image to the project's registry.
build:
	depot build --project $(DEPOT_PROJECT) --platform $(PLATFORM) --save --save-tag $(IMAGE_TAG) \
		-f $(DEPLOY_DIR)/Dockerfile .

pull-secret:
	kubectl create namespace $(K8S_NAMESPACE) --dry-run=client -o yaml | kubectl apply -f -
	@kubectl create secret docker-registry depot-registry -n $(K8S_NAMESPACE) \
		--docker-server=$(DEPOT_REGISTRY) --docker-username=x-token \
		--docker-password="$$(depot pull-token --project $(DEPOT_PROJECT))" \
		--dry-run=client -o yaml | kubectl apply -f -
	kubectl patch serviceaccount default -n $(K8S_NAMESPACE) --type merge \
		-p '{"imagePullSecrets": [{"name": "depot-registry"}]}'

apply: pull-secret
	kubectl apply -n $(K8S_NAMESPACE) -f $(DEPLOY_DIR)/k8s.yaml
	kubectl set image -n $(K8S_NAMESPACE) deployment/shop shop=$(IMAGE)
	kubectl apply -n $(K8S_NAMESPACE) -f $(DEPLOY_DIR)/odigos-instrument.yaml

rollout:
	kubectl rollout restart deployment/shop -n $(K8S_NAMESPACE)
	kubectl rollout status deployment/shop -n $(K8S_NAMESPACE) --timeout=180s

deploy: build apply rollout loadgen

loadgen:
	kubectl apply -n $(K8S_NAMESPACE) -f $(DEPLOY_DIR)/loadgen.yaml

loadgen-stop:
	kubectl delete -n $(K8S_NAMESPACE) -f $(DEPLOY_DIR)/loadgen.yaml --ignore-not-found=true

status:
	kubectl get pods,services -n $(K8S_NAMESPACE)

clean:
	kubectl delete namespace $(K8S_NAMESPACE) --ignore-not-found=true
