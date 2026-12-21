# Java core. `make` lists the commands; ONLY= picks one part.

GRADLE := ./gradlew

.DEFAULT_GOAL := help
.PHONY: help build test check fmt clean run subscriber publisher

help: ## List the commands
	@awk -F':.*## ' '/^[a-z-]+:.*## /{printf "  make %-12s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

build: ## Compile and package
	$(GRADLE) assemble

test: ## Run the tests; ONLY=OrderStoreTest or ONLY='exchange.core.*'
	$(GRADLE) test $(if $(ONLY),--tests '$(ONLY)')

check: ## Lint and all tests (Gradle check)
	$(GRADLE) check

fmt: ## Format the sources (no Java formatter configured yet)
	@echo "core: no formatter configured"

clean: ## Delete build outputs
	$(GRADLE) clean

run: ## Run the main program (exchange.Hello)
	$(GRADLE) run

subscriber: ## Run the Aeron echo subscriber
	$(GRADLE) runSubscriber

publisher: ## Run the Aeron echo publisher
	$(GRADLE) runPublisher
