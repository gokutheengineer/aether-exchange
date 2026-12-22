# One entry point for the whole project. `make` lists the commands.
#   make test                       every module
#   make test core                  one module
#   make test core OrderStoreTest   one part of a module

MODULES       := core gateways dataplane trader
core_DIR      := core
gateways_DIR  := gateways
dataplane_DIR := dataplane
trader_DIR    := ../aether-trader

VERBS  := build test check lint fmt clean run help
MODULE := $(word 2,$(MAKECMDGOALS))
PART   := $(word 3,$(MAKECMDGOALS))

.DEFAULT_GOAL := help
.PHONY: $(VERBS)

# The words after the verb are arguments, not targets: make them do nothing.
ifneq ($(MODULE),)
ifeq ($($(MODULE)_DIR),)
$(error unknown module '$(MODULE)'; modules: $(MODULES))
endif
.PHONY: $(MODULE) $(PART)
$(MODULE) $(PART):
	@:
endif

each = for d in $(foreach m,$(MODULES),$($(m)_DIR)); do $(MAKE) --no-print-directory -C $$d $(1) || exit 1; done
one  = $(MAKE) --no-print-directory -C $($(MODULE)_DIR) $(1) $(PART)

build test check lint fmt clean:
	@$(if $(MODULE),$(call one,$@),$(call each,$@))

run:
	@$(if $(MODULE),$(call one,run),echo "pick a module: make run <module> [program]"; exit 1)

help:
ifeq ($(MODULE),)
	@echo "make <verb> [module] [part]"
	@echo
	@echo "  verbs:    build test check lint fmt clean run help"
	@echo "  modules:  $(MODULES)"
	@echo
	@echo "  make build                     build everything"
	@echo "  make test core                 test one module"
	@echo "  make test core OrderStoreTest  run one test class"
	@echo "  make run core subscriber       run one program"
	@echo "  make help core                 what a module accepts"
else
	@$(call one,help)
endif
