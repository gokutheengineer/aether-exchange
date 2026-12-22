# Go gateways. make <verb> [part]
#   make build fix      make test fix      make run fix
# With no Go files yet every verb reports that and succeeds, so the module is always green.

PART := $(word 2,$(MAKECMDGOALS))
BIN  := bin
SRC  := $(shell find . -name '*.go' 2>/dev/null)
# guard: run the command only when there are Go files
guard = @$(if $(SRC),$(1),echo "gateways: no Go files yet, nothing to $@")

.DEFAULT_GOAL := help
.PHONY: help build test run check lint fmt fmt-check clean

ifneq ($(PART),)
.PHONY: $(PART)
$(PART):
	@:
endif

build:
	$(call guard,$(if $(PART),go build -o $(BIN)/ ./cmd/$(PART),go build ./...))

test:
	$(call guard,go test $(if $(PART),./cmd/$(PART)/...,./...))

run:
	@$(if $(PART),,echo "pick a program: make run gateways <name>, from cmd/"; exit 1)
	$(call guard,go run ./cmd/$(PART))

lint:
	$(call guard,golangci-lint run)

fmt:
	$(call guard,golangci-lint fmt)

fmt-check:
	$(call guard,golangci-lint fmt --diff)

check: fmt-check lint test

clean:
	rm -rf $(BIN)

help:
	@echo "gateways (Go): make <verb> [part]; programs live in cmd/<name>"
	@echo "  build [program]   compile everything, or build one program into bin/"
	@echo "  test [program]    all tests, or one program's"
	@echo "  run <program>     run one program"
	@echo "  lint              golangci-lint"
	@echo "  fmt               format the sources"
	@echo "  check             format check, lint and tests"
	@echo "  clean             delete bin/"
