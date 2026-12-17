@AGENTS.md

## Claude Code 전용

- 프로젝트 규칙은 모두 `AGENTS.md`에 있다. 규칙을 바꿀 때는 `AGENTS.md`를 고치고 이 파일에는 Claude 전용 내용만 둔다.
- 스킬은 `.claude/skills`(→ `.agents/skills` 심볼릭 링크)에서 `/stage-done`처럼 실행된다.
- Learning 출력 스타일은 `.claude/settings.json`의 `outputStyle`로 켜져 있다. `AGENTS.md`의 "학습 출력 방식"과 같은 내용이다.
- 인터랙티브 HTML 설명은 아티팩트로 만든다.
- 사용자 선호는 메모리가 아니라 `AGENTS.md`에 적는다. Codex도 같은 내용을 읽어야 하기 때문이다.
