# coupon-k8s-lab

선착순 쿠폰 발급 서비스를 직접 만들어 Kubernetes에 올리며, 배포·관측·동시성·무중단 배포·오토스케일링을 단계별로 학습하고 기록하는 프로젝트입니다.

## 아키텍처

```
[사용자 · k6] → [Envoy Gateway] ─┬→ [event-service]  이벤트 생성·조회
                                 └→ [issue-service]  쿠폰 발급 (트래픽 집중, 오토스케일링 대상)
                                         ├→ [Redis]       재고 카운터, 중복 체크
                                         └→ [PostgreSQL]  서비스별 DB와 계정 분리
```

목표 구조입니다. 실제 구성은 아래 진행표의 단계를 따라 늘어납니다.

## 기술 스택

Kotlin · Spring Boot 4.2 · JDK 25 · Kubernetes(OrbStack) · PostgreSQL · Redis · Envoy Gateway · Prometheus/Grafana · Zipkin · Helm · GitHub Actions · ArgoCD · KEDA · k6

## 진행 현황

| 단계 | 주제 | 상태 | 시작일 | 완료일 | 예상 | 실제 |
| --- | --- | --- | --- | --- | --- | --- |
| 01 | first-deploy · 첫 배포 | 진행 중 | 2026-12-03 | | 7h | |
| 02 | service-call · 서비스 간 호출 | 대기 | | | 7h | |
| 03 | data-and-memory · 데이터와 메모리 | 대기 | | | 7h | |
| 04 | observability · 지표·로그·트레이스 | 대기 | | | 7h | |
| 05 | concurrency · 동시성과 장애 재현 | 대기 | | | 7h | |
| 06 | zero-downtime · 무중단 배포 | 대기 | | | 7h | |
| 07 | helm · Helm 차트 | 대기 | | | 14h | |
| 08 | gitops · CI/CD와 GitOps | 대기 | | | 14h | |
| 09 | autoscaling-alerts · 오토스케일링과 알림 | 대기 | | | 14h | |
| 10 | wrap-up · 정리 | 대기 | | | 7h | |

상태: 대기 / 진행 중 / 완료. 예상 시간은 주 7시간 기준 추정치이며, 실제 시간을 보고 조정합니다.

## 시작하기

준비물: OrbStack(Kubernetes 활성화), JDK 25, Docker CLI, kubectl(OrbStack에 포함), Codex CLI(주로 사용) 또는 Claude Code

```bash
cp .env.local.example .env.local   # 비밀 값은 이 파일에만 (커밋하지 않음)
make help                          # 사용할 수 있는 명령 확인
```

학습은 Codex(가끔 Claude Code)에서 다음 스킬로 진행합니다. 규칙은 두 도구 모두 `AGENTS.md` 하나를 읽고, 스킬은 `.agents/skills/`에 있습니다.
스킬은 Codex에서는 `$stage-start`처럼, Claude Code에서는 `/stage-start`처럼 부릅니다. 단계 01~06은 설계 판단이 들어가는 코드를 직접 작성합니다.

| 명령 | 하는 일 |
| --- | --- |
| `stage-start` | 다음 단계 시작: 단계 문서 생성, 진행표 갱신 |
| `troubleshoot` | 장애를 인터뷰 방식으로 기록 |
| `break-it` | 장애 훈련: AI가 몰래 심은 장애를 AI 도움 없이 찾기 |
| `stage-done` | 단계 마무리: 기록 점검, AI 활용 자가 점검, 면접 답변 정리, 태그 |
| `quiz` | 주 1회 복습: 완료한 단계의 질문에 노트 없이 답하기 |

공부 한 번은 세션 하나로 합니다. 시작할 때는 `codex`(또는 `claude`)를 실행하고 "이어서 하자", 마칠 때는 "오늘 여기까지"라고 말하면 현재 단계 문서의 "다음 세션 메모"와 "세션 기록"이 갱신됩니다.

## 커밋 규칙

- main에 직접 커밋하지 않고, `종류/설명` 브랜치에서 작업한 뒤 PR로 머지한다.
- 커밋 메시지는 `종류(범위): 한국어 요약` 형식(feat, fix, test, refactor, docs, chore, ci)으로 쓴다.
  fix는 본문에 원인을 한 줄 적는다.

## 문서

- [커리큘럼](docs/curriculum.md): 단계별 체크리스트, 실험
- [면접 질문](docs/interview.md): 단계별 개념 질문, 모의 면접 질문과 내 답변
- [단계 기록](docs/stages/): 단계마다 실험 예상과 결과, 재현 방법, 면접 답변, 질문 노트(`questions.md`)
- [장애 기록](docs/troubleshooting/): 증상 → 확인한 명령 → 원인 → 해결
- [복습 퀴즈 기록](docs/quiz-log.md): 첫 `/quiz` 실행 때 생성됩니다
