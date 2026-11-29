# 결정 기록 (Decisions)

> 언제, 무엇을, 왜 정했는지 한 줄씩 쌓아 가는 문서예요. 새 결정은 **맨 위**에 적어요.
> 정리는 본부 세션(1 본부실 [BF])이 맡아요. 각 세션이 일을 마치면 본부가 읽고 여기에 옮겨 적어요.
> 자세한 내용은 오른쪽 문서에 있어요. 조사 문서(`references/`)에는 조사 내용만 있고, 결정은 이 문서에만 적어요.

## 아직 정하지 않은 것

| 무엇 | 선택지 | 어디서 정하나 |
|---|---|---|
| 영문 표기 | `Bestifi` / `BestiFi` | 본부 |
| 도메인 | `bestifi.app` 구매 여부 | 본부 |
| 저장소 공개 시점과 이름 | 지금은 비공개 `Farerworks/wifi-best` | 본부 |
| 구글 플레이 개발자 등록 | 25달러, 한 번만 내요. 출시 순서상 나중이에요 | 본부 |
| `@bestifi` 같은 앱 이름 아이디를 미리 잡아 둘지 | 글은 안 올리고 이름만 확보해 두는 방법이에요 | 본부 |
| 후원 링크 | GitHub Sponsors 추천 | 본부 |
| 오픈소스 준비물 5가지 (서명 지문 공개, 이슈 양식, 참여 안내, 변경 기록 형식, 후원 파일) | 조사에서 제안된 것이에요. 저장소를 공개하기 전에 하면 돼요 | 본부 → [references/OPEN_SOURCE.md](references/OPEN_SOURCE.md) 8장 |

## 2026-11-29

| 결정 | 이유 | 자세히 |
|---|---|---|
| 앱 아이콘은 **C1 "자리 핀 + 와이파이"**: 코발트 바탕에 흰 지도 핀, 핀 머리 안에 와이파이 모양. 점수 링은 앱 안에서만 써요 | "내 자리에서 잡히는 최고의 와이파이"라는 앱의 뜻이 아이콘 하나로 바로 보여요 | [design/DIRECTION.md](design/DIRECTION.md) 7장, [design/icon-concept-c.html](design/icon-concept-c.html) |
| 홍보는 **스튜디오 계정 하나**(Farerworks Studio)로 해요. 앱 전용 계정은 나중에 사용자가 많아지면 만들어요 | 과정을 보여 주는 홍보는 사람(스튜디오)을 따라오는 방식이라, 계정 하나에 모으는 게 유리해요. 앞으로 만들 앱들도 같은 계정에서 보여 줄 수 있어요 | [launch/PROMO.md](launch/PROMO.md) |
| 문구 고치기 5가지(dBm·AP 숫자 빼기, 스캔 제한 설명, 문제 문구에 할 일 붙이기, "항상 허용" 안내, 개인정보 문장 통일)는 **디자인 적용 때 같이** 해요 | 같은 화면을 두 번 고치지 않고 한 번에 끝내려고요 | [references/COPY_AND_PERMISSIONS.md](references/COPY_AND_PERMISSIONS.md) 7장 |
| 출시 순서는 **오픈소스 스토어 먼저**: IzzyOnDroid → F-Droid, 구글 플레이는 나중에 | 빨리 "써 볼 수 있는 링크"를 만들어서 GeekNews, 디스콰이엇에 소개하기 위해서예요 | [references/STORE_AND_LAUNCH.md](references/STORE_AND_LAUNCH.md) 7장 |
| 스크린샷은 9:16 비율로 다시 찍고, `featureGraphic.png`(1024×500)를 새로 만들어요 | 플레이 규격에 맞춰 두면 F-Droid에서도 그대로 써요 | [references/STORE_AND_LAUNCH.md](references/STORE_AND_LAUNCH.md) 8장 |
| 다음에 넣을 기능 4가지: 업로드 속도와 응답 속도, 홈 화면 위젯, 기록 화면(+파일로 내보내기), 수상한 와이파이 경고. Wi-Fi 6/7 표시는 나중에 | 경쟁 앱 12개를 비교해 보니 우리에게 빠진 것 중 가장 쓸모 있는 것들이에요 | [references/FEATURES.md](references/FEATURES.md) 3·6장 |
| 홍보 계정은 인스타그램을 먼저 만들고, 스레드는 그 계정으로 가입해요 | 스레드는 인스타 계정으로 가입하고 아이디도 같아져요 | [launch/PROMO.md](launch/PROMO.md) |
| 전략(우선순위, 시점)은 본부에서 정하고, 홍보 세션은 글과 준비물을 만들어요 | 결정은 한곳에서, 실행은 나눠서 하기 위해서예요 | [STATUS.md](STATUS.md) |
| 아이콘은 이모지를 빼고 둥근 선 아이콘 한 벌로 통일해요 | 화면마다 다르던 느낌을 하나로 맞춰요 | [design/DIRECTION.md](design/DIRECTION.md) 6장 |
| 색은 두 개만 써요: 코발트 파랑 `#2150D8`과 진한 글자색. 그 밖의 색은 점수 색뿐이에요 | 적은 색으로 분명한 얼굴을 만들어요. 새별팜팜에서는 이 느낌만 빌리고 색은 가져오지 않아요 | [design/DIRECTION.md](design/DIRECTION.md) 2장 |
| 레퍼런스에서 가져올 것 5가지를 모두 채택해요. 점수 숫자는 크게, 상세 화면의 자세한 내용은 접어 둬요 | 결론을 먼저 보여 주고, 정직한 계산은 숨기지 않고 접어 두기 위해서예요 | [design/REFERENCES.md](design/REFERENCES.md) |
| 화면에 보이는 이름은 새 디자인과 함께 한 번의 업데이트로 바꿔요 | 사용자가 변화를 한 번만 겪게 하려고요 | [STATUS.md](STATUS.md) |
| 패키지 이름, PC 폴더 `wifi-best`, GitHub 저장소 이름은 지금은 그대로 둬요 | 패키지를 바꾸면 폰에서 다른 앱이 돼요. 폴더를 바꾸면 세션들이 길을 잃어요 | — |
| 앱 이름은 **베스티파이 / Bestifi**로 정해요 (판정 "조심") | 이전 이름과 이어지고, "단짝 친구처럼 골라 준다"는 뜻이 있어요. 9류에 BESTie 상표가 있어서 출시 전에 다시 확인해요 | [NAMING.md](NAMING.md) |
| 일은 주제별 세션으로 나누고, 앱 코드는 본부 세션만 고쳐요 | 여러 세션이 같은 코드를 동시에 고치면 서로 덮어써요 | [STATUS.md](STATUS.md) |
| 로그인은 넣지 않아요 | 개인정보를 모으지 않는 앱이라 필요 없어요 | [privacy.md](privacy.md) |
| 광고 없이 오픈소스(Apache-2.0)로 내요 | 믿을 수 있는 앱, 오래 쓰는 앱이 되기 위해서예요 | [ROADMAP.md](ROADMAP.md) |
