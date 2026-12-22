# Rust dataplane. make <verb> [part]
#   make build      make test book      make run
# With no Rust files yet every verb reports that and succeeds, so the module is always green.

PART := $(word 2,$(MAKECMDGOALS))
SRC  := $(shell find src -name '*.rs' 2>/dev/null)
# guard: run the command only when there are Rust files
guard = @$(if $(SRC),$(1),echo "dataplane: no Rust files yet, nothing to $@")

.DEFAULT_GOAL := help
.PHONY: help build test run check lint fmt fmt-check clean

ifneq ($(PART),)
.PHONY: $(PART)
$(PART):
	@:
endif

build:
	$(call guard,cargo build $(if $(PART),--bin $(PART)))

test:
	$(call guard,cargo test $(PART))

run:
	$(call guard,cargo run $(if $(PART),--bin $(PART)))

lint:
	$(call guard,cargo clippy --all-targets -- -D warnings)

fmt:
	$(call guard,cargo fmt)

fmt-check:
	$(call guard,cargo fmt --check)

check: fmt-check lint test

clean:
	cargo clean

help:
	@echo "dataplane (Rust): make <verb> [part]"
	@echo "  build [binary]   build everything, or one binary"
	@echo "  test [name]      all tests, or those matching a name"
	@echo "  run [binary]     run dataplane, or another binary"
	@echo "  lint             clippy, warnings are errors"
	@echo "  fmt              format the sources"
	@echo "  check            format check, lint and tests"
	@echo "  clean            delete target/"
