# k8s 학습 커리큘럼 — 선착순 쿠폰 발급 프로젝트

이 파일이 학습 계획의 기준이다. 계획이 바뀌면 이 파일을 고친다.
단계는 순서대로 진행하고, "예상 시간"은 주 7시간 기준 추정치다. 진도가 빠르거나 느려도 단계 이름은 바뀌지 않는다.

## 목표와 원칙

- **목표:** k8s 위에서 내 서비스를 배포·운영하고, 장애가 나면 원인을 직접 찾는 백엔드 개발자. 클러스터를 구축하는 DevOps가 아니다.
- **면접 방어선:** 단계 06까지 마치면 백엔드 면접의 k8s 질문 대부분에 경험으로 답할 수 있다.
- **탑다운:** 앱을 먼저 올리고, 막히는 지점에서 개념을 판다.
- **일부러 틀리게 만들기:** 버그와 장애를 먼저 재현하고 고친다. 실험 전에 예상을 먼저 적는다.
- **단계마다 면접 답변 하나:** 그 단계 주제를 내 경험으로 2분 동안 설명할 수 있으면 완료.
- **지원 병행:** 면접이 있는 주는 새 진도 없이 복습만 한다.
- **AI는 이해를 위해 쓴다:** 코드 생성 뒤 이해 질문하기, 개념 질문 먼저 하기, 에러는 직접 추적한 뒤 묻기.
  AI에 디버깅을 맡기거나 점점 전부 맡기게 되는 방식은 학습 효과가 낮다는 연구 결과를 따른다.
- **AI 없이 확인한다:** 단계마다 `/break-it`으로 AI 없이 장애를 찾고, 주 1회 `/quiz`로 노트 없이 지난 단계를 다시 꺼낸다.
- **범위 밖:** 클러스터 직접 구축(kubeadm), Kafka, CKA.

## 학습 루틴

| 언제 | 무엇을 | 명령 |
| --- | --- | --- |
| 단계 시작 | 단계 문서 만들기, 진행표 갱신 | `/stage-start` |
| 실험 직전 | 실험 구성을 이해한 뒤 예상을 먼저 적기 | 실험할 때 Claude가 묻는다 |
| 공부를 시작할 때 | 진행표와 "다음 세션 메모"를 읽고 이어서 하기 | `claude` 실행 후 "이어서 하자" |
| 공부를 마칠 때 | "다음 세션 메모" 새로 쓰기, "세션 기록"에 한 줄 추가 | "오늘 여기까지" |
| 장애를 겪었을 때 | 확인한 명령 순서대로 기록 | `/troubleshoot` |
| 단계 마무리 전 | Claude가 몰래 심은 장애를 AI 없이 찾기 (약 30분) | `/break-it` |
| 단계 마무리 | 기록 점검, AI 활용 자가 점검, 면접 답변, 태그 | `/stage-done` |
| 주 1회 | 완료한 단계의 질문에 노트 없이 답하기 (약 15분) | `/quiz` |

단계 01~06은 Claude Code의 Learning 출력 스타일로 진행한다(`.claude/settings.json`에 설정됨).
설계 판단이 들어가는 몇 줄은 Claude가 `TODO(human)`으로 남기고 직접 작성한다. 단계 07부터는 기본 스타일로 바꿔도 된다.

## 프로젝트 구조

```
[사용자 · k6] → [Envoy Gateway] ─┬→ [event-service]  이벤트 생성·조회, Pod 1개
                                 └→ [issue-service]  쿠폰 발급, HPA 대상
                                         │  └─ RestClient로 event-service 조회
                                         ├→ [Redis]       재고 카운터, 중복 체크
                                         └→ [PostgreSQL]  서비스별 DB와 계정 분리
```

서비스를 나눈 이유는 트래픽 패턴이 달라 발급만 따로 확장하고, 서비스 간 호출과 장애 전파를 실습하기 위해서다.
실서비스 규모라면 하나로 시작할 수 있다는 트레이드오프도 면접에서 함께 말한다.

## 시간 예상

| 구간 | 계획 | AI 없이 재추정 | AI 활용 재추정 |
| --- | --- | --- | --- |
| 단계 01~06 | 42시간 | 약 48시간 | 약 36~38시간 |
| 단계 07~09 | 42시간 | 약 31시간 | 약 22시간 |
| 학습 루틴 (장애 훈련, 퀴즈) | — | 약 8시간 | 약 8시간 |
| 단계 10 + 버퍼 | 7시간 | — | — |

모두 추정치다. 학습 루틴은 장애 훈련 30분 × 9단계, 퀴즈 15분 × 13주로 계산했다. AI 활용 기준 합계는 약 68시간으로 13주(91시간) 안에 들어온다.
단계 01~02의 실제 시간으로 남은 계획을 다시 맞춘다. 남는 시간은 선택 과제와 면접 준비에 쓴다.

---

## 단계 01 · first-deploy — issue-service 하나를 k8s에 띄우기

- 예상: 7시간
- 새로 생기는 폴더: `services/issue-service`, `deploy/apps/issue-service`

체크리스트
- [ ] 환경 설치: OrbStack(Kubernetes 켜기), JDK 25, k9s
- [ ] issue-service 생성: `POST /coupons/issue`, `GET /coupons/remaining`. 재고는 메모리 변수 100개 + `@Synchronized`
- [ ] 멀티스테이지 Dockerfile(JDK로 빌드, JRE로 실행, non-root). `docker run`으로 먼저 확인
- [ ] Deployment + Service YAML 직접 작성 → `apply` → `get`/`describe`/`logs` → port-forward로 curl

실험 (실행 전에 예상을 적는다)
- 30장 발급 후 Pod를 삭제하면 재고는?
- replicas 3으로 늘린 뒤, `kubectl run`으로 띄운 임시 curl Pod에서 Service로 요청을 반복하면 총 몇 장이 발급되나?
  (port-forward는 Pod 하나에만 연결돼 요청이 분산되지 않는다)

면접 질문
- Pod, Deployment, Service는 각각 무엇인가요?
- 애플리케이션을 왜 stateless로 만들어야 하나요?

## 단계 02 · service-call — event-service와 서비스 간 호출

- 예상: 7시간
- 새로 생기는 폴더: `services/event-service`, `deploy/apps/event-service`

체크리스트
- [ ] event-service 생성: 이벤트 생성·조회 API(이벤트 ID, 수량, 시작·종료 시각). 저장은 아직 메모리
- [ ] issue-service가 RestClient로 `http://event-service`를 호출해 이벤트 기간·수량 확인. RestClient는 주입받은 `RestClient.Builder`로 생성
- [ ] 설정 분리: 호출 주소·타임아웃은 ConfigMap, 연습용 API 키는 Secret(`make secrets`)
- [ ] Actuator 기반 startup / liveness / readiness probe 설정

실험
- event-service를 replicas 0으로 내리면 issue-service는 어떻게 응답하나?

면접 질문
- Service는 Pod를 어떻게 찾나요? (라벨 셀렉터, 클러스터 DNS)
- liveness와 readiness probe의 차이는?
- Secret은 안전한가요? (base64 인코딩일 뿐 암호화가 아니다)
- 이 규모에 서비스를 굳이 나눠야 했나요?

## 단계 03 · data-and-memory — 데이터와 메모리

- 예상: 7시간
- 새로 생기는 폴더: `deploy/infra/postgres`

체크리스트
- [ ] PostgreSQL을 StatefulSet + PVC로 직접 작성(공식 이미지)
- [ ] 서비스별 DB와 DB 계정 분리. event-service 계정은 이벤트 DB에만, issue-service 계정은 발급 DB에만 권한. 계정 정보는 서비스별 Secret
- [ ] event-service를 JPA로 전환
- [ ] 두 서비스에 requests/limits 설정, JVM 힙 비율(`-XX:MaxRAMPercentage`) 지정
- [ ] Actuator의 Prometheus 엔드포인트로 지표 노출(단계 04 준비)

실험
- PostgreSQL Pod를 삭제하면 데이터는 남아 있나?
- memory limit을 낮게 잡으면 어떻게 되나? (OOMKilled 재현 → `describe`로 원인 확인 → 수정)

면접 질문
- Deployment와 StatefulSet의 차이는?
- 컨테이너에서 JVM 메모리는 어떻게 잡나요?
- DB를 왜 하나만 썼나요? (소유권은 DB·계정으로 분리, 인스턴스는 공유)

## 단계 04 · observability — 지표, 로그, 트레이스

- 예상: 7시간
- 새로 생기는 폴더: `deploy/platform/kube-prometheus-stack`, `deploy/platform/zipkin`

체크리스트
- [ ] `helm install`로 kube-prometheus-stack 설치(차트를 만드는 건 단계 07, 여기서는 설치만). values 파일은 `deploy/platform/`에
- [ ] ServiceMonitor로 두 서비스 지표 수집(안 되면 라벨 셀렉터 확인)
- [ ] Grafana에 JVM(힙·GC), HTTP(요청 수·지연·에러율), Pod 재시작 패널 구성
- [ ] JSON 구조화 로그 적용
- [ ] `spring-boot-starter-zipkin` 추가, Zipkin 배포, 샘플링 100%(기본 10%). 호출이 트레이스 하나로 보이고 로그에 traceId가 찍히는지 확인
- [ ] `make platform`에 설치 명령 추가

실험
- event-service에 일부러 지연을 넣고, Grafana → Zipkin → 로그 순서로 느린 구간을 찾을 수 있나?

면접 질문
- 장애 원인은 어떻게 찾나요? (지표로 감지 → traceId로 구간 특정 → 같은 traceId의 로그)
- 지표, 로그, 트레이스는 각각 어떤 질문에 답하나요?

## 단계 05 · concurrency — 동시성과 장애 재현

- 예상: 7시간
- 새로 생기는 폴더: `deploy/infra/redis`, `loadtest`

체크리스트
- [ ] 재고를 PostgreSQL(발급 DB)로 옮기고 `@Synchronized` 안에서 "조회 후 차감"으로 구현
- [ ] Redis 도입: 재고 원자적 감소 + userId 중복 체크. 해결 방법은 이것 하나만
- [ ] 발급 내역 PostgreSQL 저장. DB 저장이 실패하면 재고를 되돌리고 중복 체크 기록도 지우는 보상 처리
- [ ] 동시성 통합 테스트(Testcontainers): 100장에 1,000건 동시 요청. "조회 후 차감" 코드에서 먼저 실패하는지 확인한 뒤 Redis로 고치고 정확히 100장인지 확인
- [ ] 장애 재현: CrashLoopBackOff(잘못된 설정값), readiness 실패, event-service 다운 시 캐시 fallback. 그래프와 트레이스를 단계 문서에 첨부

실험
- replicas 1과 3에서 "조회 후 차감" 코드에 k6로 부하를 주면 각각 몇 장이 발급되나?

면접 질문
- 여러 Pod에서 동시성은 어떻게 막았나요? (JVM 락은 다른 Pod를 막지 못한다)
- Redis와 DB가 어긋나면요?

## 단계 06 · zero-downtime — 외부 노출과 무중단 배포

- 예상: 7시간
- 새로 생기는 폴더: `deploy/platform/envoy-gateway`, `deploy/apps/gateway`

체크리스트
- [ ] Gateway API CRD와 Envoy Gateway 설치, HTTPRoute로 두 서비스 노출
- [ ] preStop(짧은 sleep)과 `terminationGracePeriodSeconds` 조정 (`server.shutdown=graceful`은 이미 기본값)
- [ ] 전후 결과를 단계 문서에 표와 그래프로 정리

실험
- k6로 발급 요청을 보내는 중에 롤링 업데이트를 하면 몇 건이 실패하나? preStop 적용 후에는?

면접 질문
- 배포 중 요청 유실은 어떻게 막나요? (종료 신호와 엔드포인트 제거 사이의 타이밍)
- Ingress와 Gateway API의 차이는?

**여기까지가 면접 방어선.** 단계 06을 마치면 `stage-06` 태그로 직접 쓴 YAML이 보존된다.

## 단계 07 · helm — Helm 차트

- 예상: 14시간 (AI 활용 시 더 짧을 수 있음)
- 새로 생기는 폴더: `deploy/charts`

체크리스트
- [ ] 출력 스타일을 기본으로 바꿀지 결정 (`/output-style default`)
- [ ] `helm create` 결과를 읽고 필요한 것만 남겨, `deploy/apps`의 YAML을 서비스별 차트로 변환
- [ ] dev/prod values 분리 + namespace 분리(replicas, 리소스, 로그 레벨을 다르게)
- [ ] `helm template`으로 렌더링 결과를 먼저 확인한 뒤 install / upgrade / rollback
- [ ] 변환이 끝나면 `deploy/apps`의 앱 YAML 삭제(원본은 `stage-06` 태그에 있음), Makefile을 차트 기준으로 수정

실험
- 잘못된 값으로 upgrade하면? rollback으로 복구되나?

면접 질문
- Helm은 왜 쓰나요? 환경별 설정은 어떻게 나눴나요?

## 단계 08 · gitops — CI/CD와 GitOps

- 예상: 14시간
- 새로 생기는 폴더: `.github/workflows`, `deploy/platform/argocd`

체크리스트
- [ ] GitHub Actions: 테스트 → 이미지 빌드 → GHCR push. 패키지가 비공개면 클러스터에 imagePullSecret 필요
- [ ] 이미지 아키텍처 확인: 로컬 클러스터(arm64)가 pull해서 실행할 수 있는지
- [ ] ArgoCD 설치, 저장소의 차트와 values를 클러스터에 동기화
- [ ] 이미지 태그를 갱신하면 자동 배포되는 흐름 완성

실험
- `kubectl`로 직접 바꾼 값은 어떻게 되나? (ArgoCD self-heal)

면접 질문
- GitOps가 무엇인가요? push 방식 배포와 무엇이 다른가요?

## 단계 09 · autoscaling-alerts — 오토스케일링과 알림

- 예상: 14시간
- 새로 생기는 폴더: `deploy/platform/keda`

체크리스트
- [ ] `kubectl top pods`가 동작하는지 확인, 안 되면 metrics-server 설치 (OrbStack 기본 포함 여부는 확인하지 못함)
- [ ] issue-service에 CPU 기준 HPA 적용
- [ ] 알림 규칙 작성: Pod 재시작 반복, 5xx 에러율 상승. 일부러 장애를 내서 알림 확인
- [ ] KEDA로 전환: 기존 HPA를 지우고, CPU 트리거와 Cron 트리거를 ScaledObject 하나에 담아 이벤트 시작 전에 미리 확장. HPA와 ScaledObject를 함께 걸면 충돌한다

실험
- k6로 순간 부하를 주면 HPA가 Pod를 늘리고 새 Pod가 Ready가 되기까지 몇 초 걸리나?
- 사전 확장 후 같은 부하를 주면 결과는?

면접 질문
- HPA만으로 선착순 트래픽을 받을 수 있나요? (반응형이라 늦다 → 사전 확장)
- 어떤 상황에 알림을 걸고, 어떤 건 안 거나요?

## 단계 10 · wrap-up — 정리와 버퍼

- 예상: 7시간
- 새로 생기는 파일: `docs/interview.md`

체크리스트
- [ ] README 완성: 아키텍처, 실험 결과 요약(그래프 포함), 알려진 한계
- [ ] 단계 문서의 면접 답변을 모아 `docs/interview.md` 작성
- [ ] 면접 질문을 소리 내서 답해 보기
- [ ] 밀린 단계 보충

면접 질문
- k8s 실무 경험이 있나요? (전 직장에서는 없었고, 개인 프로젝트로 ○○까지 구축하며 ○○ 문제를 겪고 해결했다)

## 선택 과제 — 시간이 남을 때

OrbStack 단일 노드로는 할 수 없는 실험을 kind로 한다. kind 클러스터는 실험할 때만 띄우고 `kind delete cluster`로 지운다.

### optional-node-failure
- [ ] kind로 노드 3개짜리 클러스터(control-plane 1 + worker 2), issue-service replicas 3
- [ ] `kubectl drain`으로 노드를 비우면 Pod가 옮겨가는지 확인
- [ ] 노드 컨테이너를 `docker stop`으로 내리고 Pod가 다른 노드에서 뜨기까지 시간 측정 (기본 설정으로는 약 5분 남아 있음)
- 면접 질문: 노드가 죽으면 Pod는 어떻게 되나요? drain과 장애는 무엇이 다른가요?

### optional-multi-cluster (단계 08 이후)
- [ ] kind로 dev, prod 클러스터를 만들고 ArgoCD 하나로 같은 차트를 다른 values로 배포
- 면접 질문: 클러스터를 나누는 것과 namespace로 나누는 것의 차이는?
