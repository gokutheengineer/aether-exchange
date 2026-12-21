# One entry point for the whole project. `make` lists the commands.
#   make <verb>                every module        make test
#   make <module>/<verb>       one module          make core/test
#   ONLY=<part>                one part of it      make core/test ONLY=OrderStoreTest
# Each module's Makefile has the same verbs; `make <module>/help` lists its own.

MODULES    := core trader
core_DIR   := core
trader_DIR := ../aether-trader

.DEFAULT_GOAL := help
.PHONY: help build test check fmt clean FORCE $(MODULES)

each = for d in $(foreach m,$(MODULES),$($(m)_DIR)); do $(MAKE) --no-print-directory -C $$d $(1) || exit 1; done

help: ## List the commands
	@awk -F':.*## ' '/^[a-z-]+:.*## /{printf "  make %-22s %s\n", $$1, $$2}' $(MAKEFILE_LIST)
	@printf "  make %-22s %s\n" "<module>/<verb>" "One module: $(MODULES)" "<module>/help" "That module's commands" "... ONLY=<part>" "One test, class, target or program"

build: ## Build every module
	@$(call each,build)

test: ## Run every module's tests
	@$(call each,test)

check: ## Format check, lint and tests in every module
	@$(call each,check)

fmt: ## Format every module in place
	@$(call each,fmt)

clean: ## Delete build outputs everywhere
	@$(call each,clean)

# make core/test -> make -C core test (FORCE: core/build is also a real directory)
$(foreach m,$(MODULES),$(eval $(m)/%: FORCE ; @$$(MAKE) --no-print-directory -C $($(m)_DIR) $$*))

# make core -> make core/build
$(foreach m,$(MODULES),$(eval $(m): $(m)/build))
