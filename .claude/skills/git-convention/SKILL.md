---
name: git-convention
description: "이 저장소의 Git 컨벤션 — 변경 완료 시 즉시 커밋·push·draft PR 생성하는 작업 흐름, 커밋 메시지 type·scope·subject 규칙, 커밋 단위, 브랜치 규칙, push 규칙, PR·코드 리뷰 규칙, GitHub Actions 워크플로 규칙. Use when committing, creating branches, pushing, creating PRs, reviewing code, or after completing any change to the working tree. Triggers on: git commit, 커밋, 브랜치 생성, push, PR 생성, 코드 리뷰, 워크플로 수정, 코드 변경 완료."
user-invocable: true
---

# Git 컨벤션

이 저장소에서 커밋·브랜치·push·PR을 다룰 때 반드시 따르는 규칙이다.

---

## 작업 흐름

에이전트는 작업 브랜치에서 다음 루프를 따른다. 코드·문서·설정 구분 없이 모든 변경에 적용한다.

1. 하나의 의미 단위 작업이 끝나면 즉시 커밋한다. 여러 작업을 모아 통으로 커밋하지 않는다. 동작을 추가·변경하는 작업은 테스트 커밋을 먼저, 구현 커밋을 뒤에 만든다. ([커밋 단위](#커밋-단위) 참고)
2. 커밋 후 곧바로 작업 브랜치에 push한다. 사용자의 push 요청을 기다리지 않는다.
3. 브랜치의 첫 커밋을 push했다면 즉시 draft PR을 생성한다. ([PR 컨벤션](#pr-컨벤션) 참고)
4. push할 때마다 커밋 메시지·변경 파일·PR 링크를 요약해 작업자에게 보고한다. 작업자가 코드 변경을 매 단계 인지할 수 있게 하기 위함이다.

---

## 커밋 메시지 컨벤션

모든 저장소와 자동화 도구가 다음 형식을 공통으로 쓴다.

```
<type>(<scope>): <subject>

[body]
```

- 프로젝트 저장소는 브랜치 흐름과 scope 후보만 추가로 정의할 수 있다.
- type 목록과 subject 문체는 프로젝트별로 다시 정의하지 않는다.

### Type

- 사용 가능한 type: `feature`(기능 추가), `fix`(동작 수정), `refactor`(동작 유지 구조 개선), `test`(테스트 추가·수정), `docs`(문서만 변경), `chore`(기능과
  무관한 설정·도구·유지보수), `style`(동작 변경 없는 서식·포맷팅).
- `perf`, `build`, `ci`, `init` 등 목록에 없는 type은 만들지 않는다.
- 성능 개선은 동작 변경 여부에 따라 `feature` 또는 `refactor`로 분류한다.
- 빌드·의존성·CI 설정은 `chore`를 쓴다.

### Scope

- 선택 사항. 프로젝트가 정의한 모듈·도메인 이름을 쓴다.
- 여러 모듈에 걸친 변경이나 적절한 이름이 없는 변경은 scope를 생략한다.
- 영문 소문자와 하이픈으로 작성한다.
- 이 저장소의 scope 후보는 Spring Modulith 모듈 패키지명과 같다. `auth`(로그인·토큰·자격증명), `user`(회원 역할·상태·프로필), `dog`(반려견 프로필), `training`(훈련 콘텐츠·학습 진도·훈련 플랜),
  `analysis`(AI 영상 행동 분석), `llm`(AI 콘텐츠 생성, 프롬프트 로딩), `onboarding`(온보딩 흐름 조합), `media`(이미지, 영상 업로드), `health`(서비스 상태 확인), `coupon`(쿠폰 코드 사용), `community`(게시글, 멘션), `graduation`(토픽 수료, 실습 인증), `home`(홈 화면 조합), `banner`(배너), `notification`(푸시 알림 토큰, 수신 설정), `support`(고객 상담, 채널톡 연동), `alert`(개발자 Slack 알림), `report`(신고 저장), `walk`(산책 탭 프로필, 친구 찾기, 산책 채팅), `shared`(횡단 관심사).
- 새 모듈을 추가하면 이 목록도 함께 갱신한다.

### Subject

- 실제 커밋에 포함된 작업 내용만 한글 명사형으로 간결하게 작성한다.
- `구현`, `추가`, `수정`, `정리`, `제거`, `구성`, `연결`처럼 끝낸다.
- `한다`/`했다`/`합니다` 같은 서술형 종결과 마침표를 쓰지 않는다.
- 파일명 나열, 작업 과정, 감정, 완료 여부는 적지 않는다.

### Body

- 변경 이유, 선택 근거, 호환성 영향을 설명해야 할 때만 작성한다.
- subject를 반복하거나 변경 파일을 나열하지 않는다.

### 커밋 단위

- 하나의 커밋은 하나의 목적만 가진다. 가능한 가장 작은 의미 단위로 나누고, 여러 의미 단위의 작업을 하나로 묶어 커밋하지 않는다.
- type이 다르거나 독립적으로 되돌릴 수 있는 변경은 분리한다.
- 서로 다른 기능·모듈·문서 주제의 변경을 한 커밋에 섞지 않는다.
- 동작을 추가·변경하는 작업(`feature`, `fix`)은 TDD 순서로 커밋한다 — 검증할 동작을 담은 테스트를 `test` 커밋으로 먼저 올리고, 그 테스트를 통과시키는 구현을 `feature`/`fix` 커밋으로 뒤이어 올린다. 테스트와 구현을 한 커밋에 섞지 않는다.
	- 테스트 커밋에는 테스트 코드만 담는다. 아직 없는 클래스를 참조해 그 커밋 단독으로는 컴파일되지 않아도 된다(의도된 red 상태). 인터페이스 골격 같은 메인 코드를 테스트 커밋에 끼워 넣지 않는다.
	- 테스트 커밋과 구현 커밋은 같은 push로 올린다. pre-push 훅은 포맷(spotless)만 검사하고 CI는 PR head 기준이라 빌드에는 영향이 없지만, `git bisect`에서는 red 커밋을 건너뛴다.
	- 기존 테스트만 보강·수정하는 작업은 `test` 단독 커밋이다. `refactor`는 동작이 바뀌지 않으므로 이 순서를 적용하지 않는다.
- WIP·fixup·임시 디버깅 커밋은 push 전에 정리한다.

### 작성 절차

1. `git status`와 staged diff로 포함 파일을 확인한다.
2. staged 변경의 단일 목적에 따라 type과 scope를 결정한다.
3. subject가 실제 변경 전체를 대표하는지 확인한다.
4. 목적이 다른 파일이 섞였으면 커밋을 분리한다.
5. 테스트와 구현이 함께 staged 돼 있으면 테스트 파일만 먼저 `test` 커밋으로 분리한 뒤 구현을 커밋한다.

---

## 브랜치 규칙

이 저장소가 추가로 정의하는 브랜치 흐름이다.

| 브랜치 | 용도 | 규칙 |
|---|---|---|
| `main` | 배포 기준 | 직접 push 금지, `develop`에서만 머지 |
| `develop` | 통합 개발 | 직접 push 금지, PR로만 머지 |
| `feature/{이슈번호}-{작업 내용}` | 기능 개발 | Linear 이슈 기준 생성, `develop`에서 분기, PR base는 `develop` |

- 브랜치를 만들기 전에 Linear 티켓을 찾고, 없으면 만든다. 절차는 [linear-convention 스킬](../linear-convention/SKILL.md)을 따른다.
- 브랜치명에는 Linear가 제공하는 이슈번호를 소문자로 그대로 쓴다. (예: `dae-179`)
- 이슈번호 뒤에는 작업 내용을 영문 소문자와 하이픈으로 이어 붙인다. (예: `feature/dae-179-add-sns-login`)
- 작업자가 `feature/dae-720`, `refactor/dae-721`처럼 `{접두사}/dae-{숫자}`까지만 알려 주면 Linear 티켓 번호만 준 것이다. 그 이름 그대로 만들지 않고, 접두사와 이슈번호는 유지한 채 맡은 작업 내용을 요약해 뒤에 붙인 이름으로 브랜치를 만든다. (예: `feature/dae-720` → `feature/dae-720-allow-succeeded-to-failed`)
- 한 이슈를 여러 브랜치로 나눠야 하는 경우 `feature/dae-179-2`처럼 뒤에 순번을 붙인다.
- 머지 방향은 `feature → develop → main`이다.
- 머지 전략은 아래 [PR 컨벤션](#pr-컨벤션)에서 정의한다.

---

## Push 규칙

- 작업 브랜치에서는 커밋을 만들면 즉시 push한다. ([작업 흐름](#작업-흐름) 참고)
- `main`·`develop`에는 직접 push하지 않는다.
- push 전에 대상 브랜치, 커밋 범위, 원격 상태를 확인한다.
- 일반 push에는 릴리스 노트, annotated tag, 버전 변경을 추가하지 않는다.
- `--force`는 금지한다.
- `--force-with-lease`는 원격 브랜치를 덮어쓰는 부작용을 인지한 후에만 사용한다.

---

## PR 컨벤션

- 브랜치에 첫 코드 수정 커밋이 만들어지면 즉시 해당 브랜치의 draft PR을 생성한다. 작업 방향을 일찍 공유해 리뷰 비용을 줄이기 위함이며, 리뷰 준비가 되면 draft를 해제한다.
- `feature/*` 브랜치의 PR 대상(base)은 항상 `develop`이다. GitHub 기본 브랜치가 `main`이라 `--base`를 생략하면 `main`으로 생성되므로 반드시 명시한다.
  ```bash
  gh pr create --draft --base develop --title "<type>(<scope>): <subject>" --body "..."
  ```
- PR을 생성한 뒤 `gh pr view --json baseRefName`으로 base가 `develop`인지 확인한다. 잘못 생성했다면 `gh pr edit <번호> --base develop`으로 바로잡는다.
- `main`을 대상으로 하는 PR은 `develop → main` 릴리스 PR뿐이며, 사용자가 명시적으로 요청할 때만 만든다.
- 제목은 커밋 메시지 규칙과 동일한 `<type>(<scope>): <subject>` 형식을 쓴다. (scope는 커밋과 동일하게 선택 사항)
- 설명에는 변경 사항 요약, 대상 Linear 이슈의 식별자·링크, 테스트 방법을 포함한다.
- 최소 1인 이상 승인 후 머지한다.
- 머지 전략은 저장소별로 통일한다 — Squash merge를 기본, 릴리스 브랜치는 Merge commit.

### 릴리스 PR (`develop → main`)

- 사용자가 버전을 알려 주지 않으면 먼저 묻는다. 직전 버전은 `git tag --list 'v*' --sort=-version:refname | head -n 1`로 확인한다.
- 제목은 `chore(release): vX.Y.Z 출시`로 쓴다. 운영 CD(`cd-prod.yml`)가 merge commit 본문의 버전으로 tag를 만든다.
  - merge commit 본문에 PR 제목이 들어가는 것은 저장소 설정(`merge_commit_message: PR_TITLE`) 덕분이다. 이 설정을 바꾸면 버전을 읽지 못한다.
  - 제목에 버전이 없으면 직전 tag의 minor를 올린다.
  - 직전 tag와 major.minor가 같은 버전(예: 직전 `v3.0.1`, 제목 `v3.0.0`)이면 직전 tag의 patch를 올린다(`v3.0.2`). 서버만 고쳐 다시 배포할 때는 앱 버전을 제목에 그대로 쓴다.
  - 그보다 낮은 버전이면 배포 전에 실패한다.
- draft 없이 생성하고 base를 확인한다.
  ```bash
  gh pr create --base main --head develop --title "chore(release): vX.Y.Z 출시" --body-file <본문 파일>
  ```
- 변경점은 `git log --first-parent --oneline origin/main..origin/develop`로 머지된 PR을 찾고, 각 PR 본문(`gh pr view <번호>`)에서 옮긴다. 커밋 제목만 보고 쓰지 않는다.
- 본문은 다음 순서로 쓴다.
  1. **변경 요약**: 직전 버전 이후 머지된 PR 수·번호 범위, Merge commit으로 머지해야 한다는 안내
  2. **목차**: 직전 버전 대비 서버 변경점을 번호 매긴 목차로 나열한다. 분류는 추가 / 변경(API 계약) / 변경(데이터·동작) / 리팩토링 / 제거 / 마이그레이션 / 문서 중 해당하는 것만 쓰고, 항목마다 PR 번호를 붙인다.
  3. **목차 항목별 상세**: 엔드포인트·필드·에러 코드 단위로 쓰고, 구 앱이 깨지는 변경에는 **[호환 깨짐]**을 붙인다.
  4. **배포 전 확인 ⚠️**: 앱 출시, 최소 앱 버전 Secrets 상향, 롤링 배포 중 마이그레이션 영향 같은 체크리스트
  5. **테스트 방법**
- 사용자에게 보고할 때도 본문의 목차를 함께 보여 준다.

---

## 코드 리뷰 규칙

- 리뷰 승인 조건: CI 통과 + 최소 1인 승인 + 미해결 코멘트 없음, 모두 적용.
- 리뷰 코멘트에는 구체적인 개선 방향을 적는다.

---

## GitHub Actions 워크플로

- 외부 Action은 [GitHub 보안 권장사항](https://docs.github.com/en/actions/reference/security/secure-use)에 따라 full commit SHA로 고정하고, 사람이 버전을 알아볼 수 있도록 같은 줄의 주석에 release version을 기록한다.
