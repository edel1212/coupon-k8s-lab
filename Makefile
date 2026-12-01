# coupon-k8s-lab 로컬 명령 모음
# 단계가 진행되면서 타깃이 늘어난다. (예: 04단계 platform, 05단계 loadtest)

NAMESPACE ?= coupon
TAG       ?= dev
SERVICES  := issue-service event-service

.DEFAULT_GOAL := help
.PHONY: help ns build deploy secrets status reset platform

help: ## 명령 목록
	@grep -E '^[a-zA-Z_-]+:.*?## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  %-10s %s\n", $$1, $$2}'

ns: ## 네임스페이스 생성 (이미 있으면 그대로)
	@kubectl create namespace $(NAMESPACE) --dry-run=client -o yaml | kubectl apply -f -

build: ## Dockerfile이 있는 서비스만 :dev 태그로 이미지 빌드
	@for s in $(SERVICES); do \
	  if [ -f services/$$s/Dockerfile ]; then \
	    echo ">> $$s:$(TAG) 빌드"; \
	    docker build -t $$s:$(TAG) services/$$s || exit 1; \
	  fi; \
	done

deploy: ns ## deploy/apps 아래 YAML 적용
	@if find deploy/apps -name '*.yaml' -o -name '*.yml' | grep -q .; then \
	  kubectl apply -n $(NAMESPACE) -R -f deploy/apps; \
	else \
	  echo "deploy/apps에 YAML이 아직 없습니다"; \
	fi

secrets: ns ## .env.local로 app-secrets Secret 생성
	@if [ -f .env.local ]; then \
	  kubectl -n $(NAMESPACE) create secret generic app-secrets \
	    --from-env-file=.env.local --dry-run=client -o yaml | kubectl apply -f -; \
	else \
	  echo ".env.local이 없습니다. cp .env.local.example .env.local 후 값을 채우세요"; \
	fi

status: ## Pod, Service 상태
	@kubectl -n $(NAMESPACE) get pods,svc -o wide

reset: ## 네임스페이스 삭제 (실험 후 초기화)
	kubectl delete namespace $(NAMESPACE) --ignore-not-found

platform: ## 설치형 도구 (04단계부터 채움)
	@echo "04단계에서 kube-prometheus-stack, Zipkin 설치 명령을 추가합니다"
