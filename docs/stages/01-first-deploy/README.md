# 단계 01 — first-deploy · issue-service 하나를 k8s에 띄우기

- 시작일: 2026-12-03
- 완료일:
- 예상 시간: 7h
- 실제 시간:

## 다음 세션 메모

<!-- "오늘 여기까지"라고 하면 AI(Codex 또는 Claude)가 이 섹션을 통째로 새로 쓴다. 항상 최신 상태 하나만 있다.
     새 세션은 README 진행표 → 이 섹션 순서로 읽고 시작한다. 예전 메모는 git 이력에 남는다. -->

- 현재 상태: 체크리스트 4개, 실험 1·2 모두 완료. 클러스터에는 issue-service가 replicas 3으로 떠 있고 세 Pod 재고는 모두 0.
  이 세션부터 주 도구를 Codex로 바꿨다(규칙은 `AGENTS.md`, 스킬은 `.agents/skills/`).
- 다음에 할 일: `stage-done` 실행(재현 방법 작성, AI 활용 자가 점검, 면접 답변, 시간 기록, 태그).
  세션 기록 표가 비어 있으니 단계 01 전체 소요 시간을 사용자에게 묻는다.
- 아직 풀리지 않은 질문: `stage-done`에 `docs/interview.md`의 모의 면접 답변(A) 작성 단계를 넣을지 보류했다.

## 목표

<!-- 이 단계가 끝나면 할 수 있게 되는 것. 세 줄 이내 -->

- Kotlin·Spring Boot 서비스를 멀티스테이지 Dockerfile로 이미지로 만들 수 있다.
- Deployment와 Service YAML을 직접 써서 k8s에 띄우고 `get`/`describe`/`logs`로 상태를 확인할 수 있다.
- 메모리에 상태를 둔 앱이 Pod 재시작·복제에서 어떻게 깨지는지 실험으로 설명할 수 있다.

## 체크리스트

- [x] 환경 설치: OrbStack(Kubernetes 켜기), JDK 25, k9s
- [x] issue-service 생성: `POST /coupons/issue`, `GET /coupons/remaining`. 재고는 메모리 변수 100개 + `@Synchronized`
- [x] 멀티스테이지 Dockerfile(JDK로 빌드, JRE로 실행, non-root). `docker run`으로 먼저 확인
- [x] Deployment + Service YAML 직접 작성 → `apply` → `get`/`describe`/`logs` → port-forward로 curl

## 실험 기록

<!-- 실험마다 실행 "전에" 예상을 먼저 적는다. 예상이 틀렸을 때 가장 많이 배운다.
     명령 출력 원본은 여기에 붙이지 않는다. 핵심 수치만 적고, 원본은 이 폴더의 raw/에 저장해 링크한다. -->

### 실험 1: 30장 발급 후 Pod를 삭제하면 재고는?

- 첫 직감(단계 시작 때, Deployment를 배우기 전): Pod가 모두 지워져 서버에 접속할 수 없으니 4xx 에러가 난다.
- 예상(실험 직전): Pod를 지우면 새 Pod가 올라온다. 재고는 100으로 돌아간다.
  재고는 컨테이너 메모리에 있는데, 새로 생성되는 Pod는 새 컨테이너이기 때문이다.
- 실제 결과: 예상과 같았다. Pod를 지우자 ReplicaSet이 같은 순간 새 Pod(`2xcqw`)를 만들었고, 새 Pod의 재고는 100이었다.
  지워진 Pod는 `Terminating` → `Error`로 끝났다. k8s가 보낸 SIGTERM으로 JVM이 종료 코드 143을 남긴 것이라 정상이다.
  port-forward는 연결된 Pod가 사라지면서 끊겨 다시 켜야 했다.
- 수치: 재고 100 → 30장 발급 후 70 → Pod 삭제 후 새 Pod에서 100(30장 기록 소실). 새 Pod는 0초 만에 `1/1 Running`.
  원본: [raw/exp1-pods-watch.txt](raw/exp1-pods-watch.txt)
- 덧붙인 관찰: Pod 삭제가 아니라 컨테이너만 재시작돼도(RESTARTS 1, 종료 코드 143, Pod 이름 그대로) 재고가 99 → 100으로 돌아갔다.
- 첫 직감(4xx)이 틀린 이유: Deployment(ReplicaSet)가 원하는 Pod 수를 유지하려고 옛 Pod가 다 끝나기 전에 새 Pod를 띄운다.
  다만 0초에 Ready가 된 것은 앱이 실제로 준비됐다는 뜻이 아니다. 이 사이 요청이 실패할 수 있다(readinessProbe에서 다룬다).

### 실험 2: replicas 3에서 Service로 요청을 반복하면 총 몇 장이 발급되나?

<!-- kubectl run으로 띄운 임시 curl Pod에서 Service로 요청한다.
     port-forward는 Pod 하나에만 연결돼 요청이 분산되지 않는다. -->

- 예상:
- 실제 결과:
- 수치:
- 예상과 달랐다면 그 이유:

## 재현 방법

<!-- 클러스터를 초기화한 뒤 이 단계 상태를 다시 만드는 명령 -->

```bash

```

## 막힌 점

<!-- 짧게 적고, 자세한 내용은 docs/troubleshooting 기록으로 링크 -->

-

## 질문 노트

[questions.md](questions.md)에 따로 모은다.

## 장애 훈련 기록

<!-- /break-it 결과. AI 없이 찾은 과정이 면접의 트러블슈팅 이야기가 된다 -->

- 심은 장애:
- 걸린 시간:
- 사용한 힌트 수:
- 실행한 명령 순서:
- 배운 점:

## AI 활용 자가 점검

<!-- /stage-done에서 작성. 단계가 지날수록 "맡긴 것"만 늘고 있지 않은지 본다 -->

- 내가 직접 결정하거나 작성한 것:
- AI에게 맡긴 것:
- 아직 설명하지 못하는 부분:

## 면접 답변

<!-- /stage-done에서 내가 먼저 답하고 다듬는다. 2분 분량, 실험 수치를 근거로 -->

**질문:** Pod, Deployment, Service는 각각 무엇인가요?

**답변:**

**질문:** 애플리케이션을 왜 stateless로 만들어야 하나요?

**답변:**

## 세션 기록

<!-- "오늘 여기까지"마다 한 줄씩 아래에 추가한다. /stage-done에서 실제 시간을 이 합계로 계산한다 -->

| 날짜 | 시간 | 한 일 |
| --- | --- | --- |
