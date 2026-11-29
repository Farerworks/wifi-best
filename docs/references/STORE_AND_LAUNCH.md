# 스토어 등록과 출시·홍보 참고 자료

작성: 2026-11-29 · 조사 문서 (앱 이름은 아직 정하는 중이라 이 문서에서는 "우리 앱"이라고 써요)
관련 문서: [docs/launch/LAUNCH.md](../launch/LAUNCH.md)(출시 체크리스트), [docs/launch/PROMO.md](../launch/PROMO.md)(글 초안)

---

## 한 줄 요약

**F-Droid(또는 더 빠른 IzzyOnDroid)로 먼저 내고, 그동안 구글 플레이 비공개 테스트(12명·14일)를 돌린 뒤,
"만든 이유 + 솔직한 한계"를 담은 글로 GeekNews → 디스콰이엇 → Reddit 순서로 소개해요.**
스토어 글은 "기능 목록"이 아니라 "이 자리에서 뭐가 좋아지나"로 시작해요.

---

## 1. F-Droid

### 1-1. 필요한 메타데이터 (fastlane 구조)

F-Droid는 우리 저장소 안의 `fastlane/metadata/android/<언어>/` 폴더를 읽어요. **그림(아이콘, 스크린샷)은 이 방법으로만 넣을 수 있어요.**
`en-US`는 다른 언어가 없을 때 쓰는 기본 언어예요.

| 파일 | 제한 | 우리 상태 (v0.9.0) |
|---|---|---|
| `title.txt` | 50자 | 있음 |
| `short_description.txt` | **80자, 필수** | 있음 (ko 34자, en 68자) |
| `full_description.txt` | **4000자, 필수**. 간단한 HTML(`<b>`, `<ul>`, `<li>`, `<i>` 등)만 됨 | 있음 |
| `changelogs/<versionCode>.txt` | 500자. 파일 이름은 versionCode 숫자 그대로 (`10.txt`) | 8, 9, 10 있음 |
| `images/icon.png` | 보통 512×512 | 있음 |
| `images/featureGraphic.png` | 가로형 배너, 설명 위에 크게 나옴 (보통 1024×500) | **없음 → 만들 것** |
| `images/phoneScreenshots/1.png, 2.png …` | 번호 순서대로 보여줌 | 6장 있음 |
| `video.txt` | 선택, 소개 영상 주소 | 없음 (괜찮음) |

알아둘 점
- F-Droid는 **가장 최신 릴리스(태그)**에 들어 있는 메타데이터만 읽어요. 바꾸면 새 태그를 찍어야 반영돼요.
- 폴더를 앱 모듈(`app/`) 안에 두면 못 읽어요. 지금처럼 저장소 맨 위 `fastlane/`가 맞아요.
- F-Droid 앱의 "최신" 탭에 나오려면 이름, 아이콘, 요약, 설명, 라이선스, **새 소식(changelog)**, **그림 1개 이상**, 번역 1개 이상이 있어야 해요.

### 1-2. 등록 절차 (fdroiddata 머지 리퀘스트)

1. **조건 확인**: 공개 저장소 + 자유 라이선스 + 비자유 라이브러리(Firebase, 구글 플레이 서비스 등) 없음. 우리는 AndroidX·Kotlin·Room만 써서 통과 가능성이 높아요.
2. **릴리스마다 태그**를 찍어요 (예: `v0.9.0`).
3. GitLab에서 `fdroiddata` 저장소를 포크하고, 앱 ID 이름으로 브랜치를 만들어요.
4. `metadata/<앱ID>.yml` 파일을 써요: 저자, 라이선스, 소스 주소, `Builds` 블록, 자동 업데이트 설정.
5. `fdroid lint`, `fdroid build` 등으로 확인하거나, 포크에 올려서 CI가 검사하게 해요.
6. 머지 리퀘스트(MR)를 열고, 검토하는 사람의 질문에 빨리 답해요.
7. 합쳐지면 보통 **24~48시간 뒤** 공식 저장소에 나와요. (검토 대기 자체는 몇 주 걸릴 수 있어요)

### 1-3. 재현 가능한 빌드 (Reproducible builds)

- 뜻: 누가 같은 소스로 빌드해도 **똑같은 APK**가 나오는 것. F-Droid가 우리 서명 APK와 자기가 빌드한 것을 비교해서 같으면 **우리 서명 그대로** 배포해요.
- 좋은 점: 구글 플레이·GitHub에서 받은 사람도 F-Droid로 업데이트를 이어 받을 수 있어요(서명이 같아서).
- 필수는 아니에요. 다만 **처음부터 정하는 게 좋아요.** 나중에 서명이 바뀌면 사용자가 앱을 지우고 다시 깔아야 해요.
- 설정: yml에 `Binaries`(우리 APK 주소)와 `AllowedAPKSigningKeys`(우리 키 지문)를 적어요.

### 1-4. 안티피처 (Anti-Features)

F-Droid가 "이 앱에 이런 점이 있어요"라고 붙이는 경고 표시예요.

| 표시 | 뜻 | 우리 앱 |
|---|---|---|
| Ads / Tracking | 광고 / 몰래 기록·전송 | 해당 없음 |
| NonFreeNet | 비자유 네트워크 서비스를 홍보하거나 **전적으로 의존** | 속도 측정이 Cloudflare를 씀. 앱 전체가 의존하진 않아서 안 붙을 수도 있지만, **검토자가 정해요** |
| TetheredNet | 바꾸기 어려운 서비스에 묶임 | 서버 주소를 바꿀 수 있으면 해당 안 됨 |
| NonFreeAssets | 비자유 그림·소리 | Pretendard는 OFL이라 괜찮음 |

팁: 설명에 "속도 측정은 누를 때만 Cloudflare 공개 주소로 연결돼요"라고 **먼저 솔직하게** 써 두면 검토가 쉬워요.

### 1-5. 더 빠른 길: IzzyOnDroid

- F-Droid 앱에 저장소를 추가해서 쓰는 **별도 저장소**예요. 기준이 F-Droid보다 조금 덜 엄격하고 빨라요.
- 우리가 **GitHub 릴리스에 올린 서명 APK**를 그대로 가져가요 (F-Droid처럼 다시 빌드하지 않음).
- 조건: 자유 라이선스, 추적·광고 없음, APK 30MB 안쪽(대략), 디버그 APK 아님, **태그된 GitHub/Codeberg 릴리스**.
- 신청: Codeberg의 `IzzyOnDroid/repodata` 이슈에 "[AppRequest]"로 올려요. fastlane 폴더가 있는지 물어봐요 (우리는 있음).

---

## 2. 구글 플레이

### 2-1. 글자 수 제한과 규칙

| 항목 | 제한 |
|---|---|
| 앱 이름 | **30자** |
| 짧은 설명 | **80자** (가장 큰 장점 요약) |
| 자세한 설명 | 4000자 |

꼭 지킬 규칙 (구글 공식)
- 이름에 이모지, 전부 대문자, "무료", "광고 없음", "#1", "올해의 앱" 같은 말 **금지**.
- 설명에 순위·성능 자랑, 다른 앱과 비교, 키워드 나열, 출처 없는 후기 **금지**.
- 자세한 설명에 짧은 설명을 그대로 반복하지 말 것. 첫 몇 문장에 가장 강한 장점을.
- 주의: 앱 이름에 "베스트(best)" 같은 순위 느낌 단어가 들어가면 심사에서 문제될 수 있어요(규칙은 "#1"을 예로 듦). 이름 정할 때 참고하세요.

### 2-2. 스크린샷

- 휴대폰: **2~8장**, PNG/JPEG, 한 변 320~3840px, **긴 변이 짧은 변의 2.3배 이하**.
- 추천(추천 노출 조건): 4장 이상, 9:16 세로, 1080×1920 이상.
- **첫 3장이 가장 중요해요.** 구글은 첫 3장에서 실제 화면(UI)을 최대한 보여주라고 해요.
- 위에 문구(캡션)를 넣어도 되지만 **그림의 20% 이하**. 작은 글씨 금지, "지금 다운로드" 같은 말 금지.
- 상태 표시줄은 알림 없이 깨끗하게, 배터리·와이파이 아이콘은 가득 찬 상태로. 손가락·사람 사진 금지.
- 스크린샷마다 대체 텍스트(140자 이하)를 붙여요.

⚠️ **우리 상태**: `phoneScreenshots/4~6.png`가 1200×4500(3.75배)이라 **플레이 규칙(2.3배)에 걸려요.** 플레이용은 9:16(예: 1080×1920)으로 다시 만들어야 해요. 1~3번(1200×2640, 2.2배)은 통과하지만 9:16은 아니에요.

### 2-3. 그래픽

- **기능 그래픽(feature graphic)**: 1024×500, JPEG 또는 알파 없는 PNG, **필수**. 중요한 건 가운데에. 흰색·검정·짙은 회색 배경은 스토어 배경에 묻혀요. 폰 그림, 다른 회사 로고 금지.
- **아이콘**: 512×512, 32비트 PNG, 1MB 이하. 순위·가격 배지 금지.
- F-Droid용 `featureGraphic.png`도 같은 그림을 쓰면 돼요.

### 2-4. ASO(검색 잘 되게 하기) 기초

- 사람들이 검색할 말을 **자연스러운 문장 안에** 넣어요: "와이파이", "카페 와이파이", "와이파이 속도", "끊김", "Wi-Fi".
- 짧은 설명 = 검색 결과에 보이는 한 줄. 기능 이름보다 **얻는 것**을 써요.
- 한국어/영어 설명을 따로 써요 (자동 번역보다 직접 쓴 것이 나아요).

### 2-5. 새 개인 개발자 계정의 테스트 조건 (2026-11 확인)

- 2023-11-13 이후 만든 **개인** 계정은 정식 출시 전에 **비공개 테스트**를 해야 해요.
- 조건: 테스터 **12명 이상**이 **14일 연속** 참여 중이어야 신청 가능. 중간에 나갔다 다시 들어오면 그 사람 날짜는 다시 셈.
- 신청할 때 질문: 테스터 모집이 쉬웠나, 테스터가 모든 기능을 써 봤나, 받은 의견과 고친 점, 대상 사용자, 앱의 가치, 첫해 예상 설치 수.
- 조직(회사) 계정은 이 조건이 없지만 D-U-N-S 번호가 필요해요.
- 팁: 12명 딱 맞추지 말고 **15~20명** 모아요. 받은 의견과 고친 내용을 메모해 두면 신청서 쓰기 쉬워요.

---

## 3. 한국식 스토어 문구 (토스·당근 스타일)

실제 예
- 당근: "당신 근처의 지역 생활 커뮤니티" — 누가(당신) + 어디서(근처) + 뭔지, 한 줄.
- 토스: "금융이 쉬워진다" — 기능이 아니라 **바뀌는 경험** 하나만.

토스 UX 라이팅에서 가져올 원칙
- **군더더기 빼기**: 뜻에 보탬 안 되는 말은 지워요.
- **어려운 말 없애기(Zero Jargon)**: "RSSI", "채널 혼잡도" 대신 "신호", "붐비는 정도".
- **사용자가 느끼는 이득**을 먼저. 혜택만 강조하다 핵심 정보를 가리면 안 돼요.
- 두 문장을 "~하고"로 잇지 말고 나눠요.

우리 짧은 설명 후보 (80자 안쪽, 해요체)
- A. "지금 이 자리에서 가장 좋은 와이파이, 점수와 이유로 알려줘요" (지금 것과 거의 같음)
- B. "카페·도서관에서 안 끊기는 와이파이를 바로 골라 드려요"
- C. "와이파이 고르기, 이제 감이 아니라 점수로"

---

## 4. 좋은 스토어 페이지 예시 (F-Droid)

| 앱 | 잘하는 점 | 우리가 따라 할 것 |
|---|---|---|
| **Organic Maps** | 첫 문장에 "개인정보 우선, 100% 오프라인, 100% 무료"를 몰아 넣고, **굵은 제목 섹션**(오프라인 / 빠름 / 개인정보 우선)으로 장점을 나눔. 비자유 지도 데이터(NonFreeAssets)를 숨기지 않음 | 첫 문장에 "광고·계정·위치 수집 없음". 섹션 제목을 장점 단위로 |
| **Aegis** (2FA) | 요약이 "무료·안전·오픈소스"로 정체성이 분명. 섹션(암호화, 정리, 백업, 옮겨오기)마다 짧은 문단. 스크린샷 8장, 재현 가능 빌드 표시 | "다른 앱에서 옮겨오기"처럼 **걱정을 풀어주는 섹션** 하나 (예: "위치 권한은 왜 필요해요?") |
| **Catima** (포인트 카드) | "권한이 아주 적어요. 인터넷 접근 없음, 광고 없음"을 맨 앞에. 40개+ 언어 직접 번역 강조 | 권한 설명을 앞쪽에. 단, 실제 권한과 말이 어긋나면 신뢰가 깨지니 정확하게 |
| **WiFiAnalyzer** (같은 분야) | 요약 "Optimize your Wi-Fi network" 한 줄 + 기능 13개 목록. 스크린샷 16장(폰·태블릿) | 우리와 비교 대상. 이 앱은 **그래프를 보여주고 판단은 사용자에게** 맡김 → 우리는 "판단까지 해 준다"를 앞에 |

공통점: ① 한 줄 요약이 정체성 ② 굵은 섹션 제목 ③ 개인정보·오픈소스를 숨기지 않고 자랑 ④ 최신 변경 사항(changelog)이 위에 보임.

---

## 5. 우리 스크린샷 계획 (5~6장, 순서대로)

플레이용은 9:16(1080×1920 이상), 캡션은 위쪽 20% 안. F-Droid도 같은 그림을 써도 돼요.

| 순서 | 화면 | 캡션 (한국어) | 지금 있는 파일 |
|---|---|---|---|
| 1 | 메인 목록 + 맨 위 "베스트" 카드 | **지금 이 자리, 가장 좋은 와이파이부터** | `docs/screenshots/1_list.png` |
| 2 | 1위가 지금 와이파이보다 나은 이유 비교 | **지금 와이파이보다 왜 나은지 알려줘요** | (새로 찍기, `4_detail_connected` 일부) |
| 3 | 상세 시트: 점수 내역(신호·대역·혼잡도·보안·안정성) | **점수마다 이유가 있어요** | `3_detail_best.png` |
| 4 | 좋은 자리 찾기 미터 | **걸어 다니며 신호 좋은 자리를 찾아요** | (새로 찍기) |
| 5 | 채널 그래프 | **붐비는 채널을 한눈에** | (새로 찍기) |
| 6 | 첫 실행 안내 3쪽 (또는 개인정보 화면) | **위치 수집·광고·계정 없이, 폰 안에서만** | `10_intro.png` |

- 1~3번이 가장 중요해요: "무엇을 해 주나(1위)" → "왜 바꿔야 하나(비교)" → "믿을 수 있나(이유)".
- 2번 "1위가 왜 나은지"는 다른 와이파이 앱에 없는 우리만의 장점이라 앞에 둬요.
- 캡션에 "1위", "최고" 같은 말은 화면 속 순위를 뜻해도 오해받을 수 있어서 "가장 좋은"처럼 풀어 써요.
- 영어 캡션: 1 "The best Wi-Fi from your seat, first" / 2 "See why it beats your current Wi-Fi" / 3 "Every score comes with a reason" / 4 "Walk around to find a better seat" / 5 "Crowded channels at a glance" / 6 "No location tracking, no ads, no account".

---

## 6. 홍보 채널 표

| 채널 | 언어 | 맞는 시기 | 규칙 / 주의 |
|---|---|---|---|
| **GeekNews** (news.hada.io) **Show GN** | 한국어 | F-Droid/APK로 **바로 써 볼 수 있을 때** | 직접 만든 건 반드시 **Show**로. 써 볼 수 없는 소개 페이지·블로그 글은 안 됨. 같은 프로젝트를 짧은 기간에 다시 올리면 제한. 추천(투표) 부탁 금지. 단축 URL 삭제 |
| **디스콰이엇** (disquiet.io) | 한국어 | **출시 전부터** (메이커 로그로 과정 기록) | 만드는 사람끼리 피드백 주는 곳. 프로덕트 등록 후 로그를 연결. 과정 이야기가 잘 맞음 |
| **클리앙** | 한국어 | 출시 후, 사용자 의견이 필요할 때 | 사이트 규칙상 홍보 목적 글은 금지(직접홍보 게시판은 **기업회원만**). 개발한당 게시판은 **링크 없이** 내용 위주로만 허용된다는 공지가 있음. 실제로 앱 소개 글이 삭제된 사례 있음 → **올리기 전 공지 꼭 확인** |
| **커리어리** | 한국어 | 출시 후 | 개발자·직장인 커뮤니티. "1인 개발 회고"처럼 배운 점 중심 글이 맞음 (공식 홍보 규칙은 확인 못 함) |
| **블로그 / 브런치** | 한국어 | 언제나 (다른 채널에 걸 링크용) | 내 공간이라 규칙 부담 없음. "왜 만들었나", "점수 공식" 글을 써 두고 다른 곳에서 링크 |
| **네이버 카페** (스마트폰·안드로이드·카공족 카페) | 한국어 | 출시 후 | 카페마다 홍보 규칙이 다르고 등급 제한이 많음. 가입 후 공지 확인, 활동 없이 바로 올리면 강퇴될 수 있음 |
| **IzzyOnDroid** | 영어 | **가장 먼저** (F-Droid 대기 중) | 홍보 채널이라기보다 배포 경로. GitHub 릴리스 서명 APK 필요 |
| **r/fossdroid** | 영어 | F-Droid/Izzy에 올라간 뒤 | 자유 소프트웨어만. 개발자가 자기 앱 소개 가능(Development 플레어). 비자유 앱 언급 금지 |
| **r/androidapps** | 영어 | 영어 스토어 글 준비 후 | 정확한 규칙은 사이드바에서 확인 필요. 형제 서브레딧 r/Android는 개발자 글에 "자세한 본문, 계정 3개월 이상, 댓글에 답하기"를 요구 → 비슷하게 준비 |
| **r/opensource** | 영어 | ⚠️ 지금은 비추천 | 2026-10 규칙 변경: **AI 도움으로 만든 프로젝트 금지**, 1년 이상 유지보수·기여자 3명 이상 요구. 우리는 1인·AI 도움 개발이라 해당 안 됨 |
| **Hacker News Show HN** | 영어 | F-Droid 등록 후 | 바로 써 볼 수 있어야 함(가입·이메일 요구 X). 친구에게 추천 부탁 금지(투표 조작). 직접 만들었고 댓글에 답할 수 있어야 함. 점수 공식 같은 기술 이야기가 잘 맞음 |
| **Product Hunt** | 영어 | 플레이 출시 후 (가장 마지막) | 새 계정은 1주 지나야 올릴 수 있음. 태그라인 60자, 이름 40자, 갤러리 1270×760 3장 이상, 메이커 첫 댓글 필수급. 자정(태평양 시간)에 시작. "추천해 주세요" 부탁 금지 |
| **AlternativeTo** | 영어 | F-Droid 등록 후 | 무료로 "Suggest new application" 등록, 관리자 승인. WiFiAnalyzer 등 비슷한 앱의 대안으로 등록하면 검색에 잘 걸림 |

---

## 7. 출시 순서 제안 (단계별)

1. **준비 (지금)**: `featureGraphic.png`(1024×500) 만들기 · 스크린샷 9:16으로 다시 찍기 · 짧은 설명 확정 · 설명에 Cloudflare 속도 측정 솔직하게 적기 · 재현 가능 빌드로 갈지 결정.
2. **GitHub 공개 + 첫 릴리스**: 태그 `v1.0.0`, 서명 APK를 릴리스에 첨부.
3. **IzzyOnDroid 신청** (며칠 안에 받을 수 있음) + **F-Droid MR 열기** (몇 주 걸릴 수 있음). 동시에.
4. **구글 플레이 비공개 테스트 시작**: 테스터 15~20명, 14일. 모집은 디스콰이엇 메이커 로그·지인·스레드로.
5. **한국 1차 소개**: GeekNews Show GN (Izzy/F-Droid 링크로 바로 써 볼 수 있을 때) → 다음 주 디스콰이엇·블로그.
6. **F-Droid 등록 후 해외**: r/fossdroid → AlternativeTo → Show HN (하루에 하나씩, 주 단위로 나눠서).
7. **플레이 정식 출시 후**: 클리앙·네이버 카페(규칙 확인 뒤) · 커리어리 회고 · 마지막으로 Product Hunt.
8. 각 글의 댓글에 **24시간 안에 답하고**, 받은 의견은 이슈로 정리해 다음 버전에 반영.

---

## 8. 가져올 것 5가지

1. **첫 3장의 스크린샷 = 1위 카드 → "왜 지금 것보다 나은지" → 점수 이유.** 우리만의 장점(판단해 주고 설명해 줌)을 가장 먼저 보여줘요.
2. **플레이 규격 맞추기**: 스크린샷 9:16(지금 4~6번은 3.75배라 거절됨), `featureGraphic.png` 1024×500 새로 만들기. F-Droid에도 같이 넣기.
3. **IzzyOnDroid를 F-Droid와 동시에 신청**해서 "바로 써 볼 수 있는 링크"를 빨리 확보. GeekNews·Show HN 모두 "써 볼 수 있어야" 올릴 수 있어요.
4. **개인정보·Cloudflare를 첫 문단에 솔직하게** (Organic Maps·Catima 방식). 안티피처 검토도 쉬워지고 신뢰도 올라가요.
5. **플레이 비공개 테스트는 일찍, 테스터는 넉넉히(15~20명)**, 의견과 고친 점을 그때그때 기록해서 정식 출시 신청서에 써요.

---

## 출처

- F-Droid 메타데이터: https://f-droid.org/en/docs/All_About_Descriptions_Graphics_and_Screenshots/
- F-Droid 등록 절차: https://f-droid.org/en/docs/Submitting_to_F-Droid_Quick_Start_Guide/
- F-Droid 안티피처: https://f-droid.org/en/docs/Anti-Features/
- F-Droid 재현 가능 빌드: https://f-droid.org/en/docs/Reproducible_Builds/
- F-Droid 예시: https://f-droid.org/en/packages/com.beemdevelopment.aegis/ · https://f-droid.org/en/packages/me.hackerchick.catima/ · https://f-droid.org/en/packages/app.organicmaps/ · https://f-droid.org/en/packages/com.vrem.wifianalyzer/
- IzzyOnDroid 등록 기준: https://izzyondroid.org/docs/general/AppInclusionPolicy/ · 신청 예: https://codeberg.org/IzzyOnDroid/repodata/issues/759
- 구글 플레이 스토어 등록 정보 모범 사례: https://support.google.com/googleplay/android-developer/answer/13393723?hl=en
- 구글 플레이 그래픽·스크린샷 규격: https://support.google.com/googleplay/android-developer/answer/9866151?hl=en
- 구글 플레이 새 개인 계정 테스트 조건: https://support.google.com/googleplay/android-developer/answer/14151465?hl=en
- 당근 플레이 페이지: https://play.google.com/store/apps/details?id=com.towneers.www&hl=ko
- 토스 앱스토어 소개: https://apps.apple.com/kr/app/%ED%86%A0%EC%8A%A4/id839333328
- 토스 UX 라이팅 인터뷰: https://toss.im/tossfeed/article/uxwriter-interview
- 요즘IT 토스 UX 라이팅: https://yozm.wishket.com/magazine/detail/1262
- GeekNews 이용법(Show 규칙): https://news.hada.io/guidelines
- 디스콰이엇 메이커로그 소개: https://news.hada.io/topic?id=5637
- 클리앙 이용규칙·개발한당: https://www.clien.net/service/board/rule/10707403 · https://www.clien.net/service/board/cm_app/15199283
- Hacker News Show HN 규칙: https://news.ycombinator.com/showhn.html
- Product Hunt 제품 페이지 가이드: https://help.producthunt.com/en/articles/17834537-4-build-your-product-page
- AlternativeTo FAQ: https://alternativeto.net/faq
- r/opensource 2026-10 규칙 변경 기사: https://winbuzzer.com/2026/10/27/reddits-open-source-forum-bans-ai-assisted-projects-xcxwbn/
- r/Android 개발자 규칙(미러): https://axebps-redlib.hf.space/r/Android/wiki/rulesandregs
- r/fossdroid 규칙(미러, 최신 여부 확인 필요): https://redlib.hackliberty.org/r/fossdroid/comments/1itot5a/rules_update_20240219
