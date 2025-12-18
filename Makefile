MAVEN := mvn
JAVA := java
JAR_FILE := target/benchmarks.jar
ASYNC_PROFILER := $(ASYNC_PROFILER_HOME)/bin/asprof
ASYNC_PROFILER_LIB := $(ASYNC_PROFILER_HOME)/lib/libasyncProfiler.so

PROFILE_INTERVAL := 10ms
PROFILE_CPU_OUTPUT := profile_cpu.jfr
PROFILE_WALL_OUTPUT := profile_wall.jfr

# Colors for output
RED := \033[0;31m
GREEN := \033[0;32m
YELLOW := \033[0;33m
BLUE := \033[0;34m
NC := \033[0m # No Color

.PHONY: hello help build
build: ## build jars
	@mvn clean install
run-all: build ## execute all build
	@$(JAVA) -jar $(JAR_FILE)
run-with-cpu-profiler: build ## run all with cpu profiling
	@$(JAVA) -Xmx8g \
		-agentpath:$(ASYNC_PROFILER_LIB)=start,event=cpu,file=cpu-$(PROFILE_CPU_OUTPUT) \
		-jar $(JAR_FILE) $(ARG)
run-with-wall-profiler: build ## run all with wall profiling
	@$(JAVA) -Xmx8g \
		-agentpath:$(ASYNC_PROFILER_LIB)=start,event=wall,file=cpu-$(PROFILE_WALL_OUTPUT) \
		-jar $(JAR_FILE) $(ARG)
help:  ## show help
	@echo "$(BLUE)Profiling & Benchmarking Project$(NC)"
	@echo ""
	@echo "$(GREEN)Available targets:$(NC)"
	@awk -F':|##' \
		'/^[a-zA-Z0-9_.-]+:.*##/ { printf "%-20s %s\n", $$1, $$NF }' \
		$(MAKEFILE_LIST)
	@echo ""
	@echo "$(GREEN)Environment Variables:$(NC)"
	@echo "  ASYNC_PROFILER_HOME=$(ASYNC_PROFILER_HOME)"
	@echo "  PROFILE_DURATION=$(PROFILE_DURATION)"
	@echo "  PROFILE_INTERVAL=$(PROFILE_INTERVAL)"
.DEFAULT_GOAL := help
