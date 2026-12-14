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
- **`useradd ... --no-create-home appuser`에서 appuser는?** 맨 끝 인자가 만들 사용자 이름이다. `--no-create-home`은 그 사용자의
  홈 디렉터리(/home/appuser)를 만들지 말라는 옵션일 뿐, 사용자를 없애는 게 아니다. 앱 실행만 하므로 홈 폴더가 필요 없다.
- **COPY를 나누면 소스만 바뀔 때 무엇이 다시 빌드되나?** 레이어 캐시는 위에서부터 비교해 처음 바뀐 줄 이후만 다시 실행한다.
  빌드 파일 → 의존성 다운로드 → `COPY src` 순이면 소스만 바뀔 때 의존성 단계는 캐시를 쓴다. `COPY . .`는 파일 하나만 바뀌어도 전부 다시 한다.
- **`--no-daemon`은?** Gradle은 다음 빌드를 빠르게 하려고 백그라운드 데몬을 띄우는데, 컨테이너 빌드는 한 번 쓰고 버리므로
  데몬이 의미 없고 메모리만 쓴다. 그래서 끈다.
- **이미지 이름은 Dockerfile에 없는데 어디서 정해지나?** `docker build -t issue-service:dev`의 `-t`가 이름:태그를 붙인다.
  `docker run --name issue`는 컨테이너 이름이고, 그 뒤 `issue-service:dev`가 실행할 이미지다.
- **Pod, Deployment, Service는 각각?** Pod는 컨테이너를 감싼 실행 단위(언제든 사라짐). Deployment는 원하는 Pod 수를 유지하고
  버전을 교체한다(ReplicaSet을 통해). Service는 라벨로 Pod들을 찾아 고정된 이름·IP를 주고 요청을 나눈다.
- **apiVersion은 왜 필요한가?** 같은 kind라도 API 그룹·버전마다 필드가 다를 수 있어, API 서버가 어떤 스키마로 읽을지 정한다.
  Pod·Service는 핵심 그룹 `v1`, Deployment는 `apps/v1`.
- **targetPort에 이름을 쓰면?** Deployment의 `ports[].name`(예: http, banana)과 같은 이름을 쓰면 Pod마다 그 이름의 containerPort로 연결된다.
  포트 번호가 바뀌어도 Service를 고칠 필요가 없다. 이름은 한 Pod 안에서만 구분되면 된다(겹치면 경고만 나고 첫 컨테이너 포트가 쓰인다).
- **make는 k8s 명령인가? 어디서 실행하나?** Unix 범용 빌드 도구다. 현재 디렉터리의 Makefile을 읽으므로 Makefile이 있는 프로젝트 루트에서 실행한다.
  실무에서는 이런 스크립트 대신 CI/CD(GitHub Actions)와 Helm·Argo CD가 배포한다. 그래도 kubectl 기본 명령(get/describe/logs/apply)은 직접 알아야 한다.
- **`-n coupon`의 coupon은 어디서 정해졌나?** (반복 질문) YAML에는 없다. Makefile의 `NAMESPACE ?= coupon`으로 `make deploy`가
  네임스페이스를 만들고 `kubectl apply -n coupon`으로 넣었다. namespace 결정 순서: YAML → `-n` → context 기본값 → default.
- **`svc/issue-service`는 무엇이고, 어느 파일의 이름인가?** (반복 질문) `종류/이름` 형식. svc = Service, 이름은 service.yaml의 `metadata.name`.
  Deployment와 Service가 이름이 같아도 종류가 다르면 겹치지 않는다. 라벨 `app: issue-service`는 이름이 아니라 Service가 Pod를 찾는 기준이다.
- **port-forward를 안 하면 localhost:8080이 안 되나?** 안 된다. ClusterIP는 클러스터 안에서만 쓰는 주소다. port-forward는
  Mac → API 서버 → Pod 하나로 가는 임시 터널이라 그 Pod가 사라지면 끊긴다. (OrbStack만 예외로 Mac에서 ClusterIP에 바로 접근된다.)
- **Pod 삭제 때 옛 Pod가 `Error`로 표시되는데 정상인가?** 정상이다. 이벤트는 `Normal Killing`(k8s가 일부러 SIGTERM을 보냄).
  JVM이 SIGTERM으로 끝나면 종료 코드 143(128+15)이고, k8s는 0이 아니면 `Error`로 표시한다. 137(SIGKILL)은 OOM이나 유예 시간 초과다.
- **404와 Connection refused의 차이는?** refused는 그 포트에서 듣는 프로세스가 없다는 뜻이고, 404는 누군가 응답했지만 그 경로를 모른다는 뜻이다.
  port-forward가 꺼졌다면 refused가 나와야 한다. 404가 나오면 `lsof -nP -iTCP:8080 -sTCP:LISTEN`으로 누가 듣는지 본다.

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
