# 산책 탭 (walk 모듈)

walk 모듈은 산책 친구 프로필, 친구 찾기(매칭), 관심, 프로필 신고, 회원 두 명의 1:1 산책 채팅을 소유합니다.
API 계약은 [API 문서](../src/docs/asciidoc/index.adoc)의 "산책 (Walk)" 절에 있습니다.

```mermaid
flowchart LR
    App[앱] --> Walk[walk]
    Walk --> DB[(PostgreSQL)]
    Walk -->|선택된 강아지, 공개 프로필| Dog[dog]
    Walk -->|닉네임, 활성 회원, 가입 시각| User[user]
    Walk -->|양방향 차단| Community[community]
    Walk -->|프로필 신고| Report[report]
    Walk -->|커밋 후 단회 발송| Notification[notification]
```

support 모듈(상담 채팅)과는 코드와 테이블을 나눕니다. 상담 채팅은 회원 한 명과 상담원이 함께 보는 대화이고, 산책 채팅은 상담원도 볼 수 없는 회원 두 명의 대화입니다. `LayerDependencyTest`가 walk → support 의존을 막습니다.

## 동네 인증

동네는 직접 입력하지 않고 당근처럼 현재 위치로 인증합니다. 앱이 위치를 한 번 측위하고 **기기 안에서** 앱에 넣은 행정동 경계 데이터로 판정한 시도, 시군구, 동(행정동) 이름만 `PUT /api/walk/neighborhood`로 보냅니다. 서버는 좌표를 받지도 저장하지도 않습니다.

| 테이블 | 내용 |
|---|---|
| `walk_neighborhoods` | 회원당 한 행(`uk_walk_neighborhoods_user`). 시도, 시군구, 동, 마지막 인증 시각 `verified_at`, 인증 횟수 `verified_count` |

- 인증 시각은 서버 시각입니다. 인증은 `verified_at`부터 30일 동안 유효하고, 30일이 되는 순간부터 만료입니다(`WalkNeighborhood.isExpired`).
- 같은 시도, 시군구, 동에서 다시 인증하면 횟수를 1 늘립니다. 다른 동네에서 인증하면 동네를 그 동으로 바꾸고 횟수를 1로 돌립니다. 동 이름이 같아도 시군구가 다르면 다른 동네입니다.
- 인증 기록은 지우지 않습니다. 프로필을 그만둬도 남고, 만료돼도 남아 `GET /api/walk/neighborhood`가 `expired=true`로 돌려줍니다. 인증한 적이 없으면 `WALK_NEIGHBORHOOD_NOT_FOUND`(404)입니다.
- 프로필 만들기, 수정은 유효한 인증이 있어야 합니다. 없거나 만료면 `WALK_NEIGHBORHOOD_NOT_VERIFIED`(422)입니다. 인증과 프로필 변경은 같은 회원 ID advisory lock을 씁니다.
- 내 인증이 만료돼도 친구 목록 조회와 채팅은 됩니다. 다른 회원의 추천 목록에서만 빠지고, 친구 상세, 관심, 신고는 그대로 됩니다.
- 친구 상세의 `neighborhoodVerifiedCount`가 "동네 인증 N회"입니다.
- 거리는 미터로 보여 주지 않고 같은 동이면 "같은 동네"(`sameDong=true`), 아니면 "근처 동네"로 보여 줍니다.
- 이름은 앞뒤 공백만 지우고 그대로 비교합니다. 앱의 경계 데이터가 갱신되어 표기가 바뀌면(예: 동 분리) 같은 동네를 다른 동네로 볼 수 있고, 그때 인증 횟수가 1로 돌아갑니다.
- 기기 안에서 판정해도 GPS 측위 기반 동네 인증은 위치기반서비스사업 신고 대상일 수 있어 출시 전에 법률 확인이 필요합니다(기획 문서 `legal-review.md`).

### 동네 이전 마이그레이션

처음에는 동네를 `walk_profiles`의 시도, 시군구, 동 컬럼에 두었습니다. `V80__move_walk_neighborhoods.sql`이 회원마다 활성 프로필(없으면 가장 최근에 수정한 프로필)의 동네를 그 프로필의 수정 시각에 1회 인증한 것으로 `walk_neighborhoods`에 옮기고, 프로필의 동네 컬럼과 시군구 인덱스를 지웁니다. 옮긴 시각이 30일보다 오래됐으면 만료된 인증이 됩니다.

## 산책 친구 프로필

| 테이블 | 내용 |
|---|---|
| `walk_profiles` | 회원당 활성 프로필 하나(부분 유니크 `uk_walk_profiles_active_user WHERE deleted_at IS NULL`). 강아지 ID, 답변, 안전 약속 동의 시각, 그만둔 시각. 동네는 `walk_neighborhoods`에 둡니다 |
| `walk_profile_time_slots` | 프로필의 산책 시간대. 행이 없으면 모든 시간 |

- `PUT /api/walk/profiles/me`가 만들기와 수정을 함께 합니다. 회원 ID로 트랜잭션 advisory lock을 잡아 동시에 두 개가 만들어지지 않게 합니다.
- 만들거나 수정할 때마다 그 시점의 선택된 강아지를 프로필에 다시 연결합니다. 목록과 상세에는 프로필에 연결된 강아지를 보여 주므로, 선택된 강아지를 바꾼 뒤 수정하지 않으면 예전 강아지가 계속 보입니다. 연결된 강아지가 삭제되면 그 프로필은 목록에서 빠지고, 본인 조회는 `WALK_PROFILE_NOT_FOUND`입니다.
- 안전 약속 동의 시각은 처음 만들 때 기록하고 수정할 때는 바꾸지 않습니다.
- 그만두면 `deleted_at`을 기록합니다(`@SQLRestriction`). 다시 만들면 새 ID의 프로필이 생기고 예전 프로필에 받은 관심은 이어지지 않습니다.

### 만들 수 없는 조건

`WalkProfile`이 만들고 수정할 때 확인하고 `WALK_PROFILE_NOT_ELIGIBLE`(422)로 거절합니다. 선택된 강아지가 없는 경우만 서비스가 확인합니다.

- 문 적이 있음(`BITE`), 기본 예방접종 미완료, 안전 약속 미동의, 선택된 강아지 없음
- 맹견 견종: 동물보호법 시행규칙의 맹견(도사견, 아메리칸 핏불테리어, 아메리칸 스태퍼드셔 테리어, 스태퍼드셔 불테리어, 로트와일러와 그 잡종)

맹견 판별은 `RestrictedBreeds`가 합니다.

| 맹견 | dog 견종 목록(`RegisteredBreed`) | 판별 |
|---|---|---|
| 도사견 | `TOSA`("도사") | 코드 |
| 로트와일러 | `ROTTWEILER`("로트와일러") | 코드 |
| 스태퍼드셔 불테리어 | `STAFFORDSHIRE_BULL_TERRIER`("스태퍼드셔 불 테리어") | 코드 |
| 아메리칸 스태퍼드셔 테리어 | `AMERICAN_STAFFORDSHIRE_TERRIER`("아메리칸 스태퍼드셔 테리어") | 코드 |
| 아메리칸 핏불테리어 | 없음 | 직접 입력한 견종 이름 |
| 위 견종의 잡종 | 없음(`MIXED`는 부모 견종을 저장하지 않음) | 직접 입력한 견종 이름 |

목록에 없는 견종은 회원이 입력한 문자열 그대로 `Breed`에 저장됩니다. 공백을 지우고 소문자로 바꾼 이름에 도사, 토사, tosa, 핏불, 피트불, pitbull, 로트와일러, 로트바일러, rottweiler, 스태퍼드셔, 스테퍼드셔, 스태포드셔, staffordshire, 스태피, staffy 중 하나가 들어 있으면 맹견으로 봅니다. 견종을 `MIXED`(믹스견)로 고른 맹견 잡종은 판별하지 못합니다.

## 친구 찾기

후보는 내 동네 인증과 같은 시도, 시군구에서 인증한 회원의 활성 프로필 전체입니다. `WalkFriendQueryService`가 같은 시군구의 동네 인증과 그 회원들의 프로필을 한 번에 읽고 아래를 걸러 낸 뒤 `WalkMatching`(도메인)이 친구 종류, 점수, 추천 이유를 정하고 정렬합니다. 페이지는 정렬한 목록을 메모리에서 잘라 만듭니다.

- 본인, 내가 차단했거나 나를 차단한 회원(`BlockFinder.findBlockRelatedUserIds`), 탈퇴 회원, 회원 프로필(닉네임)이 없는 회원, 연결된 강아지가 없거나 다른 회원의 강아지인 프로필
- 동네 인증이 만료된 프로필(추천 목록에서만). 내 인증의 만료 여부는 보지 않습니다.
- 두 강아지의 몸무게 비가 3배를 넘는 프로필. 어느 한쪽 몸무게가 없으면 통과합니다.

차단을 조회 뒤에 걸러도 되는 이유는 DB에서 페이지를 자르지 않기 때문입니다([community-block.md](community-block.md)는 DB 커서 페이지라 서브쿼리로 거릅니다). 시군구 하나의 프로필 수가 많아지면 DB에서 거르고 자르는 방식으로 바꿔야 합니다.

| 규칙 | 내용 |
|---|---|
| 친구 종류 | 상대가 `mentor=true`이고 `FRIENDLY`, `INDIFFERENT`이면 `MENTOR`(산책 선배), 나머지는 `PEER` |
| `LEARN` 필터 | `MENTOR`만 |
| `PRACTICE` 필터 | `PEER`만. 나와 상대가 모두 `NERVOUS`, `REACTIVE`이면 뺌 |
| `SAME_BREED` 필터 | 견종 값(`Breed`)이 같은 프로필 |
| `LIKED` 필터 | 내가 관심을 표시한 프로필 |
| 점수 | 같은 동 +3, 같은 견종 +2, 나이 차 2살 이하 +1, 시간대 겹침 +1, 상대가 MENTOR이고 내 want가 LEARN, BOTH +2 |
| 정렬 | `ALL`이면 want LEARN은 MENTOR 먼저, PRACTICE는 PEER 먼저. 그다음 점수, 사진 있는 프로필, 프로필 수정 시각(최근 활동), 프로필 ID 내림차순 |
| 추천 이유 | 같은 견종, 같은 동네, 차분해요(INDIFFERENT), 반가워해요(FRIENDLY), 나이 비슷, 시간대 겹침 순으로 해당하는 것 최대 3개 |

- 시간대가 비어 있는 프로필은 모든 시간이므로 어느 프로필과도 겹친다고 봅니다.
- 견종 이유는 견종 이름의 마지막 글자 받침에 따라 "같은 푸들이에요", "같은 말티즈예요"로 씁니다.
- "최근 활동"은 프로필 수정 시각(`updated_at`)입니다. 앱을 연 시각이나 채팅 시각은 보지 않습니다.
- 친구 상세, 관심, 신고는 같은 확인을 거칩니다. 인증이 만료된 상대도 상세, 관심, 신고는 됩니다(산책 중 사고 신고를 막지 않기 위함). 없는 프로필, 내 프로필, 차단 관계, 범위 밖, 몸무게 조건 밖은 모두 `WALK_FRIEND_NOT_FOUND`(404)로 구분하지 않습니다.
- 관심 해제는 확인 없이 지웁니다. 차단한 뒤에도 해제할 수 있어야 하기 때문입니다.
- 관심(`walk_likes`)은 `INSERT … ON CONFLICT DO NOTHING`으로 저장해 동시 요청에도 한 행만 남습니다.
- 프로필 신고는 report 모듈의 `WALK_PROFILE` 대상으로 저장합니다([report.md](report.md)).

## 산책 채팅

| 테이블 | 내용 |
|---|---|
| `walk_conversations` | 회원 두 명의 대화. `user_a_id`에 항상 작은 회원 ID, `(user_a_id, user_b_id)` 유니크. `updated_at`은 마지막 메시지 시각 |
| `walk_messages` | 텍스트 메시지(최대 1000자). `client_message_id` 전역 유니크 |
| `walk_conversation_reads` | 참여자별 마지막으로 읽은 메시지 ID |

- 대화 열기는 `INSERT … ON CONFLICT DO NOTHING` 뒤 다시 조회하므로 두 회원이 동시에 열어도 대화는 하나입니다. 상대가 프로필을 그만뒀으면 열 수 없지만 이미 있는 대화는 계속 씁니다.
- 접근은 대화 참여 여부만 봅니다. 상담 채팅과 달리 ADMIN, EXPERT 권한을 보지 않으므로 상담원도 참여자가 아니면 `WALK_CHAT_ACCESS_DENIED`(403)입니다.
- 전송은 대화를 쓰기 잠금으로 읽은 뒤 `client_message_id`로 기존 메시지를 찾고, 있으면 그대로 돌려줍니다. 그다음 양방향 차단을 확인합니다. 차단 관계면 전송만 `WALK_CHAT_BLOCKED`(403)이고 목록, 메시지 조회는 됩니다.
- 대화 목록은 메시지가 있는 대화만 마지막 메시지 시각 내림차순으로 모두 돌려줍니다(페이지 없음).
- 안 읽은 수는 상대가 보낸 메시지 중 읽은 위치 뒤의 메시지입니다. 읽음 표시는 `GREATEST`로 저장해 뒤로 돌아가지 않습니다.
- 수신은 상담 채팅과 같이 채팅방이 켜져 있을 때 앱이 `messages/new?after=`를 주기적으로 조회합니다.

### 새 메시지 푸시

`WalkChatModifyService.send`가 `WalkMessageSentEvent`를 발행하고, `WalkChatNotificationService`가 커밋 뒤 현재 요청 스레드에서 notification의 `EventNotificationDispatcher`를 한 번 호출합니다. 상담 채팅(`ChatMessageNotificationService`)과 같은 방식입니다.

| 항목 | 값 |
|---|---|
| 알림 종류 | `WALK_CHAT`. 기본값 켬, 기존 FID 등록 회원은 마이그레이션으로 켬 |
| 제목 | `{보낸 회원 닉네임}님의 산책 메시지`. 닉네임이 없으면 `산책 친구님의 산책 메시지` |
| 본문 | 메시지 앞 100자 |
| 딥링크 | `meongcoach://walk-chat/{conversationId}` |

- 롤백된 메시지와 같은 `client_message_id`로 다시 보낸 메시지는 발송하지 않습니다.
- 발송 실패는 경고 로그만 남기고 메시지 저장 결과에 영향을 주지 않으며 재시도하지 않습니다.
- 앱의 알림 설정 화면에는 아직 `WALK_CHAT` 항목이 없어 끌 수 없습니다.

## 로컬 확인용 데이터

로컬 프로파일은 dev DB에 붙고 시드 적재 방식이 없어([profiles.md](profiles.md)) 산책 프로필 시드를 두지 않았습니다. 운영 DB에도 더미 프로필을 넣지 않습니다.
