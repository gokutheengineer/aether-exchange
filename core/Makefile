# Java core. make <verb> [part]
#   make test OrderStoreTest      make test 'exchange.core.*'      make run subscriber

GRADLE := ./gradlew
PART   := $(word 2,$(MAKECMDGOALS))

.DEFAULT_GOAL := help
.PHONY: help build test check lint fmt clean run

ifneq ($(PART),)
.PHONY: $(PART)
$(PART):
	@:
endif

# make run <program>
RUN_       := run
RUN_hello  := run
RUN_subscriber := runSubscriber
RUN_publisher  := runPublisher

build:
	$(GRADLE) assemble

test:
	$(GRADLE) test $(if $(PART),--tests '$(PART)')

check:
	$(GRADLE) check

lint:
	@echo "core: no linter configured"

fmt:
	@echo "core: no formatter configured"

clean:
	$(GRADLE) clean

run:
	@$(if $(RUN_$(PART)),,echo "unknown program '$(PART)'; programs: subscriber publisher"; exit 1)
	$(GRADLE) $(RUN_$(PART))

help:
	@echo "core (Java): make <verb> [part]"
	@echo "  build                    compile and package"
	@echo "  test [Class or pattern]  all tests, or e.g. OrderStoreTest, 'exchange.core.*'"
	@echo "  lint                     no linter configured yet"
	@echo "  check                    lint and all tests"
	@echo "  clean                    delete build outputs"
	@echo "  run [program]            exchange.Hello, or subscriber, publisher"
