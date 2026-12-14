# coupon-k8s-lab

선착순 쿠폰 발급 서비스를 만들어 Kubernetes에 올리며 k8s를 학습하는 개인 프로젝트다.
사용자는 6년차 Java 백엔드 개발자이고 k8s·Kotlin 경험이 없다.
목표는 동작하는 코드가 아니라 면접에서 직접 설명할 수 있는 이해다.

## 진행 방식

- 계획: `docs/curriculum.md`. 현재 단계: `README.md` 진행표의 "진행 중". 단계 기록: `docs/stages/NN-이름/README.md`
- 면접 질문(개념 질문, 모의 면접 질문과 답변): `docs/interview.md`. 커리큘럼에는 면접 질문을 두지 않는다.
- 현재 단계 범위 밖의 기술은 미리 도입하지 않는다. 필요해 보이면 "NN단계에서 다룬다"고만 알려준다.
- 폴더는 해당 단계에서 만든다.

## 세션 시작과 종료

- 세션을 시작하면 진행 중인 단계 문서의 "다음 세션 메모"(문서 앞부분)만 읽고 세 줄로 요약한 뒤 이어간다.
  나머지는 필요할 때 읽는다. 첫 메시지가 스킬 명령이거나 단순 질문이면 건너뛴다.
- "오늘 여기까지"라고 하면 현재 단계 문서의 "다음 세션 메모"를 통째로 새로 쓰고,
  "세션 기록" 표에 한 줄(날짜, 사용자에게 물은 소요 시간, 한 일)을 추가한 뒤 커밋할지 묻는다.
  그 세션에서 사용자가 물은 개념 질문은 단계 폴더의 `questions.md`(질문 노트)에 질문 하나당 두세 줄로 추가한다.
  진행 절차에 관한 질문은 넣지 않는다. 두 번 이상 물은 질문은 (반복 질문)으로 표시한다.
- "질문 노트 정리해줘"라고 하면 그 시점까지의 질문을 바로 `questions.md`에 추가한다.
- 주제가 바뀌면 `/clear`를 제안한다.

## 확인 명령

- 빌드·배포 `make build && make deploy`, 상태 `make status`, 초기화 `make reset`, 전체 목록 `make help`
- 테스트: 각 `services/<서비스>`에서 `./gradlew test`

## 스택

- Kotlin, Spring Boot 4.2.x, JDK 25, Gradle Kotlin DSL. 로컬 클러스터는 OrbStack(단일 노드), 네임스페이스 `coupon`
- Spring Boot 4.2는 2026-11 출시라 학습 데이터에 없는 변경이 있을 수 있다. 확실하지 않으면 추측하지 말고 공식 문서 확인을 제안한다.

## 코드만 보고 알 수 없는 구조

- `deploy/platform/`은 설치형 도구의 values 파일이다. 직접 만든 코드가 아니다.
- `deploy/apps/`는 단계 07에서 Helm 차트(`deploy/charts/`)로 바꾼 뒤 삭제한다. 원본은 `stage-06` 태그에 있다.
- 서비스마다 독립 Gradle 프로젝트다.

## 쓰지 않는 것

- RestTemplate → `RestClient`. 주입받은 `RestClient.Builder`로 생성한다(트레이스 전파).
- `server.shutdown=graceful`을 추가하지 않는다(Boot 3.4부터 기본값).
- Bitnami 이미지·차트 → 공식 이미지·공식 차트
- Ingress, ingress-nginx → Gateway API + Envoy Gateway
- 이미지 태그 `:latest` → `:dev`
- Secret 값은 커밋하지 않는다. `.env.local`에 두고 `make secrets`로 만든다.
- 명령 출력 원본(describe, k6 결과 등)은 단계 문서에 붙이지 않는다. 핵심 수치만 적고 원본은 `docs/stages/NN-이름/raw/`에 둔다.

## 학습 규칙

- k8s·배포 에러나 장애를 물으면 바로 답하지 않는다. 이미 실행한 명령과 결과를 묻고,
  다음에 확인할 명령 하나와 이유만 제안한다. "답 줘"라고 하면 바로 답한다. 코드 작성·문법 질문에는 적용하지 않는다.
- 실험 전에 예상 결과를 먼저 묻는다.
- YAML과 설정은 핵심 줄마다 왜 필요한지 짧게 설명한다.
- 코드를 생성한 뒤 이해를 확인하는 질문을 하나 던진다. "넘어가"라고 하면 생략한다.
- 테스트는 고치기 전 코드에서 먼저 실패하는지 확인하게 한다.
- 장애를 해결하면 `/troubleshoot`로 기록할지 묻는다.
- `drill/` 브랜치(장애 훈련 중)에서는 원인을 알려주지 않는다. 명령어 문법 질문에만 답한다.

## 커밋

- main에 직접 커밋하지 않는다. `종류/설명` 브랜치(예: `feat/issue-api`, `docs/stage-01-start`)에서 작업하고 PR로 main에 머지한다.
- PR 머지는 사용자가 요청할 때만 한다.
- 단계가 끝나면 `/stage-done`으로 정리하고, PR이 머지된 뒤 main에서 `stage-NN` 태그를 찍는다.
- 커밋 메시지는 `종류(범위): 한국어 요약` 형식(feat, fix, test, refactor, docs, chore, ci)으로 쓴다.
  fix는 본문에 원인을 한 줄 적는다.
