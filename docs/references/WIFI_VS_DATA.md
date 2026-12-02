# 와이파이 vs 모바일 데이터 비교: 레퍼런스 모음

> 2026-12-02 조사. 참고 자료만 담았고, 결정은 적지 않았어요. 결정은 본부의 DECISIONS.md에만 적어요.
> 조사한 기능: 연결을 바꾸지 않고, 그 자리에서 와이파이와 모바일 데이터 속도를 한눈에 비교하는 기능이에요.
> 출처 번호는 장마다 따로 매겼어요. 1장은 [A], 2장은 [B], 3장은 [C]예요. 모든 숫자는 2026-12-02에 확인했고, 모르는 것은 "모름"으로 적었어요.

## 한눈에 보기
1. **정말 드문 기능인가요?** 같은 조건에서 두 연결을 나란히 재는 안드로이드 앱은 **찾지 못했어요.** 확인된 직접 경쟁 앱은 0개예요.
   - 큰 속도 앱들(Ookla 100M+, nPerf, Opensignal, FAST 등)은 모두 **지금 연결된 쪽만** 재요. 다른 쪽을 재려면 사용자가 와이파이를 직접 꺼야 해요.
   - 가장 가까운 사례는 세 가지예요.
     - Speedify: 유료 연결 묶음 앱인데, 연결 하나씩 따로 잴 수 있어요.
     - MIT 연구용 앱(2013): 와이파이를 끈 뒤 데이터로 다시 쟀고, 지금은 내려갔어요.
     - PINGY: 같은 아이디어가 2026-10에 기능 제안으로만 올라와 있어요.
   - 삼성, 픽셀, 아이폰은 자동으로 전환만 해 주고, 비교 숫자는 보여 주지 않아요.
   - 다만 앱을 직접 설치해서 확인하지는 않았어요. 그래서 "없다"가 아니라 "찾지 못했다"예요.
2. **사람들이 원하나요?** "와이파이가 느린데 데이터로 바꿔야 하나" 같은 글이 2013~2024년 동안 영어권과 한국에서 꾸준히 나와요.
   - 글 하나하나의 반응은 작은 편이에요. 가장 큰 글이 레딧 점수 274, 삼성 멤버스 조회 2,837이에요.
   - Opensignal 조사에서 모바일이 와이파이보다 빠른 나라는 2018년에 33개국이었어요. 2020년에는 5G 주요 8개국 중 7개국에서 5G가 더 빨랐어요.
   - 한국에서는 티켓팅이나 수강신청처럼 "지금 당장 어느 쪽이 빠른지"를 묻는 글이 눈에 띄어요.
   - 검색량과 최신(2021년 이후) 나라별 비교는 모름이에요.
3. **광고 없이 번 사례가 있나요?** 있어요.
   - 한 번 구매: $3.99 프로판이 있어요. 다만 광고 붙은 무료판보다 다운로드가 약 50배 적어요.
   - 구독: Fing 연 $79.99, Speedify 연 $89.99예요.
   - 업무용 현장 조사·보고서: NetSpot PRO $289, Ekahau 약 $7,990로 가장 비싸요.
   - 오픈소스: NetGuard와 PCAPdroid는 플레이 인앱 결제로 벌어요. 기부만으로 버는 금액은 매우 작거나 공개되지 않았어요.

---

## 1. 비슷한 기능을 가진 앱이 있을까

확인일: 2026-12-02 (모든 수치 동일). Google Play 수치는 미국 스토어(hl=en_US, gl=US) 페이지 HTML에서 직접 추출.
"광고/IAP"는 Play 페이지의 "Contains ads" / "In-app purchases" 표시 기준. 표시가 없으면 "표시 없음".

### 방법 분류
- **A. 자동 제자리 비교**: 연결을 바꾸지 않고 앱이 Wi-Fi와 셀룰러를 각각 측정해 나란히 보여줌 (BestiFi 방식)
- **A'. 자동 순차(연결 끊기)**: 앱이 Wi-Fi를 직접 끄고 셀룰러로 재측정
- **B. 수동 전환**: 현재 기본 네트워크만 측정. 다른 쪽을 재려면 사용자가 Wi-Fi를 끄거나 켜야 함 (기록에 연결 종류만 표시)
- **C. 본딩/VPN**: 두 연결을 동시에 사용. 연결별 속도 표시가 있을 수 있으나 "어느 쪽이 빠른지 비교 테스트"가 주목적은 아님
- **D. OS 자동 전환**: 숫자 없이 OS가 알아서 셀룰러로 넘어감

### 앱 표

| 앱 | 링크 | 설치 수 | 평점 (리뷰 수) | 방법 | 수익모델 | 출처 |
|---|---|---|---|---|---|---|
| Speedtest by Ookla | play: org.zwanoo.android.speedtest | 100M+ | 4.6 (1.49M) | B. 설명: "cellular/mobile or wifi speed tests". Wi-Fi/셀룰러 선택 옵션은 확인 못 함 | 광고 + IAP | [A1][A20] |
| nPerf (Speed test 4G 5G WiFi & maps) | play: com.nperf.tester | 10M+ | 4.7 (532K) | B. "Comparison"은 다른 사용자/통신사와 비교 | 광고 + IAP | [A2] |
| Opensignal - 5G, 4G Speed Test | play: com.staircase3.opensignal | 10M+ | 4.2 (438K) | B. "compare your network to other providers" (통신사 비교) | 표시 없음 | [A3] |
| Meteor Speed Test - Ad Free (Opensignal 계열) | play: meteor.test.and.grade.internet.connection.speed | 5M+ | 4.8 (135K) | B. Wi-Fi/모바일 모두 측정, 동시·자동 비교 언급 없음 | 표시 없음 (제목 "Ad Free") | [A4][A21] |
| FAST Speed Test (Netflix) | play: com.netflix.Speedtest | 10M+ | 4.2 (50.1K) | B (현재 연결만 측정, 설명에 비교 기능 없음) | 표시 없음 | [A5] |
| Internet Speed Test SPEEDCHECK | play: org.speedspot.speedanalytics | 10M+ | 4.4 (545K) | B | 광고 + IAP | [A6] |
| Speedcheck | play: org.speedspot.speedspot | 1M+ | 4.6 (65.2K) | B. "test ... on both Wi-Fi and cellular networks", "Compare your different 3g, 4g, LTE cell speed tests" = 기록 비교 | 광고 + IAP | [A7] |
| Speed Test Internet SpeedSmart | play: com.veeapps.simplespeed | 500K+ | 4.7 (5.39K) | B. "Compare internet service providers" | 광고 | [A8] |
| Speed Test SpeedSmart Mini | play: com.speedsmart.speedsmartmini | 10K+ | 4.1 (모름) | B. "Test your Wi-Fi and cellular ... speeds" | 광고 | [A9] |
| SpeedChecker Speed Test | play: uk.co.broadbandspeedchecker | 5M+ | 4.5 (138K) | B. "results history shows Wi-Fi and mobile/LTE results" | 광고 | [A10] |
| Network Cell Info Lite & Wifi | play: com.wilysis.cellinfolite | 10M+ | 4.0 (87.3K) | B. 신호 게이지(Wi-Fi·셀룰러 동시 표시) + 원탭 속도 테스트. 동시 속도 비교 언급 없음 | 광고 + IAP | [A11] |
| NetMonster | play: cz.mroczis.netmonster | 5M+ | 3.8 (11.5K) | 해당 없음 (셀 정보 모니터, 속도 비교 기능 언급 없음) | 광고 + IAP | [A12] |
| analiti - Speed & WiFi | play: com.analiti.fastest.android | 1M+ | 4.3 (10.1K) | 모름 (인터페이스 선택 기능 문서 못 찾음) | IAP | [A13] |
| Speedify: Bond Satellite + 5G | play: com.speedify.speedifyandroid | 10M+ | 3.6 (50.3K) | C. 본딩 VPN. 지원 문서: "Start Single Speed Test – tests one individual connection through Speedify" → 연결별 개별 측정 가능(서버 경유). Wi-Fi vs 셀룰러 나란히 비교 화면은 문서에 없음 | IAP (무료 플랜 있음) | [A14][A15] |
| Cell vs WiFi (MIT 연구용) | play: edu.mit.cell_vs_wifi (현재 404) | 모름 (논문: 750+ 다운로드) | 모름 | A'. Wi-Fi 측정 후 앱이 Wi-Fi를 끄고 셀룰러로 재측정 (2013 공개, 연구용) | 무료(연구) | [A16][A17][A18] |
| net-merge (GitHub, 오픈소스) | github.com/net-merge/android | 모름 (APK 직배포, 별 33) | 해당 없음 | C. requestNetwork로 Wi-Fi·셀룰러 동시 유지, 네트워크별 실시간 속도 카드. 속도 "테스트/비교" 기능은 아님 | 무료 | [A19] |
| PINGY (GitHub) | github.com/yuroyami/PINGY | 모름 | 해당 없음 | 지연(핑) 도구. Wi-Fi 연결 중 셀룰러 측정은 **미구현**, 2026-10-21 기능 제안 이슈(#43, Open) | 모름 | [A22] |
| LibreSpeed (F-Droid) | f-droid: com.dosse.speedtest | 모름 (F-Droid 설치 수 비공개) | 해당 없음 | B. 마지막 버전 2021-04-16 | 무료/오픈소스 | [A23] |
| FairSpeed (IzzyOnDroid) | org.fairspeed.test | 모름 | 해당 없음 | 모름 (Wi-Fi/모바일 분리·동시 언급 없음). v1.1.0, 2026-11-01 | 무료/AGPL | [A24] |
| My Speed Check (iOS 전용) | apps.apple.com id1670826828 | 모름 | 4.9 (7) | 모름. "test both WiFi and mobile data", 두 결과 나란히 비교 도구 있으나 같은 시점 자동 측정인지 불명 | 무료 + IAP($3.99/월 등) | [A25] |

기타 Play 검색("wifi vs mobile data speed", "compare wifi and mobile data", "dual speed test wifi cellular" 등)으로 나온 약 25개 속도 앱의 설명을 키워드(compare/versus/simultaneous/side by side/without switching)로 확인. 제자리 자동 비교를 설명하는 앱은 찾지 못함. "compare"는 대부분 기록 비교, 통신사 비교, 주변 Wi-Fi 비교 의미였음. [A26]

### OS 기능 (숫자 없이 자동 전환, 분류 D)

| 기능 | 내용 | 속도 수치 표시 | 출처 |
|---|---|---|---|
| Samsung "Switch to mobile data" (Intelligent Wi-Fi) | "switch to mobile data whenever the Wi-Fi connection is unstable", 강해지면 Wi-Fi로 복귀. 별도로 "Show network quality info" 옵션은 Wi-Fi 목록에 속도·안정성 정보 표시 (Wi-Fi끼리만, 기종·통신사에 따라 없음) | 전환 기능 자체는 없음 | [A27] |
| Google Pixel "Adaptive connectivity" | "optimizes Wi-Fi and mobile data switching"(AT&T). 언론 보도로는 Android 16 QPR3 베타에 "Auto-switch to mobile network" 토글 추가 (2차 출처, 직접 확인 못 함) | 없음 | [A28][A29] |
| iOS Wi-Fi Assist → Connectivity Assist | "uses cellular data to improve your connection when Wi-Fi is slow or unusable", Wi-Fi Assist를 대체 | 문서에 언급 없음 | [A30][A31] |

### 확인된 사실 vs 추론
- **사실**: 위 대형 앱(Ookla, nPerf, Opensignal, Meteor, FAST, Speedcheck, SpeedSmart, SpeedChecker, Network Cell Info)의 Play 설명에는 Wi-Fi 연결 중 셀룰러를 따로 재서 나란히 비교한다는 문구가 없음. 서드파티 가이드와 FCC 앱 안내는 모바일 측정 시 "Wi-Fi를 끄라"고 함 [A20][A32].
- **사실**: Speedify는 연결별 개별 테스트("Single Speed Test")를 지원함. 단 유료 위주의 본딩 VPN이고, 비교 화면은 문서에서 확인 못 함 [A15].
- **사실**: MIT Cell vs WiFi는 자동 순차 측정이었지만 Wi-Fi를 끄는 방식이었고, Play 페이지는 현재 404 [A16][A18].
- **추론**: 앱 설명에 없다고 기능이 없다고 단정할 수는 없음. 앱을 직접 설치해 검증하지는 않음.
- **추론**: GitHub에서 requestNetwork(TRANSPORT_CELLULAR)로 두 네트워크를 동시에 잡는 코드는 본딩/다운로드 가속 용도로 존재함(net-merge 등). 이를 "속도 비교 테스트"로 내놓은 공개 앱은 찾지 못함.

### 정리
조사 범위(Play 상위 속도 앱 약 30개, F-Droid/IzzyOnDroid, GitHub, 웹 검색)에서 "연결을 바꾸지 않고 Wi-Fi와 모바일 데이터 속도를 같은 조건에서 나란히 측정"을 내세운 Android 소비자 앱은 **찾지 못함**. 가장 가까운 사례는 세 가지임. Speedify는 본딩 VPN의 부가 기능으로 연결별 개별 테스트를 지원함. MIT Cell vs WiFi는 2013년 연구용 앱으로, Wi-Fi를 끄고 순차 측정했으며 현재 내려감. PINGY는 같은 아이디어를 2026-10 이슈로만 제안한 상태. OS 기능(Samsung, Pixel, iOS)은 자동 전환만 하고 사용자에게 비교 수치는 보여주지 않음. 결론적으로 이 기능은 **드묾(확인된 직접 경쟁 앱 0개)**. 다만 앱을 실제 설치해 확인하지는 않았으므로 "없음"이 아니라 "찾지 못함" 수준의 결론임.

### 출처 (모두 2026-12-02 확인)
- [A1] https://play.google.com/store/apps/details?id=org.zwanoo.android.speedtest&hl=en_US&gl=US
- [A2] https://play.google.com/store/apps/details?id=com.nperf.tester&hl=en_US&gl=US
- [A3] https://play.google.com/store/apps/details?id=com.staircase3.opensignal&hl=en_US&gl=US
- [A4] https://play.google.com/store/apps/details?id=meteor.test.and.grade.internet.connection.speed&hl=en_US&gl=US
- [A5] https://play.google.com/store/apps/details?id=com.netflix.Speedtest&hl=en_US&gl=US
- [A6] https://play.google.com/store/apps/details?id=org.speedspot.speedanalytics&hl=en_US&gl=US
- [A7] https://play.google.com/store/apps/details?id=org.speedspot.speedspot&hl=en_US&gl=US
- [A8] https://play.google.com/store/apps/details?id=com.veeapps.simplespeed&hl=en_US&gl=US
- [A9] https://play.google.com/store/apps/details?id=com.speedsmart.speedsmartmini&hl=en_US&gl=US
- [A10] https://play.google.com/store/apps/details?id=uk.co.broadbandspeedchecker&hl=en_US&gl=US
- [A11] https://play.google.com/store/apps/details?id=com.wilysis.cellinfolite&hl=en_US&gl=US
- [A12] https://play.google.com/store/apps/details?id=cz.mroczis.netmonster&hl=en_US&gl=US
- [A13] https://play.google.com/store/apps/details?id=com.analiti.fastest.android&hl=en_US&gl=US
- [A14] https://play.google.com/store/apps/details?id=com.speedify.speedifyandroid&hl=en_US&gl=US
- [A15] https://support.speedify.com/article/469-test-speed (페이지 표기 "Last updated on October 15, 2026")
- [A16] https://web.mit.edu/cell-vs-wifi/index.html
- [A17] https://dspace.mit.edu/handle/1721.1/99718 (Deng 외, "WiFi, LTE, or Both?", IMC '14, 750명/180일/16개국)
- [A18] https://play.google.com/store/apps/details?id=edu.mit.cell_vs_wifi (404) / 방법(Wi-Fi 끄고 셀룰러 측정)은 웹 검색 요약으로 확인한 논문 서술. 원문 PDF https://www.cs.princeton.edu/~ravian/publications/imc_submission.pdf 은 텍스트 추출 실패로 직접 인용 못 함
- [A19] https://github.com/net-merge/android
- [A20] https://www.androidauthority.com/best-speed-test-apps-android-1212768/ (Ookla 기록에 Wi-Fi/모바일 표시), 웹 검색 결과 요약
- [A21] https://apps.apple.com/us/app/-/id1292709222
- [A22] https://github.com/yuroyami/PINGY/issues/43
- [A23] https://f-droid.org/en/packages/com.dosse.speedtest/
- [A24] https://apt.izzysoft.de/ftp/repo/fdroid/index/apk/org.fairspeed.test?repo=main
- [A25] https://apps.apple.com/us/app/id1670826828
- [A26] https://play.google.com/store/search?q=wifi+vs+mobile+data+speed&c=apps (외 검색어 6개, 결과 페이지 HTML에서 앱 ID 추출)
- [A27] https://www.samsung.com/us/support/answer/ANS10002546/
- [A28] https://www.att.com/device-support/article/140307/google/pixel-9-pro/
- [A29] https://www.phonearena.com/news/pixel-connectivity-feature-can-improve-battery-life_id177893 (403, 검색 요약으로만 확인)
- [A30] https://support.apple.com/en-us/HT205296
- [A31] https://support.apple.com/en-au/127686
- [A32] https://www.fcc.gov/sites/default/files/fcc_speed_test_app_tip_sheet.pdf (검색 요약: "WiFi is turned off" 확인 요구. 원문 직접 열람 못 함)

---

## 2. 사람들이 원할까

확인일: 2026-12-02 (모든 링크·숫자 이 날짜에 확인)

조사 방법과 한계 (먼저 읽기):
- Reddit은 이 환경에서 직접 열 수 없었음(접속 차단). 스레드 제목·링크는 DuckDuckGo 검색 결과에서, 날짜·점수·댓글 수는 Reddit 아카이브 API(pullpush.io)에서 가져옴 [B1]. 아카이브 점수는 "수집 당시 값"이라 지금 Reddit에 보이는 값과 다를 수 있음(보통 더 낮게 찍힘). 현재 실제 업보트는 모름.
- 네이버(지식iN, 검색)는 이 환경에서 열 수 없었음. 지식iN 글은 DuckDuckGo 검색 결과의 제목·링크·요약만 확인. 작성일·답변 수는 모름.
- Apple 커뮤니티 스레드는 열면 support.apple.com 첫 화면으로 넘어가서 날짜·답글 수 확인 못 함(모름).
- 검색량(구글 트렌드, 네이버 데이터랩) 자료는 이번에 확보 못 함 → 모름.

---

### 2-1. 영어권 예시

| # | 제목 | 곳 | 날짜 | 반응 | 출처 |
|---|---|---|---|---|---|
| 1 | Where is "Switch to mobile data when WIFI is weak setting" | r/GooglePixel | 2021-01-24 | 점수 274, 댓글 73 (아카이브 값) | [B2] |
| 2 | Why do all of my phones hang onto terrible Wi-Fi signals rather than switching to a nearer, stronger connection, or using data entirely? | r/AndroidQuestions | 2022-03-03 | 점수 7, 댓글 11 (아카이브 값) | [B3] |
| 3 | My phone has started auto-switching to mobile data even when I'm connected to Wi-Fi | r/AndroidQuestions | 2023-05-15 | 점수 14, 댓글 8 (아카이브 값) | [B4] |
| 4 | Pixel 7a Wi-Fi and mobile data switching | r/GooglePixel | 2023-07-10 | 점수 8, 댓글 13~14 (아카이브 값) | [B5] |
| 5 | Mobile data faster than wifi but youtube videos don't load. | r/techsupport | 2022-03-04 | 점수 1, 댓글 모름 | [B6] |
| 6 | Is it me or does wifi assist suck / Wifi Assist is honestly a gimmick… | r/iphone | 2015-09-22 / 2016-11-02 | 점수 12·댓글 12 / 점수 16·댓글 8 (아카이브 값) | [B7] |
| 7 | Staying at Hotels, how? Wi-Fi is awful in most of them. | r/digitalnomad | 2023-06-15 | 점수 19, 댓글 40 (아카이브 값) | [B8] |
| 8 | LTE faster than Wi-Fi? | MacRumors 포럼 | 2013-06-16 | 게시물 25개(1페이지) | [B9] |
| 9 | Phone apps run very slow on Wi-Fi. Run very fast when Wi-Fi is switched off. | Sky 커뮤니티(영국 통신사) | 2024-04-24 | 게시물 6개 | [B10] |
| 10 | Stop weak wifi revert to mobile data | Android Central 포럼 | 2019-06-25 | 답글 2개 | [B11] |
| 11 | iPhone won't let go of WiFi fast enough / WiFi stays on beyond range of router and won't revert to Cellular | Apple 커뮤니티 | 모름 | 모름 | [B12] |

내용 요약(의역):
- #1: 픽셀에서 "와이파이 약하면 데이터로 전환" 설정이 어디 있냐는 질문. 이 목록에서 반응이 가장 큼.
- #2, #10, #11: "폰이 나쁜 와이파이를 붙잡고 안 놓는다"는 불만. 걷거나 운전하며 집을 벗어날 때 끊김이 생긴다는 내용.
- #3, #4: 반대 방향 불만. 자동 전환 기능이 멀쩡한 와이파이에서도 데이터로 바꿔버린다는 것.
- #5, #8, #9: "속도 재보니 데이터가 와이파이보다 빠르다 / 와이파이 끄니 빨라졌다"는 직접 사례. #8 글쓴이는 와이파이를 아예 끄고 LTE만 쓰는 게 낫냐고 물음.
- #6: 아이폰 Wi-Fi Assist(자동 전환 기능)가 기대만큼 안 된다는 불만.
- #7: 디지털노마드 — 호텔 와이파이가 나빠서 어떻게 일하냐는 질문(데이터·핫스팟 대안 논의).

자동 전환 기능 자체에 대한 기사(맥락용):
- 구글이 Android 16 QPR3 베타에서 "Adaptive Connectivity"를 "모바일 네트워크로 자동 전환"과 "배터리용 네트워크 최적화" 두 개 스위치로 나눔 [B13]. 이 기능 때문에 불편했다는 기사도 있음 [B14]. (→ 사용자 불만이 제조사 설정 변경으로 이어졌다는 정황. 인과관계는 추정)

### 2-2. 한국 예시

| # | 제목 | 곳 | 날짜 | 반응 | 출처 |
|---|---|---|---|---|---|
| 1 | 모바일 데이터 항상 켜놔도 돼나요? | 삼성 멤버스 커뮤니티 | 2024-07-15 | 조회 2,837, 댓글 6, 좋아요 5 | [B15] |
| 2 | 5g wifi 같이 켜두면 배터리 소모 더 심하지 않나요? | 뽐뿌 휴대폰포럼 | 2024-05-09 | 조회 1,336 | [B16] |
| 3 | 인터넷 속도 와이파이 데이터 티켓팅 | 네이버 지식iN | 모름 | 모름 | [B17] |
| 4 | 수강신청 와이파이vs데이터 | 네이버 지식iN | 모름 | 모름 | [B18] |
| 5 | 핸드폰 데이터 vs 피시방 와이파이 뭐가 더 빠른가요? | 네이버 지식iN | 모름 | 모름 | [B19] |
| 6 | 와이파이와 LTE 속도가 다른 이유가 뭘까? | 모요 커뮤니티 | 모름 | 모름 | [B20] |

내용 요약(의역):
- #1: 부모님은 "집에선 데이터 끄고 와이파이 켜야 빠르다", 친구는 상관없다 해서 헷갈린다는 질문. 한 답변은 5G가 좋은 위치에선 와이파이보다 빠를 수 있어 "맞기도 틀리기도" 하다고 설명. 다른 답변은 LTE/5G·와이파이 환경에 따라 달라 하나로 말할 수 없다고 함.
- #2: 글쓴이는 와이파이 쓸 땐 데이터를, 데이터 쓸 땐 와이파이를 끄는 자동화(매크로)를 오래 써왔다고 함.
- #3, #4, #5: 티켓팅·수강신청·PC방처럼 "지금 이 순간 어느 쪽이 빠르냐"가 중요한 상황에서 속도측정 캡처를 올리고 어느 쪽을 써야 하냐고 묻는 유형. #4는 와이파이 약 300Mbps, 데이터 약 1.4Gbps로 측정됐다고 적음(검색 요약 기준).
- 참고: "갤럭시 와이파이 느릴 때 모바일 데이터로 자동 전환" 설정법을 다루는 블로그·유튜브 글이 여러 개 검색됨(익스트림매뉴얼, 네이버 블로그 2건, 티스토리, 유튜브) [B21]. 설정 안내 글이 계속 나온다는 건 관심이 있다는 정황이지만 양은 측정 못 함.
- 더쿠·디시에서는 이번 검색으로 딱 맞는 글을 찾지 못함(모름. 없다는 뜻 아님).

### 2-3. 숫자 자료 (Opensignal 등)

| 내용 | 숫자 | 시점 | 출처 |
|---|---|---|---|
| 스마트폰 사용자가 모바일망에서 와이파이보다 평균 다운로드가 빠른 나라 수 | 33개국 | 2018-11 | [B22] |
| 같은 보고서: 전체 분석국 중 모바일이 더 빠른 비율 | 41% | 2018-11 | [B22], [B23] |
| 4G만 비교 시 4G가 와이파이보다 빠른 나라 | 50개국 (분석국의 63%) | 2018-11 | [B22] |
| 모바일 우위가 가장 큰 나라 | 호주, 모바일이 13Mbps 더 빠름 | 2018-11 | [B22] |
| 와이파이가 크게 앞선 곳 | 홍콩 -38.6, 싱가포르 -34, 미국 -25 Mbps(모바일이 느린 폭) | 2018-11 | [B22] |
| 5G 주요 8개국 중 5G가 와이파이보다 평균 다운로드 빠른 나라 | 7개국 (예외: 미국) | 2020-05-06 | [B23] |
| 한국 5G 평균 다운로드 | 224Mbps (4G의 4.2배) | 2020-05-06 | [B23] |
| 한국 사용자의 5G 접속 시간 비율(5G Availability) | 14.2% | 2020-05-06 | [B23] |
| 미국 사용자의 화면 켜진 시간 중 와이파이 연결 비율(집 밖에서도) | 77~88% | 2024-10-31 | [B24] |
| 미국 T-Mobile 사용자의 집 밖 데이터 중 모바일 비율 | 25% (Xfinity Mobile은 16%) | 2024-10-31 | [B24] |
| 남아공: 모바일 평균 14.8Mbps vs 와이파이 8.8Mbps | (검색 요약 기준, 원문 미확인) | 2019-04-11 | [B25] |

주의:
- 2018 보고서에서 한국은 와이파이가 더 빠른 쪽에 속했다는 2차 요약이 있으나, Opensignal 원문 페이지에서 한국 수치를 직접 확인하지 못함 → 한국 2018 수치는 모름.
- 2020 보고서의 한국 "와이파이 74.5Mbps" 수치는 2차 기사 요약에서만 봤고 원문에서 확인 못 함 → 미확인으로 둠.
- 2021년 이후 Opensignal이 "와이파이 vs 모바일 속도"를 국가별로 다시 비교한 보고서는 이번 검색에서 못 찾음 → 최신 비교 수치는 모름.
- 2020 보고서 원문에는 5G가 빨라질수록 "와이파이를 끄고 모바일을 쓰면 더 빠른 상황"이 늘 거라는 취지의 전망이 있음(Opensignal의 의견) [B23].

### 2-4. 정리

사실(확인됨):
- 영어권·한국 모두 "와이파이가 느린데 데이터로 바꿔야 하나", "폰이 나쁜 와이파이를 안 놓는다", "자동 전환이 엉뚱하게 작동한다"는 글이 여러 해(2013~2024)에 걸쳐 꾸준히 존재함.
- 반응이 큰 편인 예: r/GooglePixel 자동 전환 설정 위치 질문(아카이브 기준 점수 274, 댓글 73), 삼성 멤버스 "데이터 항상 켜놔도 되나"(조회 2,837).
- 제조사(구글·삼성·애플)가 모두 자동 전환 기능(Adaptive Connectivity, 모바일 데이터로 전환/Intelligent Wi-Fi, Wi-Fi Assist)을 기본 탑재하고 있고, 구글은 2025~2026 베타에서 이 설정을 둘로 나눔.
- Opensignal 측정상 "모바일이 와이파이보다 빠른 경우"는 실제로 흔함: 2018년 33개국, 2020년 5G 주요 8개국 중 7개국.
- 한편 미국 사용자는 집 밖에서도 화면 켜진 시간의 77~88%를 와이파이에 연결돼 있음(2024).

추정(검증 안 됨):
- 글 하나하나의 반응은 작은 편(대부분 점수 한 자릿수~수십, 조회 수천). "자주 나오지만 크게 터지는 주제는 아님"으로 보임. 단, Reddit 실시간 점수·검색량을 못 봤으므로 이 판단은 약함.
- 질문 유형이 두 갈래로 나뉨: (a) 느린 와이파이를 안 놓는 문제, (b) 자동 전환이 괜히 데이터를 쓰는 문제. 한국에선 (c) 티켓팅·수강신청처럼 "지금 당장 어느 쪽이 빠른지" 확인하려는 상황형 질문이 눈에 띔.
- 빈도(월 몇 건, 검색량)는 측정 못 함 → 모름.

---

### 출처

- [B1] Reddit 아카이브 API(pullpush): https://api.pullpush.io/reddit/search/submission/?ids=t5umni,13iog0b,1b7bt48,l40ydu,14vp0v4,t6f0jb,1d7gq1f 및 https://api.pullpush.io/reddit/search/submission/?ids=3lxe26,5arq14,17hfikt,14a9mi2,11m3ces (확인 2026-12-02)
- [B2] https://www.reddit.com/r/GooglePixel/comments/l40ydu/where_is_switch_to_mobile_data_when_wifi_is_weak/
- [B3] https://www.reddit.com/r/AndroidQuestions/comments/t5umni/why_do_all_of_my_phones_hang_onto_terrible_wifi/
- [B4] https://www.reddit.com/r/AndroidQuestions/comments/13iog0b/my_phone_has_started_autoswitching_to_mobile_data/
- [B5] https://www.reddit.com/r/GooglePixel/comments/14vp0v4/pixel_7a_wifi_and_mobile_data_switching/
- [B6] https://www.reddit.com/r/techsupport/comments/t6f0jb/mobile_data_faster_than_wifi_but_youtube_videos/
- [B7] https://www.reddit.com/r/iphone/comments/3lxe26/is_it_me_or_does_wifi_assist_suck/ , https://www.reddit.com/r/iphone/comments/5arq14/wifi_assist_is_honestly_a_gimmick_it_has_never/
- [B8] https://www.reddit.com/r/digitalnomad/comments/14a9mi2/staying_at_hotels_how_wifi_is_awful_in_most_of/
- [B9] https://forums.macrumors.com/threads/lte-faster-than-wi-fi.1597642/
- [B10] https://helpforum.sky.com/t5/Broadband/Phone-apps-run-very-slow-on-Wi-Fi-Run-very-fast-when-Wi-Fi-is-switched-off/m-p/4627198
- [B11] https://forums.androidcentral.com/ask-question/965640-stop-weak-wifi-revert-mobile-data.html
- [B12] https://discussions.apple.com/thread/251856945 , https://discussions.apple.com/thread/255227462 (열람 불가, 제목은 검색 결과 기준)
- [B13] https://www.androidauthority.com/pixel-adaptive-connectivity-granular-control-android-16-3637536/
- [B14] https://tech.yahoo.com/phones/articles/pixels-network-switching-drove-crazy-110016785.html
- [B15] https://community.samsung.com/kr/conversations/s/%EB%AA%A8%EB%B0%94%EC%9D%BC-%EB%8D%B0%EC%9D%B4%ED%84%B0-%ED%95%AD%EC%83%81-%EC%BC%9C%EB%86%94%EB%8F%84-%EB%8F%BC%EB%82%98%EC%9A%94/r1_28152515
- [B16] https://www.ppomppu.co.kr/zboard/view.php?id=phone&no=3794630
- [B17] https://m.kin.naver.com/qna/dirs/10802/docs/477542648
- [B18] https://kin.naver.com/qna/detail.naver?d1id=1&dirId=107020101&docId=491761750
- [B19] https://m.kin.naver.com/qna/dirs/10704/docs/482171362
- [B20] https://moyoplan.com/community/questions/268d35c8/와이파이와-lte-속도가-다른-이유가-뭘까
- [B21] https://extrememanual.net/56861 , https://blog.naver.com/zelhumogris/223946934159 , https://blog.naver.com/godgold37/224043851028 , https://blackbee77.tistory.com/1327 , https://www.youtube.com/watch?v=mBhhPa7kFKU
- [B22] Opensignal, The State of Wifi vs Mobile Network Experience as 5G Arrives (2018-11): https://insights.opensignal.com/reports/2018/11/global-state-of-the-mobile-network
- [B23] Opensignal, 5G download speed is now faster than Wifi in seven leading 5G countries (2020-05-06): https://insights.opensignal.com/2020/05/06/5g-download-speed-is-now-faster-than-wifi-in-seven-leading-5g-countries
- [B24] Opensignal, Wi-Fi drives smartphone data consumption in the US (2024-10-31): https://insights.opensignal.com/2024/10/31/wi-fi-drives-smartphone-data-consumption-in-the-us-but-trends-vary-across-operators
- [B25] Opensignal, South Africa's smartphone users experience faster download speeds on mobile than Wifi (2019-04-11): https://www.opensignal.com/2019/04/11/south-africas-smartphone-users-experience-faster-download-speeds-on-mobile-than-wifi (원문 미열람, 검색 요약 기준)

---

## 3. 광고 없이 돈을 번 와이파이 앱

확인일: 2026-12-02 (모든 숫자 공통). 모르는 값은 "모름". 추정은 **(추정)** 표시.
Play 다운로드 수는 Google Play 공개 구간(예: 10M+)이며 누적 설치 수입니다. Play "인앱 가격 범위"는 페이지 HTML에서 뽑은 값으로, 해당 앱에 "In-app purchases" 표기가 있을 때만 적었습니다.

### 3-1. 사례 표

| 앱 | 수익 모델 | 가격 | 규모 | 광고 | 출처 |
|---|---|---|---|---|---|
| WiFiman (Ubiquiti) | 무료 앱, 돈은 하드웨어에서 남 (추정: 하드웨어 판매로 이어지는 입구 역할) | 무료, 인앱 결제 없음 | Play 10M+ | 없음 | [C1] |
| (참고) Ubiquiti 회사 전체 | 하드웨어 판매 | - | FY2026 매출 약 $3.3B (WiFiman 단독 매출 아님) | - | [C2] |
| Fing | 무료 + 구독 (B2C), 기기 인식 기술은 B2B 판매 | Premium $8.99/월, $79.99/년 · Professional $19.99/월, $179.99/년 | Play 50M+. 회사 매출 공개 안 됨 → 모름 | 없음 (Play에 광고 표기 없음) | [C3][C4][C5] |
| NetSpot (Etwok) | 무료 + 유료 에디션 (평생 라이선스 또는 연간 구독) | Mac App Store 인앱: Home $45, PRO $289. 공식 가격표는 JS로 그려져서 금액 확인 못 함 | 공식 사이트 주장 "1M+ users", "300k+ companies". Android Play 1M+ | 없음 | [C6][C7][C8] |
| WiFi Explorer (Intuitibits, macOS) | 한 번 구매 | 일반판 $19.99, Pro 3 $149.99 (US App Store) | 10년 누적(2022-01 기준): 일반판 229,371, Lite 159,032, Pro 3,708. 매출은 모름 | 없음 | [C9][C10][C11] |
| Ekahau AI Pro | B2B 엔터프라이즈 라이선스 + 필수 연간 구독 | 리셀러 기준 소프트웨어 $5,995 + 1년 Connect 구독 $1,995 = $7,990 | 모름 | 없음 | [C12][C13] |
| inSSIDer (MetaGeek, 현재 Oscium 소유) | 무료 + 구독 (MetaGeek Plus) | MetaGeek Plus $200/년 | 모름 | 없음 | [C14] |
| Speedify | 구독 (개인·가족·팀) | 개인 $14.99/월 또는 $89.99/년. 팀 $7.49/사용자/월(연간 결제) | Play 10M+ | 없음 | [C15][C16] |
| Network Analyzer Pro (Techet) | 한 번 구매 (유료 앱) + 무료판은 광고 | Pro $3.99 (Play, iOS 동일) | Pro: Play 100K+. 무료판: Play 5M+ (광고 있음) | Pro 없음 | [C17][C18][C19] |
| PingTools Pro | 한 번 구매 (유료 앱) + 무료판은 광고 | Pro $3.99 (Play) | Pro: Play 100K+. 무료판: Play 5M+ (광고 있음) | Pro 없음 | [C20][C21] |
| analiti | 무료 + 인앱 결제 | Play 인앱 $1.99–$89.99 | Play 1M+ | 없음 | [C22] |
| NetGuard (오픈소스, Marcel Bokhorst) | 무료 + 프로 기능 한 번 구매. GitHub/F-Droid 버전은 기부로 잠금 해제 | Play 인앱 $0.99–$8.49. 기부 €0.10부터, €7 이상이면 모든 기기에서 해제 | Play 10M+. 수익 모름 | 없음 | [C23][C24] |
| PCAPdroid (오픈소스) | 무료 + 유료 기능 (방화벽, 악성코드 탐지, PCAPng 내보내기). F-Droid 사용자도 Play에서 토큰 구매 후 라이선스 발급 | Play 인앱 $2.99–$11.99 | Play 500K+. GitHub Sponsors 후원자 1명 | 없음 | [C25][C26][C27] |
| Rethink DNS + Firewall (오픈소스) | 무료 + 인앱 결제, 기부(GitHub Sponsors, Stripe), 보조금 | Play 인앱 $0.99–$48.99 | Play 1M+. FOSS United 보조금 ₹7,00,000 (2025 후속 지원). 2023-11 서버비 월 약 $1,500까지 증가 | 없음 | [C28][C29][C30] |
| WiFi Analyzer (open-source, VREM) | 기부 (PayPal)만 있음 | 무료, 인앱 결제 없음 | Play 10M+, GitHub 별 5.2k. 기부 금액 모름 | 없음 | [C31][C32] |
| Meteor (Opensignal) | 무료·광고 없음. 크라우드소싱 데이터 수집 (추정: 데이터 분석 B2B 판매에 쓰임) | 무료 | 모름 | 없음 | [C33][C34] |
| nPerf | 프리미엄 + B2B 데이터 (nPerf Analytics: 통신사·규제기관 대상) | B2B 가격 공개 안 됨 → 모름 | Play 10M+ | **있음** (Play에 광고 표기) | [C35][C36] |
| (참고) Speedtest by Ookla | 광고 + B2B (망 품질 데이터·서비스) | - | Ziff Davis Connectivity 부문 2025년 매출 $230.7M | **있음** | [C37] |
| WiFi Analyzer (farproc) | 모름 | 모름 | Play 페이지가 없어짐 (2026-12-02 기준 404). AlternativeTo는 "단종"으로 표시 | 모름 | [C38] |
| NetCut (arcai) | 무료 + 유료 기능 (MAC 주소 변경 등, SourceForge 기준) | 모름 | 모름 (Play 페이지 확인 안 됨) | 모름 | [C39] |
| Wireless Diagnostics (Apple) | macOS 기본 탑재 도구라 따로 돈을 받지 않음 | 무료 | 해당 없음 | 없음 | 출처 없음 (일반 지식) |
| iPerf 앱들 | 조사했지만 대표 앱의 Play 페이지 확인 실패 → 모름 | 모름 | 모름 | 모름 | - |

### 3-2. 모델별 메모

**한 번 구매 (유료 앱 / 프로 업그레이드)**
- 저가 Android 도구(Network Analyzer Pro, PingTools Pro)는 둘 다 $3.99입니다. 그런데 유료판은 100K+, 광고 붙은 무료판은 5M+로 다운로드 차이가 약 50배입니다 [C17–C21]. 이 앱들의 돈은 광고 없는 유료판과 광고 있는 무료판, 두 갈래에서 들어옵니다.
- macOS 전문 도구 WiFi Explorer는 $19.99와 $149.99, 두 단계로 팝니다. 10년간 Pro는 3,708건으로 일반판(229,371)의 약 1.6%입니다 [C11]. 매출은 공개되지 않았습니다.
- 반대 사례: 광고 $12(3개월)를 벌다가 $2.99 프로판으로 바꾼 "NetScan Pro" 개발자는 3건, $9를 팔았다고 썼습니다. 작성 연도가 없어서 날짜는 모름입니다 [C40].

**구독**
- Fing(가정용 모니터링, 연 $79.99–$179.99), Speedify(연결 묶음, 연 $89.99), inSSIDer(연 $200)가 있습니다. 공통점은 계속 동작하는 기능(24시간 감시, VPN 서버, 클라우드 동기화)에 돈을 받는다는 것입니다.

**업무용 보고서 / 현장 조사 (IT 담당자 대상)**
- NetSpot: 히트맵 현장 조사와 보고서 기능으로 PRO $289(Mac 인앱)를 받습니다. "300k+ companies" 사용을 주장합니다 [C6][C7].
- Ekahau: 약 $8,000 수준의 엔터프라이즈 도구입니다 [C13]. 같은 Wi-Fi 분석이라도 개인용과 업무용은 가격이 수십~수천 배 차이 납니다.

**기부 / 후원 / 보조금**
- VREM WiFi Analyzer는 10M+ 다운로드인데도 기부 방법이 PayPal뿐이고, 금액은 공개되지 않았습니다 [C31][C32].
- PCAPdroid의 GitHub Sponsors 후원자는 1명입니다 [C27]. 기부만으로 운영하는 앱의 공개 금액을 찾지 못했습니다. Liberapay/Open Collective에서 네트워크 앱 계정도 찾지 못했습니다 → 모름.
- Rethink DNS는 기부만으로는 부족해서 보조금(FOSS United, Mozilla 등)과 인앱 결제를 함께 씁니다 [C28][C29][C30].
- 오픈소스이면서 유료인 구조: NetGuard와 PCAPdroid는 코드는 공개하면서 Play에서는 프로 기능을 팔고, F-Droid 빌드는 기부나 토큰으로 잠금을 해제합니다 [C23][C25].

**B2B / 데이터 / 하드웨어 입구**
- WiFiman: 앱으로는 돈을 받지 않습니다. Ubiquiti 매출은 하드웨어에서 나옵니다 [C1][C2] (입구 역할은 추정).
- Meteor(Opensignal), nPerf, Ookla: 무료 측정 앱으로 모은 데이터를 통신사·기관에 팝니다. Ookla 쪽 부문 매출은 연 $230.7M입니다 [C37]. 다만 Ookla와 nPerf는 광고도 붙어 있습니다.
- Fing: 기기 인식 기술을 Lansweeper가 인수했다고 발표했습니다 [C5].

**인디 개발자 매출 공개 글**
- Wi-Fi/네트워크 앱의 구체적 매출 공개 글은 Indie Hackers, r/androiddev에서 찾지 못했습니다 → 모름. 찾은 것은 위 NetScan Pro($9)와 WiFi Explorer 판매 건수(매출 없음)뿐입니다.

### 3-3. 정리 (관찰된 패턴)

- 광고 없이 돈을 받는 Wi-Fi 앱은 대부분 "무료 기본 + 유료 고급 기능" 구조입니다. 완전 유료 앱(Pro $3.99)은 무료판보다 다운로드가 훨씬 적습니다.
- 가격이 높은 쪽(PRO $289, Pro 3 $149.99, Ekahau 약 $8,000, inSSIDer 연 $200)은 모두 현장 조사, 히트맵, 패킷 분석 같은 업무용 기능입니다. 개인 소비자용은 $3.99–$20 수준입니다.
- 구독은 서버나 상시 감시처럼 계속 비용이 드는 기능에 붙어 있습니다.
- 큰 회사의 "무료·광고 없음" 앱(WiFiman, Meteor)은 앱 자체가 아니라 하드웨어나 데이터 사업에서 돈을 법니다. 이 구조는 개인 개발자가 그대로 따라 하기 어렵습니다 (추정).
- 오픈소스 앱 중 공개된 기부 금액은 매우 작거나(후원자 1명) 공개되지 않았습니다. 돈을 버는 오픈소스 앱은 Play 인앱 결제(NetGuard, PCAPdroid, Rethink)나 보조금을 함께 씁니다.
- 공개된 매출 숫자는 큰 회사(Ubiquiti, Ziff Davis)에만 있습니다. 개별 Wi-Fi 앱 매출은 거의 모두 "모름"입니다.

### 출처 (모두 2026-12-02 확인)

- [C1] WiFiman Google Play — https://play.google.com/store/apps/details?id=com.ubnt.usurvey
- [C2] Ubiquiti FY2026 실적 (8-K) — https://www.sec.gov/Archives/edgar/data/0001511737/000151173726000057/exhibit991-063026.htm
- [C3] Fing 가격 페이지 — https://www.fing.com/pricing/
- [C4] Fing Google Play — https://play.google.com/store/apps/details?id=com.overlook.android.fing
- [C5] Lansweeper, Fing 기기 인식 기술 인수 발표 — https://www.lansweeper.com/blog/press/lansweeper-announces-acquisition-of-fing-device-recognition-technology/
- [C6] NetSpot Mac App Store (인앱 Home $45 / PRO $289) — https://apps.apple.com/us/app/netspot-wifi-analyzer/id514951692
- [C7] NetSpot 가격 페이지 (사용자 수 주장, 평생/연간 구분) — https://www.netspotapp.com/netspotpro.html
- [C8] NetSpot Google Play — https://play.google.com/store/apps/details?id=com.etwok.netspotapp
- [C9] WiFi Explorer US App Store ($19.99) — https://apps.apple.com/us/app/id494803304
- [C10] WiFi Explorer Pro 3 US App Store ($149.99) — https://apps.apple.com/us/app/id1587083834
- [C11] Intuitibits "Happy 10th Anniversary, WiFi Explorer!" (2022-01-17) — https://www.intuitibits.com/?p=4449
- [C12] CDW Ekahau AI Pro 리스팅 — https://www.cdw.com/product/ekahau-ai-pro-license-1-license/5896213
- [C13] reach.dog Ekahau AI Pro ($5,995 + $1,995) — https://reach.dog/shop/acuity-rf/products/ekahau-ai-pro
- [C14] MetaGeek Plus — https://metageek.com/metageek-plus
- [C15] Speedify 가격 — https://speedify.com/?p=49838 (검색 결과 요약으로만 확인, 페이지를 직접 열지는 않음. TechRepublic 리뷰로 교차 확인: https://www.techrepublic.com/article/speedify-vpn-review/)
- [C16] Speedify Google Play — https://play.google.com/store/apps/details?id=com.speedify.speedifyandroid
- [C17] Network Analyzer Pro Google Play — https://play.google.com/store/apps/details?id=net.techet.netanalyzer.an
- [C18] Network Analyzer (무료판) Google Play — https://play.google.com/store/apps/details?id=net.techet.netanalyzerlite.an
- [C19] Network Analyzer Pro iOS — https://apps.apple.com/us/app/network-analyzer-pro/id562315041
- [C20] PingTools Pro Google Play — https://play.google.com/store/apps/details?id=ua.com.streamsoft.pingtoolspro
- [C21] PingTools (무료판) Google Play — https://play.google.com/store/apps/details?id=ua.com.streamsoft.pingtools
- [C22] analiti Google Play — https://play.google.com/store/apps/details?id=com.analiti.fastest.android
- [C23] NetGuard 공식 사이트 (기부 해제 조건) — https://netguard.me
- [C24] NetGuard Google Play — https://play.google.com/store/apps/details?id=eu.faircode.netguard
- [C25] PCAPdroid 유료 기능 문서 — https://emanuele-f.github.io/PCAPdroid/paid_features
- [C26] PCAPdroid Google Play — https://play.google.com/store/apps/details?id=com.emanuelef.remote_capture
- [C27] emanuele-f GitHub Sponsors — https://github.com/sponsors/emanuele-f
- [C28] Rethink Google Play — https://play.google.com/store/apps/details?id=com.celzero.bravedns
- [C29] FOSS United 후속 보조금 발표 — https://fossunited.org/blog/organization/announcing-follow-on-grant-to-rethink-dns
- [C30] F-Droid 포럼 "Rethink DNS costs $1500 per month" (2023-11-03) — https://forum.f-droid.org/t/rethink-dns-costs-1500-per-month-we-need-your-help-to-fund-it/24062
- [C31] WiFi Analyzer (open-source) Google Play — https://play.google.com/store/apps/details?id=com.vrem.wifianalyzer
- [C32] VREM WiFiAnalyzer GitHub README (PayPal 기부, 5.2k stars, GPLv3) — https://github.com/VREMSoftwareDevelopment/WiFiAnalyzer
- [C33] Meteor App Store ("Ad Free") — https://apps.apple.com/us/app/-/id1292709222
- [C34] Opensignal 블로그 "Speed testing with purpose" — https://insights.opensignal.com/2022/07/26/speed-testing-with-purpose
- [C35] nPerf 회사 소개 — https://www.nperf.com/en/about-us
- [C36] nPerf Google Play — https://play.google.com/store/apps/details?id=com.nperf.tester
- [C37] Ziff Davis FY2025 실적 (Connectivity 부문) — https://www.businesswire.com/news/home/20260223488387/en
- [C38] AlternativeTo farproc Wifi Analyzer — https://alternativeto.net/software/wifi-analyzer/about (Play 404: https://play.google.com/store/apps/details?id=com.farproc.wifi.analyzer)
- [C39] SourceForge NetCut — https://sourceforge.net/app/netcut/mac/
- [C40] dev.to "Monetizing my Android app with ads made $12" — https://dev.to/allnoworg_pro/monetizing-my-android-app-with-ads-made-12-3430
