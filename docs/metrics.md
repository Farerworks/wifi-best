# 주간 숫자 점검

> 앱은 사용 기록을 모으지 않아요. 그래서 **앱 밖에 공개된 숫자**만 일주일에 한 번 적어요.
> 언제: **매주 수요일**. 시작한 날: 2026-12-02 (사용자 결정). 왜 이 숫자들인지는 [references/GROWTH.md](references/GROWTH.md) 3장에 있어요.
> 누가: 본부실에 "숫자 점검"이라고 말하면 본부가 재서 한 줄 적고 커밋해요. 직접 하셔도 돼요.

## 기록

새 줄은 **맨 아래**에 적어요.

| 날짜 | 1.0 이후 받은 횟수 | 전체 받은 횟수 | 이번 주 늘어난 수 | 별 | 포크 | 이슈·글 | 14일 방문 (순방문) | 들어온 곳 상위 3 | 메모 |
|---|---|---|---|---|---|---|---|---|---|
| 2026-12-02 | 3 | 17 | 출발점 | 0 | 0 | 0 | 0 (0) | 없음 | 저장소 공개, 1.0.0 출시. 지금까지 받은 횟수는 대부분 우리가 직접 받은 것 |

## 재는 방법 (약 10분)

1. 받은 횟수 (버전별, 합계):
   ```powershell
   gh api repos/Farerworks/wifi-best/releases --jq '.[] | .tag_name as $t | .assets[] | "\($t) \(.name) \(.download_count)"'
   ```
   ```powershell
   gh api repos/Farerworks/wifi-best/releases --jq '[.[].assets[].download_count] | add'
   ```
2. 별·포크·이슈:
   ```powershell
   gh api repos/Farerworks/wifi-best --jq '{stars:.stargazers_count, forks:.forks_count, issues:.open_issues_count}'
   ```
3. 방문과 들어온 곳 (**14일만 남아요**, 저장소 주인만 볼 수 있어요):
   ```powershell
   gh api repos/Farerworks/wifi-best/traffic/views --jq '{count, uniques}'
   ```
   ```powershell
   gh api repos/Farerworks/wifi-best/traffic/popular/referrers --jq '.[] | "\(.referrer) \(.count)"'
   ```
4. 올린 소개 글(GeekNews, 스레드 등)의 추천·댓글 수를 메모 칸에 적어요.
5. 위 표에 한 줄 더하고 커밋해요.

## 숫자 읽는 법

- **받은 횟수는 설치 수가 아니에요.** 두 번 받은 사람, 받고 안 깐 사람, 로봇이 섞여 있어요. 그래서 크기보다 **늘어나는 흐름**을 봐요.
- 자라고 있다는 신호:
  - 우리가 글을 올리지 않은 주에도 받은 횟수가 조금씩 늘어요.
  - 모르는 사람이 처음으로 이슈나 질문을 올려요.
  - 들어온 곳에 우리가 글을 올리지 않은 사이트가 나타나요.
- 매달 첫 수요일에는 한 달치를 비교하고, 어느 글·채널이 사람을 가장 많이 데려왔는지 메모해요.
- F-Droid나 플레이에 올라가면 그 숫자를 담을 칸을 더해요 (방법: GROWTH.md 3-3).
