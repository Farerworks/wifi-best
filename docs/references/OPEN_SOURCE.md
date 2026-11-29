# 오픈소스 프로젝트 운영 참고 자료 (OPEN_SOURCE)

2026-11-29 조사. 대상 버전: 우리 앱 0.9.0 (이름 미정이라 "우리 앱"으로 씁니다).
다른 프로젝트가 **어떻게 하는지 설명**한 것이고, 문구는 가져오지 않았습니다. 결정은 하지 않고 참고만 모았습니다.
`(일반 지식)` 표시는 이번에 웹에서 확인하지 못하고 기존에 알던 내용이라는 뜻입니다.

## 0. 지금 우리에게 있는 것 / 없는 것

| 있음 | 없음 |
|---|---|
| README.md(한·영, 스크린샷, 점수 공식, 개인정보, 빌드, F-Droid, 라이선스) | CONTRIBUTING.md, CODE_OF_CONDUCT.md, SECURITY.md |
| CHANGELOG.md(한·영, 버전별) | `.github/` 폴더 (이슈 양식, FUNDING.yml, Actions) |
| LICENSE(Apache-2.0), `third_party/pretendard/LICENSE.txt` | NOTICE 파일 |
| `fastlane/metadata/android/` en-US·ko-KR (설명, 스크린샷, changelogs 8·9·10) | 번역 플랫폼, 번역 현황 배지 |
| 앱 안 라이선스 화면(`res/raw/license_apache.txt`, `license_pretendard.txt`) | 후원 링크, 커뮤니티 채널 |
| docs/privacy.md | 스토어 "Get it on" 배지 (아직 등록 전) |

## 1. README

| 예시 앱 | 잘하는 점 | 우리에게 적용하면 |
|---|---|---|
| **Catima** | 맨 위에 버전 배지(IzzyOnDroid·F-Droid·Play), **재현 빌드 상태**, 번역 현황, Matrix 배지. 설치 배지(IzzyOnDroid, F-Droid, Obtainium, Play) 한 줄. 개인정보는 PRIVACY.md로 분리 | 우리도 `docs/privacy.md`가 이미 따로 있으니 README에는 3줄 요약 + 링크만 두면 됨. 등록 후 배지 줄 추가 |
| **Aegis** | 기능 → 스크린샷 → 다운로드 → **APK 서명 확인 방법(인증서 지문)** 순서. 기여 섹션에서 번역·버그·PR을 한 번에 안내 | "다운로드" 아래에 Farerworks 서명 키의 SHA-256 지문을 적으면 가짜 앱 구별에 도움 (FEATURES.md의 "가짜 복제 앱" 불만과 연결) |
| **Breezy Weather** | 다운로드 방법을 INSTALL.md로 분리, 서명 인증서 SHA-256 공개, 번역은 Weblate, 연락처(Issues·Discussions·Matrix) 섹션, **포크 이름 규칙** | 앱 이름이 정해지면 "포크할 땐 다른 이름·아이콘을 써 달라"는 한 줄을 License 옆에 두는 방식 참고 |
| **Organic Maps** | "왜 Organic인가" 섹션에서 **광고·추적·수집 없음**을 앞에 세움. 후원 섹션에 여러 방법(카드, GitHub Sponsors, Open Collective 등). 행동 강령 명시 | 우리 README의 "온디바이스 전용" 줄을 "왜 믿을 수 있나" 섹션으로 조금 키울 수 있음 |
| **WiFiAnalyzer (VREM)** | 우리와 같은 분야. 배지(스토어·CI·번역·라이선스), 개인정보(인터넷 권한 없음), **"비밀번호 해킹 앱이 아님"** 안내, Discussions 링크, 서명 지문은 SECURITY.md에 | "이 앱은 남의 와이파이 비밀번호를 알아내지 않습니다" 같은 오해 방지 한 줄은 우리에게도 유효 |
| **Material Files** | 배지 → 미리보기 → 기능 → "왜 또 하나의 파일 관리자?" → 라이선스 → 번역(Transifex). 짧고 깔끔 | "왜 또 하나의 와이파이 앱?" = FEATURES.md의 "우리만 가진 강점" 1~3번을 3줄로 |
| **Tusky** | 아이콘 + F-Droid·Play 배지만 있는 아주 짧은 README, 자세한 건 CONTRIBUTING.md로. (지금은 Codeberg로 이사, GitHub 저장소는 보관됨) | README가 길어지면(지금 168줄) 점수 공식 상세는 `docs/`로 빼는 선택지가 있음 |

### 1-1. "Get it on" 배지 규칙

- **F-Droid**: 이미지 `https://f-droid.org/badge/get-it-on.png` (또는 `.svg`), 한국어는 `get-it-on-ko`. 그림은 CC-BY-SA-3.0. **F-Droid 본 저장소에 있는 앱으로 링크**할 때 쓰는 배지입니다. 등록 전에 붙이면 안 됨.
- **IzzyOnDroid**: 버튼 이미지 `https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroidButtonGreyBorder_nofont.png` (회색 테두리판이 F-Droid·Play 배지 옆에 잘 어울린다고 안내). 링크는 `https://apt.izzysoft.de/packages/<패키지 이름>`. 버전 표시 shields.io 배지, 연간 다운로드 배지, **재현 빌드(RB) 상태** 배지도 제공. 별도 사용 규칙·라이선스 문구는 페이지에 없음.
- **Google Play** 배지는 구글 브랜드 가이드가 따로 있음 (일반 지식, 이번에 확인 안 함).
- 우리에게 적용하면: 배지 3개(IzzyOnDroid → F-Droid → Play)를 README 맨 위 한 줄에, **실제 등록이 끝난 것만**.

## 2. 번역

| 플랫폼 | 무료 조건 (이번 확인) | 우리에게 적용하면 |
|---|---|---|
| **Hosted Weblate** | "Libre" 플랜 무료. **공개 프로젝트, 자유 라이선스**만. 한도는 160k 플랜과 같다고 안내(16만 문자열). hosted.weblate.org/hosting/ 에서 신청. 데이터는 EU 보관. 신청 후 승인 대기가 있었다는 글 있음 | Apache-2.0 공개 저장소라 조건에 맞음. Catima·Breezy Weather·WiFiAnalyzer·Fossify가 씀 → F-Droid 앱 번역자들이 이미 익숙 |
| **Crowdin** (오픈소스 플랜) | 조건이 많음: OSI 라이선스, 소스 공개, **상업 제품 없음**, 본인이 운영, **개발 3개월 이상**, **활발한 기여자 커뮤니티**, 정기 릴리스, 번역을 Crowdin 공용 번역 메모리에 제공 | 1인 프로젝트 초기엔 "활발한 커뮤니티" 조건이 걸림. Aegis가 씀 |
| **Transifex** | 오픈소스 무료 플랜이 있었으나 조건이 바뀌어 왔음 (일반 지식, 이번에 확인 안 함) | Material Files가 씀. 새로 시작하는 프로젝트는 위 둘을 더 많이 씀 |

- **흐름** (Weblate 기준): 저장소의 `app/src/main/res/values/strings.xml`(한국어 원본)과 `values-en/` 을 컴포넌트 하나로, `fastlane/metadata/android/*` 를 **"App store metadata files"** 형식 컴포넌트 하나로 등록 → 번역자가 웹에서 번역 → Weblate가 저장소에 PR/커밋. fastlane 등록 예: 파일 마스크 `fastlane/metadata/android/*`, 기준 언어 `en-US`.
- 주의: 우리 원본 언어는 **한국어**(`values/`)라서, 번역자 대부분은 영어를 보고 번역함. 기준 언어를 영어로 할지 한국어로 할지는 등록 때 정해야 함 (Weblate는 한쪽을 "원본"으로 둠).
- **현황 배지**: Weblate 위젯 주소 `https://hosted.weblate.org/widget/<프로젝트>/<컴포넌트>/svg-badge.svg`, 배지는 번역자 안내("engage") 페이지로 링크. 프로젝트가 공개여야 보임.
- F-Droid 메타데이터 `Translation:` 칸에 번역 페이지 주소를 넣으면 F-Droid 앱 화면에 "번역하기" 링크가 뜸.
- 우리에게 적용하면: 첫 번역 언어가 생기기 전까지는 README에 "번역 도와주실 분은 이슈로" 한 줄이면 충분하다는 선택지도 있음.

## 3. 기여 안내·이슈

| 파일/기능 | 잘하는 예 | 우리에게 적용하면 |
|---|---|---|
| **CONTRIBUTING.md** | **Fossify**: "help wanted 라벨이 붙은 이슈가 먼저 있어야 PR 받음, 오타·번역은 예외", 작은 PR, 모든 테마·가장 큰 글꼴로 UI 확인, 빌드 설정·의존성 변경은 사전 승인, **AI 도움 받은 기여도 같은 기준으로 허용** | 1인 개발자가 리뷰 부담을 줄이는 좋은 틀. 우리 규칙 후보: "점수 가중치 변경은 이슈에서 먼저 논의", "새 권한·새 네트워크 요청은 사전 승인" |
| **이슈 양식** (GitHub Issue forms) | `.github/ISSUE_TEMPLATE/*.yml`. 필수 키 `name`, `description`, `body`. 입력 종류: `markdown`, `input`, `textarea`, `dropdown`, `checkboxes`, `upload` | 버그 양식에 **"앱 정보 → 문제 신고하기"로 복사한 진단 정보 붙여넣기** 칸, 기기·안드로이드 버전 드롭다운, "스캔 제한 대기 중이었나요?" 체크박스 |
| **기능 요청 양식** | (일반 지식) "어떤 상황에서 필요한가" 먼저 묻기 | ROADMAP의 "하지 않는 것"(서버, 계정 등) 링크를 양식 위에 두면 같은 요청 반복이 줄어듦 |
| **config.yml** | (일반 지식) 빈 이슈 막기, "질문은 Discussions로", "보안 문제는 비공개로" 링크 | 이슈 목록이 질문으로 차는 걸 막음 |
| **CODE_OF_CONDUCT.md** | **Contributor Covenant** 최신 3.0. 채택할 때 **신고 연락 방법**을 직접 채워야 함. Organic Maps는 CNCF 강령, Catima는 별도 파일 | 연락처는 이미 있는 문의 이메일을 쓰면 됨 |
| **SECURITY.md** | GitHub 설정 → Security policy에서 만들 수 있음. 내용: **지원하는 버전**, **취약점 신고 방법**. WiFiAnalyzer는 여기에 APK 서명 지문도 둠. GitHub "비공개 취약점 신고" 기능 (일반 지식) | "최신 버전만 지원 / 이메일 또는 비공개 신고로 / 서명 지문" 3가지면 충분 |
| **라벨** | `good first issue`를 붙이면 GitHub가 초보 기여자에게 노출해 줌. Fossify는 `help wanted`로 PR 받을 이슈를 표시 | 번역 오타, 문구 다듬기, 스크린샷 갱신처럼 작은 일에 `good first issue` |

## 4. 릴리스

| 항목 | 내용 | 우리에게 적용하면 |
|---|---|---|
| **시맨틱 버저닝** | MAJOR(호환 깨짐).MINOR(기능 추가).PATCH(버그 수정). **0.y.z는 "아직 초기, 언제든 바뀜"**, 1.0.0부터 공개 약속 | 지금 0.9.0 → 이름·디자인 확정 후 1.0.0이 자연스러운 흐름. 앱은 "API"가 없으니 "저장된 기록이 호환되지 않게 바뀌면 MAJOR"처럼 우리 기준을 한 줄 정하면 됨 |
| **Keep a Changelog** | 사람이 읽는 기록, 최신이 위, **날짜**, 종류별 묶기(Added, Changed, Deprecated, Removed, Fixed, Security), 맨 위 **Unreleased** 칸 | 우리 CHANGELOG는 날짜와 종류 구분이 없음. 날짜만 붙여도 효과 큼 |
| **fastlane changelogs** | `changelogs/<versionCode>.txt`, 이름은 versionCode와 **정확히 같게**(앞에 0 없음), **최대 500자**, en-US가 기본 대체 언어 | 이미 8·9·10.txt가 en-US·ko-KR 둘 다 있음. 릴리스마다 두 언어 모두 만드는 습관 유지 |
| **GitHub Releases + 서명 APK** | Aegis·Breezy Weather처럼 Releases에 서명된 APK + 인증서 지문 공개. Obtainium·IzzyOnDroid가 이 APK를 가져감 | IzzyOnDroid는 GitHub Releases의 APK를 받아 가므로 **Release에 APK 올리기 = IzzyOnDroid 업데이트** |
| **재현 가능한 빌드** | F-Droid `Binaries` + `AllowedAPKSigningKeys`: F-Droid가 직접 빌드한 결과가 개발자 APK와 **같을 때만** 개발자 서명판을 배포. 조건: 태그 커밋에서 깨끗하게 빌드, 시간·경로 안 넣기, JDK 버전 맞추기, `apksigner`는 build-tools 34가 안전 | 자세한 건 STORE_AND_LAUNCH.md 1-3. Catima·IzzyOnDroid가 RB 배지로 자랑함 |
| **자동화 (GitHub Actions)** | (일반 지식) 태그를 올리면 테스트 → 빌드 → 서명 → Release 생성. 서명 키는 저장소 Secrets에 base64로 | 지금은 서명 키가 `~/farerworks-signing/`에만 있음. 키를 CI에 올릴지 말지는 보안 판단이 필요(로컬 서명 + 수동 업로드도 흔함) |
| **릴리스 알리기** | (일반 지식) GitHub Release 노트, Discussions "Announcements", Mastodon, Matrix 방. Organic Maps는 Telegram 채널 | 1인이라면 "GitHub Release 노트 = fastlane changelog 내용"으로 한 번 쓰고 재사용 |

## 5. 후원·지속 가능성

| 방법 | 한국에서 받을 수 있나 (이번 확인) | 수수료·특징 | 우리에게 적용하면 |
|---|---|---|---|
| **GitHub Sponsors** | **가능.** 한국은 지원 지역 목록에 있음(2022년 추가). 한국 은행 계좌 필요 | 개인 계정 후원은 **수수료 없음**(조직 계정은 최대 6%) | `.github/FUNDING.yml` 한 줄로 저장소에 "Sponsor" 버튼. F-Droid도 FUNDING.yml을 후원 링크 근거로 인정 |
| **Liberapay** | **PayPal로만 가능.** 한국은 "Stripe 미지원, PayPal만" 지역 | 비영리, 정기 후원 중심 | F-Droid 메타데이터에 전용 `Liberapay:` 칸이 있음 |
| **Open Collective** | (Open Source Collective 기준) 신청 → 승인 | Open Source Collective 수수료 **10%**. 돈 쓰임이 공개됨 | 1인 앱에는 무거울 수 있음. F-Droid 전용 `OpenCollective:` 칸 있음 |
| **Ko-fi** | 확인 못 함. PayPal 또는 Stripe 계정 필요(둘 뿐) | — | 한국 PayPal 계정으로 될 가능성은 있으나 미확인 |
| **Buy Me a Coffee** | 확인 못 함. Stripe 미지원 국가는 Payoneer "Standard Payout" | 수수료 5% | 2024년 일부 국가 지원을 조용히 끊었다는 글이 있음 |
| **토스 송금 링크** | 국내용. `toss.me/아이디` 형태 (블로그 설명 기준, 공식 안내는 못 찾음) | 수수료 없음(일반 지식) | 한국 사용자에겐 가장 쉬움. 단 **실명·계좌 노출 범위**를 직접 확인해야 함 |
| **카카오페이 송금 QR** | 국내용. 카카오페이 가입 시 개인 QR 자동 생성, 카카오톡 → 카카오페이 메뉴에서 확인 | `qr.kakaopay.com/...` 주소를 직접 만드는 건 **비공식** 방법 | 공식 QR 이미지 사용이 안전 |

### 5-1. F-Droid와 후원

- 메타데이터 칸: `Donate:`(https 주소 목록), `Liberapay:`, `OpenCollective:`, `Bitcoin:`, `Litecoin:`. **후원 링크는 개발자가 직접 확인**해야 하며 FUNDING.yml, funding.json, README가 근거로 인정됨.
- **안티피처에 "후원 요청"은 없음.** 목록은 Ads, Tracking, NonFreeNet, NonFreeDep, NonFreeAdd, NonFreeAssets, TetheredNet, KnownVuln, DisabledAlgorithm, NoSourceSince. "귀찮게 조르기(nag)"도 정책에 언급 없음. 다만 **광고(Ads)** 로 보일 정도면 문제가 될 수 있음 (해석, 확인 안 됨).
- F-Droid 자체 후원금은 F-Droid 운영에 쓰이고 개별 앱에 나눠 주지 않음 → 앱 후원은 각자 링크로.

### 5-2. Google Play와 후원 (주의)

- Play 결제 정책: **세금 공제되는 기부(tax exempt donations)** 만 Play 결제 예외. 그 밖의 결제·외부 결제 유도 링크는 일반 규칙 적용. 개인 개발자 후원은 "세금 공제 기부"가 아님.
- 실제로 자유 소프트웨어 게임 Pixel Wheels가 2021년 Play에서 후원 배너 때문에 경고를 받은 사례가 있음.
- 그래서 많은 FOSS 앱이 **Play판에서는 후원 버튼을 숨기고** F-Droid/GitHub판에만 둠 (일반 지식, 빌드 flavor로 나눔).
- 우리에게 적용하면: 앱 안 후원 버튼을 넣는다면 Play판 처리 방법을 먼저 정해야 함. 앱 밖(README, F-Droid 메타데이터, GitHub Sponsor 버튼)은 이 문제가 없음.

### 5-3. 점잖은 앱 안 후원 버튼 예

- **Organic Maps**: README에 "기부로 운영된다"는 설명 + 여러 방법. (앱 안 메뉴에도 후원 항목이 있음 — 일반 지식)
- **Catima**: README에는 후원 섹션 없이 저장소 Sponsor 버튼(FUNDING.yml)만.
- **Breezy Weather**: 자기 후원 대신 데이터 제공처(Open-Meteo) 후원을 권함.
- **Aegis**: README 맨 위 후원 배지 하나.
- 공통점: **팝업·반복 알림 없음**, "앱 정보" 화면이나 README에 조용히. 우리 FEATURES.md의 "리뷰 요청 팝업 넣지 않기" 원칙과 같은 방향.

## 6. 커뮤니티

| 채널 | 장점 | 단점 | 누가 씀 |
|---|---|---|---|
| **GitHub Discussions** | 저장소 설정에서 켜기만 하면 됨. 이슈와 분리된 질문·아이디어·투표. 검색에 잘 잡힘, 계정 하나로 끝 | GitHub 계정이 없는 일반 사용자에겐 문턱 | WiFiAnalyzer, Breezy Weather, Fossify(공통 저장소 General-Discussion) |
| **Matrix** | 자유·분산 채팅, FOSS 문화에 맞음. 배지로 README에 표시 | 한국 사용자에게 낯섦, 방 관리 필요 | Aegis, Catima, Breezy Weather(언어별 방까지) |
| **Telegram** | 공지 채널 + 대화 그룹, 언어별 그룹 | 독점 서비스 | Organic Maps |
| **Discord** | 게임·개발자층에 익숙 | 독점, 검색 안 됨. FOSS 사용자 일부가 싫어함 (일반 지식). F-Droid 정책엔 언급 없음 | — |
| **카카오톡 오픈채팅** | 한국 사용자에게 가장 쉬움, 익명 닉네임 | 기록이 검색되지 않고 흩어짐, 외국 사용자 못 씀, 1인 운영 시 알림 부담 (일반 지식) | 국내 앱·커뮤니티 |
| **이메일** | 이미 있음(앱 정보 → 문의, 문제 신고) | 공개 기록이 안 남음 | 거의 모든 앱 |

- 작은 FOSS 앱의 흔한 모양 (일반 지식): **버그는 Issues, 질문·아이디어는 Discussions, 실시간 채팅은 선택**. 채널이 많을수록 1인 개발자는 답장 부담이 커짐.
- 우리에게 적용하면: 이미 있는 "문제 신고하기"(이메일) + GitHub Issues/Discussions로 시작하고, 사용자가 늘면 한국어 채널(오픈채팅)을 더하는 순서가 가능.

## 7. 라이선스 정리

| 항목 | 내용 | 우리에게 적용하면 |
|---|---|---|
| **Apache-2.0 NOTICE** | 4(d)조: 작품에 NOTICE 파일이 **있으면** 2차 저작물 배포자가 그 안의 저작자 표시를 함께 실어야 함. 부록: LICENSE를 넣고 **NOTICE 파일은 "고려"** (필수 아님) | NOTICE를 만들면 포크하는 사람도 "Farerworks Studio" 표시를 유지해야 함. 넣는다면 짧게: 앱 이름, 저작권 줄, Pretendard 사용 표시 |
| **앱 안 오픈소스 라이선스 화면** | **AboutLibraries**(Apache-2.0): 빌드할 때 Gradle 의존성의 라이선스를 모아 Compose(Material 3) 목록으로 보여줌. pom에 라이선스가 없으면 빠질 수 있음, 수동 JSON으로 보충 가능. **Google oss-licenses 플러그인은 Play 서비스 라이브러리라 F-Droid에 맞지 않음** (일반 지식) | 지금은 Apache와 Pretendard 두 개만 직접 보여줌(`res/raw/`). 우리 의존성은 AndroidX·Kotlin·Room·코루틴으로 모두 Apache-2.0이라, 직접 목록으로도 충분할 수 있음. 라이브러리가 늘면 AboutLibraries 고려 |
| **Pretendard (OFL-1.1)** | 최소한 **저작권 문구 + 라이선스 고지 + 라이선스 전문**을 함께 배포. 앱 자체는 다른 라이선스여도 됨(글꼴 부분만 OFL). Pretendard는 **"Reserved Font Name Pretendard"** → 글꼴을 **수정(형식 변환·잘라내기 포함)** 하면 "Pretendard" 이름을 쓸 수 없음. 그대로 넣는 건 문제없음. 앱 정보 화면에 표시 + 출처 링크는 "좋은 습관" | 이미 `third_party/pretendard/LICENSE.txt`와 앱 안 `license_pretendard.txt`가 있어 요건 충족으로 보임. **나중에 용량 줄이려고 서브셋(글자 잘라내기)을 하면** 이름 문제를 다시 확인해야 함 |
| **REUSE 명세 (3.3)** | 모든 파일에 라이선스 정보: `LICENSES/<SPDX ID>.txt` 폴더, 파일 머리에 `SPDX-FileCopyrightText`·`SPDX-License-Identifier`, 머리를 못 다는 파일(그림 등)은 `.license` 파일 또는 `REUSE.toml`로 일괄 지정. 검사 도구 REUSE Tool(codeberg.org/fsfe/reuse-tool) | 필수 아님. 한다면 `REUSE.toml` 하나로 "전체 Apache-2.0, `app/src/main/res/font/`는 OFL-1.1"처럼 지정하는 게 가장 적은 작업 |
| **스크린샷·아이콘** | F-Droid NonFreeAssets 안티피처: 제한적 라이선스의 그림·소리 | 우리 아이콘·스크린샷은 직접 만든 것이라 같은 Apache-2.0으로 두면 깔끔. 예시 데이터가 가상의 카페인 점도 좋음 |

## 8. 가져올 것 5가지

1. **SECURITY.md + README "서명 지문" 줄** — APK 서명 인증서 SHA-256을 공개(Aegis·Breezy·WiFiAnalyzer 방식). 가짜 복제 앱 대비, IzzyOnDroid·F-Droid 재현 빌드와도 연결.
2. **GitHub 이슈 양식(버그·기능) + config.yml** — 버그 양식에 "문제 신고하기" 진단 정보 칸, 기능 양식에 ROADMAP "하지 않는 것" 링크.
3. **CONTRIBUTING.md (Fossify식 짧은 규칙) + Contributor Covenant 3.0** — "큰 변경은 이슈 먼저, 번역·오타는 바로 PR", 연락처는 기존 문의 이메일.
4. **CHANGELOG에 날짜·종류 추가 + GitHub Releases에 서명 APK** — Keep a Changelog 형식, Release 노트는 fastlane changelog 재사용. IzzyOnDroid 업데이트 경로가 됨.
5. **FUNDING.yml (GitHub Sponsors, 한국 지원·개인 수수료 0) + F-Droid `Donate`/`Liberapay` 칸** — 앱 밖에서 조용히. 앱 안 버튼은 Play 정책 정리 후.

## 출처

이번에 실제로 열어 본 곳입니다.

- F-Droid 배지: https://f-droid.org/en/docs/Badges/
- IzzyOnDroid 배지: https://izzyondroid.org/about/resources/badges/
- F-Droid 안티피처: https://f-droid.org/en/docs/Anti-Features/
- F-Droid 빌드 메타데이터(Donate, Liberapay, Translation 칸): https://f-droid.org/en/docs/Build_Metadata_Reference/
- F-Droid 포함 정책(후원 링크 확인 규칙): https://f-droid.org/en/docs/Inclusion_Policy/
- F-Droid fastlane changelogs: https://f-droid.org/en/docs/All_About_Descriptions_Graphics_and_Screenshots/
- F-Droid 재현 가능한 빌드: https://f-droid.org/en/docs/Reproducible_Builds/
- Aegis: https://github.com/beemdevelopment/Aegis
- Catima: https://github.com/CatimaLoyalty/Android
- Breezy Weather: https://github.com/breezy-weather/breezy-weather
- Organic Maps: https://github.com/organicmaps/organicmaps
- WiFiAnalyzer: https://github.com/VREMSoftwareDevelopment/WiFiAnalyzer
- Material Files: https://github.com/zhanghai/MaterialFiles
- Tusky: https://github.com/tuskyapp/Tusky
- Fossify 공통 저장소: https://github.com/FossifyOrg/General-Discussion
- Weblate 호스팅(Libre 플랜): https://weblate.org/en/hosting/
- Weblate 앱 스토어 메타데이터 형식: https://docs.weblate.org/en/latest/formats/appstore.html
- Weblate 위젯 주소(검색 결과로 확인): https://docs.weblate.org/en/latest/devel/share.html
- Crowdin 오픈소스 신청 조건: https://crowdin.com/page/open-source-project-setup-request
- GitHub 이슈 양식 문법: https://docs.github.com/en/communities/using-templates-to-encourage-useful-issues-and-pull-requests/syntax-for-issue-forms
- GitHub 라벨(good first issue): https://docs.github.com/en/communities/setting-up-your-project-for-healthy-contributions/encouraging-helpful-contributions-to-your-project-with-labels
- GitHub 보안 정책: https://docs.github.com/en/code-security/getting-started/adding-a-security-policy-to-your-repository
- GitHub Discussions: https://docs.github.com/en/discussions/quickstart
- GitHub Sponsors 지원 지역·수수료: https://docs.github.com/en/sponsors/getting-started-with-github-sponsors/about-github-sponsors
- Contributor Covenant: https://www.contributor-covenant.org/
- Keep a Changelog 1.1.0: https://keepachangelog.com/en/1.1.0/
- Semantic Versioning: https://semver.org/
- Liberapay 국가별 지원: https://liberapay.com/about/global
- Open Source Collective 수수료(검색 결과로 확인): https://opencollective.com/opensource/updates/fees-arent-changing-but-how-we-show-them-is
- Ko-fi 결제 방법(검색 결과로 확인): https://help.ko-fi.com/hc/en-us/articles/24482435253661-What-payment-methods-are-available-on-Ko-fi
- Buy Me a Coffee(검색 결과로 확인): https://buymeacoffee.com/faq , https://zverok.space/blog/2024-08-08-bmac-snafu.html
- 토스 아이디 송금(블로그, 검색 결과로 확인): https://extrememanual.net/44450
- 카카오페이 QR 송금 공지(검색 결과로 확인): https://www.kakaocorp.com/page/detail/8393
- Google Play 결제 정책: https://support.google.com/googleplay/android-developer/answer/9858738
- Pixel Wheels 후원 경고 사례(검색 결과로 확인): https://linuxreviews.org/Free_Software_Projects_Are_Not_Allowed_To_Ask_For_Donations_On_The_Google_Play_App_Store
- Apache License 2.0: https://www.apache.org/licenses/LICENSE-2.0
- OFL FAQ: https://openfontlicense.org/ofl-faq/
- REUSE 명세 3.3: https://reuse.software/spec-3.3/
- AboutLibraries: https://github.com/mikepenz/AboutLibraries

`(일반 지식)`으로 쓴 것: Google Play 배지 가이드, Transifex 현재 조건, 기능 요청 양식·config.yml 관례, GitHub 비공개 취약점 신고, GitHub Actions 서명 자동화, 릴리스 알리기 관례, 토스 송금 수수료, Play판 후원 버튼 숨기기 관례, Organic Maps 앱 안 후원 메뉴, Discord·오픈채팅 장단점, Google oss-licenses가 F-Droid에 맞지 않는 점.
Hosted Weblate의 hosted.weblate.org/hosting/ 페이지와 Ko-fi 국가 페이지는 열기가 거부되어(403) weblate.org 안내와 검색 결과로 대신 확인했습니다.
