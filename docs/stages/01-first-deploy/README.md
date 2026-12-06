# 단계 01 — first-deploy · issue-service 하나를 k8s에 띄우기

- 시작일: 2026-12-03
- 완료일:
- 예상 시간: 7h
- 실제 시간:

## 다음 세션 메모

<!-- "오늘 여기까지"라고 하면 Claude가 이 섹션을 통째로 새로 쓴다. 항상 최신 상태 하나만 있다.
     새 세션은 README 진행표 → 이 섹션 순서로 읽고 시작한다. 예전 메모는 git 이력에 남는다. -->

- 현재 상태: 단계 시작. 단계 문서만 만들었다.
- 다음에 할 일: 환경 설치(OrbStack Kubernetes 켜기, JDK 25, k9s), 실험 1·2 예상 적기
- 아직 풀리지 않은 질문:

## 목표

<!-- 이 단계가 끝나면 할 수 있게 되는 것. 세 줄 이내 -->

- Kotlin·Spring Boot 서비스를 멀티스테이지 Dockerfile로 이미지로 만들 수 있다.
- Deployment와 Service YAML을 직접 써서 k8s에 띄우고 `get`/`describe`/`logs`로 상태를 확인할 수 있다.
- 메모리에 상태를 둔 앱이 Pod 재시작·복제에서 어떻게 깨지는지 실험으로 설명할 수 있다.

## 체크리스트

- [x] 환경 설치: OrbStack(Kubernetes 켜기), JDK 25, k9s
- [x] issue-service 생성: `POST /coupons/issue`, `GET /coupons/remaining`. 재고는 메모리 변수 100개 + `@Synchronized`
- [x] 멀티스테이지 Dockerfile(JDK로 빌드, JRE로 실행, non-root). `docker run`으로 먼저 확인
- [ ] Deployment + Service YAML 직접 작성 → `apply` → `get`/`describe`/`logs` → port-forward로 curl

## 실험 기록

<!-- 실험마다 실행 "전에" 예상을 먼저 적는다. 예상이 틀렸을 때 가장 많이 배운다.
     명령 출력 원본은 여기에 붙이지 않는다. 핵심 수치만 적고, 원본은 이 폴더의 raw/에 저장해 링크한다. -->

### 실험 1: 30장 발급 후 Pod를 삭제하면 재고는?

- 첫 직감(단계 시작 때, Deployment를 배우기 전): Pod가 모두 지워져 서버에 접속할 수 없으니 4xx 에러가 난다.
- 예상(실험 직전):
- 실제 결과:
- 수치:
- 예상과 달랐다면 그 이유:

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

<!-- 이 단계에서 직접 물어본 질문과 답 요약. "오늘 여기까지" 때 그 세션의 질문을 모아 아래에 추가한다.
     질문 하나에 두세 줄. 완료한 단계의 질문 노트는 /quiz에서도 출제된다. -->

- **k9s는 무엇이고 실무에서 많이 쓰나?** 터미널용 k8s 대시보드. 개인이 골라 쓰는 도구로 DevOps·SRE가 많이 쓴다.
  운영 클러스터는 RBAC로 읽기 전용인 경우가 많아 조회용으로 쓴다. 면접에서는 도구보다 kubectl로 무엇을 어떤 순서로 확인했는지가 중요하다.
- **colima는 무엇인가?** macOS에서 Docker 엔진을 돌리는 도구(Docker Desktop, OrbStack과 같은 역할).
  컨테이너는 Linux 커널 기능이라 macOS에서는 셋 다 작은 Linux VM 안에서 Docker를 실행한다.
- **context와 cluster는 같은가? current-context는?** 아니다. context = cluster(어디로) + user(누구로) + namespace(기본값) 묶음.
  클러스터 하나에 context 여러 개가 가능하다. current-context는 kubectl 명령이 지금 어느 context로 나갈지 정한다.
- **클러스터가 하나인데 docker-desktop 항목은 왜 지우나?** kubeconfig는 주소록이라 클러스터가 사라져도 항목이 남는다.
  잘못 전환하거나 같은 포트(6443)를 쓰는 새 클러스터에 옛 인증서로 붙는 실수를 막는다. context·cluster·user 세 목록을 각각 지운다.
- **CouponStock은 설정 클래스인가 Service인가?** 둘 다 아니다. 재고 상태와 규칙("음수 불가")을 가진 도메인 객체를 싱글톤 빈으로 둔 것.
  조합할 흐름이 없어 Service를 만들지 않았다. 02·03단계에서 이벤트 조회·중복 확인이 생기면 Service가 필요해진다.
- **@Synchronized보다 최적화된 방식은?** AtomicInteger + CAS, ReentrantLock이 있지만 모두 JVM 안의 잠금이라 다중 Pod에서는 똑같이 깨진다.
  진짜 해결은 재고를 JVM 밖(Redis 원자 연산 등)으로 빼는 것.
- **@Synchronized를 빼면?** check-then-act 경쟁으로 초과 발급. 두 스레드가 모두 `stock == 0`을 통과한 뒤 차감한다.
  `stock -= 1`도 읽기·빼기·쓰기 3단계라 lost update가 생기면 2장 발급됐는데 재고는 1만 줄 수 있다.
- **non-root는 왜 하고 k8s에서 필수인가?** 컨테이너는 호스트 커널을 공유해, 격리가 뚫리면 컨테이너 root가 호스트 root가 될 수 있다.
  k8s 기본값은 허용하지만 Pod Security `restricted`, OpenShift, 회사 정책에서는 거부된다. Jib·bootBuildImage는 기본이 non-root다.
- **UID 10001은 무엇이고 유니크해야 하나? 어디서 설정하나?** 사용자를 구분하는 숫자. 이미지 안에서만 겹치지 않으면 된다(1000은 ubuntu가 사용).
  Dockerfile `USER`가 기본값을 선언하고, k8s `securityContext`가 덮어쓰거나 강제한다. runAsNonRoot는 숫자 UID로만 검사할 수 있다.
- **UID와 GID 차이는?** UID는 사용자 한 명, GID는 사용자 묶음(역할과 비슷). 파일마다 소유자 UID·소유 그룹 GID가 있고
  소유자 → 그룹 → 기타 순으로 권한 칸 하나를 고른다. k8s `fsGroup`은 GID로 여러 컨테이너가 볼륨을 함께 쓰게 한다.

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
