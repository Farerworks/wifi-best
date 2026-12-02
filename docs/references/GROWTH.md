# 베스티파이 성장 조사

> 2026-12-02 조사. 연구실이 쓴 **참고 자료와 추천**이에요. 결정은 본부의 `docs/DECISIONS.md`에만 적어요.
> 모든 숫자에는 출처와 확인한 날짜를 달았어요. 모르는 건 "모름"으로 적었어요.
> 출처 번호는 앞쪽(1~2장)과 뒤쪽(3~4장)이 **따로** 매겨져 있어요. 각 부분 끝에 있는 출처 목록을 보세요.
> 함께 보면 좋은 문서: [FEATURES.md](FEATURES.md), [STORE_AND_LAUNCH.md](STORE_AND_LAUNCH.md), [PLATFORMS.md](PLATFORMS.md), [OPEN_SOURCE.md](OPEN_SOURCE.md)

## 1. 비슷한 와이파이 앱

> 기능 비교는 이미 [FEATURES.md](https://github.com/Farerworks/wifi-best/blob/main/docs/references/FEATURES.md) [12]에 있어요. 여기서는 **규모(다운로드·평점), 돈 버는 방식, 불만**만 더해요.
> 숫자 읽는 법: 해외 앱은 플레이 **미국 페이지**, 한국 앱은 **한국 페이지** 기준이에요. 같은 앱도 나라 페이지마다 평점이 달라요 (예: 인스타브리지 미국 4.2 / 한국 4.0) [4]. 모두 2026-12-02 확인.
> "리뷰 불만"은 플레이 페이지 첫 화면에 보이는 리뷰 몇 개 + FEATURES.md 정리라서, **표본이 작아요**.

| 앱 | 무엇을 하나 | 다운로드·평점 | 돈 버는 방식 | 리뷰 불만 TOP |
|---|---|---|---|---|
| **WiFiman** (유비쿼티) | 주변 와이파이·채널 목록, 속도 측정 | 1,000만+ · 4.7 (32.7만 명) [1] | 광고·결제 표시 없음. 개발사가 공유기 회사(유비쿼티)예요 [1]. 앱으로 돈 버는지는 모름 | 속도가 다른 앱보다 낮게 나옴, 리뷰 요청 창, 권한 많음 [12] |
| **Fing** | 같은 망 기기 찾기, 속도 측정 | 5,000만+ · 4.5 (94.6만 명) [2] | 앱 안 결제 (구독) [2] | 무료 기능 제한·구독 유도 [12] |
| **Speedtest** (Ookla) | 속도 측정의 표준 | 1억+ · 4.6 (149만 명) [3] | 광고 + 앱 안 결제 [3] | 광고가 측정 방해, 위치 권한 요구 [12] |
| **Instabridge** | 남이 공유한 와이파이 비밀번호 지도 | 1억+ · 4.2 (417만 명) [4] | 광고 + 앱 안 결제 [4] | 로그인 강요, 홈 화면(런처)을 바꾸라고 계속 요구 [4], 광고 [12] |
| **WiFi Map** | 비밀번호 공유 지도 + 해외 eSIM 판매 | 1억+ · 4.3 (304만 명) [5] | 광고 + 앱 안 결제 + eSIM 판매 [5] | "결제한 적 없는데 결제됐다", 유료라는 안내 부족 [5] (한국 페이지 리뷰) |
| **WiFiAnalyzer** (VREM, 오픈소스) | 채널 그래프, 신호 시간 그래프 | 플레이 1,000만+ · 4.1 (2.9만 명) [6] / F-Droid는 숫자 없음 [13] | 없음 (오픈소스) [6] | 화면이 어렵고 판단은 사용자 몫 [12] |
| **analiti** | 아주 자세한 수치·보고서 | 100만+ · 4.3 (1.0만 명) [7] | 앱 안 결제 [7] | 전문 용어가 많아 어려움 [12] |
| **NetSpot** | 집 도면 위 신호 지도(히트맵) | 100만+ · 4.0 (6,570명) [8] | 앱 안 결제 [8] | 유료/무료 경계가 헷갈림, 측정에 시간 많이 듦 [12] |
| **WiFi Analyzer** (farproc, 원조) | 채널 그래프 | 모름 — 플레이 페이지가 **없어짐 (404)** [9] | 모름 | 앱이 사라짐 [9][12] |
| **벤치비** (레드브릿지, 한국) | 속도 측정, 장소별 기록 | 100만+ · **1.8** (9,641명, 한국 페이지) [10] | 광고 [10] | 다운·업로드가 "0"으로 나오는 오류, 데이터 소모 걱정 [10] |
| **공공와이파이** (NIA, 한국) | 주변 공공와이파이 위치·품질 측정 | 10만+ · 3.8 (321명) [11] | 없음 (공공) [11] | 지도 위치가 실제와 다름, 지자체 와이파이 빠짐, 검색이 나쁨 [11] |
| 통신사(KT·SKT·LGU+) 와이파이 앱 | — | 모름: 플레이 검색에서 단독 와이파이 앱을 찾지 못함 (2026-12-02 검색) | 모름 | 모름 |

**눈에 띄는 점** (모두 위 표의 출처 기준)
- 다운로드 1억+ 앱(Speedtest, Instabridge, WiFi Map)은 **셋 다 광고 + 결제**예요 [3][4][5].
- 광고 없는 앱(WiFiman, VREM)은 평점이 높거나 괜찮아요 (4.7, 4.1) [1][6].
- 한국 앱 둘은 평점이 낮고(1.8, 3.8) 리뷰 수도 적어요 [10][11]. **한국 시장에 "잘 만든 와이파이 앱"이 비어 있다**는 신호일 수 있어요 (추천 해석, 확정 아님).
- "비밀번호 공유" 앱은 규모가 크지만 불만이 결제·로그인·권한에 몰려 있어요 [4][5].

### 베스티파이가 다른 점
- **답을 한 줄로 줌**: 0~100점과 이유, "1위가 지금 와이파이보다 나은 이유". 위 표의 앱은 숫자·그래프만 보여 주거나(WiFiman, VREM, analiti) 속도만 재요(Speedtest, 벤치비) [12].
- **광고·로그인·결제·위치 수집 없음**: 1억+ 앱 셋이 모두 광고+결제인 것과 반대예요 [3][4][5]. Instabridge의 "로그인 강요" 불만 [4]이 우리에겐 없어요.
- **남의 공유기가 필요 없음**: 카페·공항처럼 남의 와이파이에서도 그대로 써요 (WiFiman·NetSpot·Fing 고급 기능은 자기 공유기 전제) [12].
- **한국어 설명이 쉬움**: 한국 앱 둘의 평점이 낮은 자리 [10][11]에 들어갈 여지가 있어요.

### 베스티파이가 약한 점
- **플레이 스토어에 없음**: 깃허브 APK만 있고 F-Droid는 신청 전이에요 ([STATUS.md](https://github.com/Farerworks/wifi-best/blob/main/docs/STATUS.md)). 대부분 사람은 플레이에서만 앱을 찾아요 (이건 일반 상식, 숫자 출처 없음).
- **사용자가 아주 적음**: 지금 테스트 12명 (STATUS.md). 위 앱들은 리뷰만 수천~수백만 개예요.
- **안드로이드만**: 아이폰은 주변 와이파이 목록을 못 읽어요 ([PLATFORMS.md](https://github.com/Farerworks/wifi-best/blob/main/docs/references/PLATFORMS.md)).
- **모두의 데이터(크라우드)가 없음**: "가기 전에 어디 와이파이가 좋은지" 지도는 못 보여 줘요. Instabridge·WiFi Map·공공와이파이 앱은 지도가 핵심이에요 [4][5][11]. 우리는 **지금 그 자리**에서만 알려 줘요.
- **비밀번호를 못 알려 줌**: 잠긴 와이파이는 점수를 매겨도 붙을 수 없어요. 비밀번호 공유 앱이 큰 이유가 이것일 수 있어요 (추측이라 확인 필요).
- **브랜드 인지도 0**: 이름을 아는 사람이 없어요. 벤치비처럼 "속도 측정 = 벤치비" 같은 연결이 없어요.

---

## 2. 누가 가장 필요할까

> 홍보 채널 규칙(GeekNews, 디스콰이엇, 클리앙, 네이버 카페, 레딧 일부 등)은 [STORE_AND_LAUNCH.md 6장](https://github.com/Farerworks/wifi-best/blob/main/docs/references/STORE_AND_LAUNCH.md) [28]에 있어요. 여기선 **사람 무리별로** 새로 찾은 것만 적어요.

### 2-1. 카페에서 일하는 원격 근무자·프리랜서
- **필요한 상황**: 카페에 앉았는데 와이파이가 3~4개(카페 것, 옆 가게 것, 통신사 것). 화상 회의 전에 "어느 걸 잡아야 안 끊길까"를 바로 알고 싶음.
- **규모**:
  - 한국 프리랜서 약 406만 명 (2022년 기준, 플랫폼 노동자 포함) [16]. 정의에 따라 숫자 차이가 크고, 공식 통계는 없어요 [16].
  - 한국 재택·원격근무자 118.8만 명 (2021년, 통계청 인용 보도) [17]. 더 최근 공식 숫자는 **모름**.
- **모이는 곳**: 디스콰이엇, 커리어리 ([28]에 규칙 있음), r/remotework (약 64.9만 명, 규칙 본문은 확인 못 함 [26]), 쓰레드 (해시태그 규모는 모름).

### 2-2. 대학생·수험생 (카페·도서관 "카공족")
- **필요한 상황**: 카페·도서관에서 인강을 보거나 과제를 올리는데 와이파이가 느림. 스터디카페 와이파이 vs 데이터 중 뭐가 나은지 궁금함.
- **규모**:
  - 고등교육기관 재적 학생 약 301.7만 명 (2025년 교육기본통계) [18].
  - Z세대 구직자 2,037명 조사에서 **70%가 주 1회 이상 카페에서 공부**, 10%는 주 5회 이상 [15]. 다만 카페 고르는 이유로 "와이파이·전기"는 **7%뿐** [15] → 와이파이가 1순위 고민은 아니에요.
- **모이는 곳**: 에브리타임 (누적 가입자 837만 명, 2026년 3월 기준이라고 광고대행사가 전함 [19]. 앱 홍보 규칙은 **모름**), 네이버 스터디·카공 카페 ([28]: 카페마다 규칙 다름), 인스타 해시태그 #카공 (규모 모름).

### 2-3. 해외 여행자 (숙소·카페·공항)
- **필요한 상황**: 해외 숙소에 와이파이가 여러 개(층별, 로비). 데이터 로밍·eSIM을 아끼려고 와이파이를 고르는데 어느 게 빠른지 모름. 공항에서 무료 와이파이가 여러 개라 헷갈림.
- **규모**: 2025년 한국인 출국자 **29,575,501명** (법무부 출입국 통계, 전년보다 3.0% 늘음) [14].
- **모이는 곳**: 네이버 여행 카페 '유랑' 등 (회원 수·홍보 규칙 **모름**. 네이버 카페 공통 주의는 [28]), 쓰레드 여행 이야기. WiFi Map이 이미 eSIM과 묶어 이 무리를 노리고 있어요 [5].

### 2-4. 공항·지하철·KTX 이용자
- **필요한 상황**: 공항에서 비행기 기다리며 무료 와이파이 여러 개 중 고르기. KTX에서 데이터가 끊길 때 열차 와이파이가 나은지 판단.
- **규모**:
  - 인천공항 2025년 여객 **7,407만 명** (개항 후 최대) [21].
  - 서울 공공와이파이 하루 평균 이용자 **421만 명** [22].
  - KTX 5G 품질이 2년 전보다 나빠지고 끊김이 반복된다는 국회 보도 [23] → "데이터 대신 와이파이"가 필요한 순간이 있음. KTX 연간 이용객 숫자는 **모름**.
- **모이는 곳**: 한 곳에 모이지 않아요. 공항·철도 이용자 전용 커뮤니티는 **찾지 못함**. 여행 카페(2-3)와 겹쳐요.

### 2-5. 디지털 노마드
- **필요한 상황**: 한 달씩 도시를 옮기며 카페·코워킹·숙소에서 일함. 매번 새 와이파이를 잡아야 해서 "여기서 제일 좋은 와이파이"가 매일 필요함.
- **규모**: 미국인 디지털 노마드 약 **1,850만 명** (MBO Partners 2025) [24]. 한국 숫자는 **모름**.
- **모이는 곳**:
  - r/digitalnomad: 약 240만 명 [25]. 규칙 사본에 따르면 블로그 링크는 본문에 내용을 다 쓴 경우만 허용, 자기 홍보는 "꾸준히 활동한 사람"에게만 허용 [25] (사본이라 최신 규칙은 직접 확인 필요).
  - Nomads.com(옛 Nomad List): **제품·스타트업 홍보 금지**, 대화와 아주 관련 있을 때만 허용, 회사 계정 금지 [27].

### 2-6. (추가) 한국에 온 외국인 관광객
- **필요한 상황**: 한국 카페·지하철에서 한글 이름 와이파이(KT_WiFi, SEOUL_Secure 등) 중 무엇에 붙어야 하는지 모름.
- **규모**: 2025년 방한 외래관광객 **1,870만 명 넘음** (문화체육관광부 발표, 역대 최다) [20].
- **모이는 곳**: 모름 (이번에 조사하지 않음). 우리 앱이 영어를 지원하니 후보는 될 수 있어요 (추천 해석).

### 홍보방용 우선순위 (추천일 뿐, 결정 아님)

| 순위 | 무리 | 왜 (근거) | 첫 채널 후보 |
|---|---|---|---|
| 1 | 카페에서 일하는 원격 근무자·프리랜서 | "와이파이 고르기"가 매일 일 문제와 바로 이어짐. 한국에 수백만 명 규모 [16][17]. 디스콰이엇·커리어리처럼 **만든 사람 이야기를 받아 주는 곳**이 있음 [28] | 디스콰이엇, 커리어리, 쓰레드 |
| 2 | 해외 여행자·노마드 | 출국자 연 2,958만 명 [14], 큰 영어 커뮤니티 [25]. 다만 해외 커뮤니티는 홍보 규칙이 엄격함 [25][27] → **F-Droid·플레이 등록 뒤** 추천 | 네이버 여행 카페(규칙 확인 뒤), r/digitalnomad(꾸준히 활동한 뒤) |
| 3 | 대학생·카공족 | 숫자는 크지만 [15][18] 카페 고를 때 와이파이를 중요하게 보는 사람은 7%뿐 [15]. 플레이에 없으면 설치가 어려운 무리 | 에브리타임(규칙 확인 필요), 플레이 출시 뒤 |

### 출처 (1~2장)
모두 2026-12-02 확인.
1. [WiFiman — Google Play](https://play.google.com/store/apps/details?id=com.ubnt.usurvey)
2. [Fing — Google Play](https://play.google.com/store/apps/details?id=com.overlook.android.fing)
3. [Speedtest by Ookla — Google Play](https://play.google.com/store/apps/details?id=org.zwanoo.android.speedtest)
4. [Instabridge — Google Play](https://play.google.com/store/apps/details?id=com.instabridge.android) (미국·한국 페이지 둘 다 확인)
5. [WiFi Map — Google Play](https://play.google.com/store/apps/details?id=io.wifimap.wifimap)
6. [WiFi Analyzer (open-source, VREM) — Google Play](https://play.google.com/store/apps/details?id=com.vrem.wifianalyzer)
7. [analiti — Google Play](https://play.google.com/store/apps/details?id=com.analiti.fastest.android)
8. [NetSpot — Google Play](https://play.google.com/store/apps/details?id=com.etwok.netspotapp)
9. [Wifi Analyzer (farproc) — Google Play, 404 없음](https://play.google.com/store/apps/details?id=com.farproc.wifi.analyzer)
10. [벤치비 BenchBee SpeedTest — Google Play](https://play.google.com/store/apps/details?id=com.benchbee.AST) (한국 페이지 평점 1.8, 미국 페이지는 같은 리뷰 수에 5.0으로 표시돼 한국 값을 씀)
11. [공공와이파이 (NIA) — Google Play](https://play.google.com/store/apps/details?id=kr.co.publicwifi)
12. [FEATURES.md — 경쟁 앱 기능 조사](https://github.com/Farerworks/wifi-best/blob/main/docs/references/FEATURES.md)
13. [WiFiAnalyzer — F-Droid](https://f-droid.org/packages/com.vrem.wifianalyzer/)
14. [법무부 연도별 출입국자 현황](https://moj.go.kr/moj/2411/subview.do)
15. [한경 매거진 — Z세대 카공족 조사 (진학사 캐치, 2,037명)](https://magazine.hankyung.com/business/article/202508089193b)
16. [세계일보 — 프리랜서 406만 명 (2023-09)](https://www.segye.com/newsView/20230912515692)
17. [경향신문 칼럼 — 재택·원격근무자 118.8만 명 (2022-01)](https://www.khan.co.kr/opinion/column/article/202201280300125)
18. [이투데이 — 2025 교육기본통계, 고등교육 재적 301만6,724명](https://www.etoday.co.kr/news/view/2500983)
19. [AMPM 인사이트 — 에브리타임 가입자 837만 (광고대행사 글)](https://inside.ampm.co.kr/insight/59747)
20. [MTN — 2025 외래관광객 1,870만 명 (2025-12-23)](https://news.mtn.co.kr/news-detail/2025122309441087262)
21. [헤럴드경제 — 인천공항 2025 여객 7,407만 명](https://www.heraldk.com/article/2026012503175010498)
22. [서울시 — 공공와이파이 하루 이용자 421만 명](https://www.seoul.go.kr/news/news_report.do?nttNo=455932)
23. [MTN — KTX 5G 품질 악화 (2026-03)](https://news.mtn.co.kr/news-detail/2026031017345162996)
24. [MBO Partners — Digital Nomads 2025](https://www.mbopartners.com/state-of-independence/digital-nomads/)
25. [The Hive Index — r/digitalnomad 회원 수](https://thehiveindex.com/communities/r-digitalnomad/), [r/digitalnomad 규칙 사본](https://reddit.sudovanilla.org/r/digitalnomad)
26. [The Hive Index — r/remotework 회원 수](https://thehiveindex.com/communities/r-remotework/)
27. [Nomads.com 커뮤니티 규칙](https://nomads.com/faq/what-are-the-nomadscom-rules-5228830)
28. [STORE_AND_LAUNCH.md — 홍보 채널 표](https://github.com/Farerworks/wifi-best/blob/main/docs/references/STORE_AND_LAUNCH.md)

---

## 3. 추적 없이 성장 재기

앱 안에서는 아무것도 세지 않아요. 그래서 **앱 밖에 이미 공개된 숫자**만 봐요. (확인한 날: 2026-12-02, 출처 번호는 "출처 (3~4장)" 목록)

### 3-1. 볼 수 있는 숫자와 얻는 방법

| 숫자 | 어디서 | 누가 볼 수 있나 | 주의할 점 |
|---|---|---|---|
| 설치 파일 받은 횟수 (`download_count`) | GitHub API `GET /repos/Farerworks/wifi-best/releases` [1] | 누구나 (로그인 없이 시간당 60번) [2] | 아래 "주의" 참고 |
| 별(star), 포크, 지켜보기(watch), 이슈, PR 수 | `GET /repos/Farerworks/wifi-best` | 누구나 | `open_issues_count`에는 PR도 섞여 있어요 |
| 방문(views), 복제(clones), 어디서 왔나(referrers) | 저장소 → Insights → Traffic, 또는 `traffic/` API [3] | **쓰기 권한 있는 사람만** | **최근 14일만** 남아요 [3]. 매주 적어 두지 않으면 사라져요 |
| F-Droid 받은 횟수 (등록 후) | fdroid.gitlab.io/metrics 주간 JSON [4][5] | 누구나 | 아래 3-3 참고 |
| 구글 플레이 숫자 (등록 후) | Play Console [6][7][8] | 개발자만 | 아래 3-3 참고 |

**지금 바로 쓸 수 있는 명령**

PowerShell 한 줄 (버전별 받은 횟수 표):
```powershell
(Invoke-RestMethod https://api.github.com/repos/Farerworks/wifi-best/releases) | % { foreach($a in $_.assets){ [pscustomobject]@{tag=$_.tag_name; file=$a.name; dl=$a.download_count} } } | ft -AutoSize
```
curl (어디서나):
```bash
curl -s https://api.github.com/repos/Farerworks/wifi-best/releases | grep -E '"(tag_name|name|download_count)"'
```
gh (로그인된 경우, 합계까지):
```bash
gh api repos/Farerworks/wifi-best/releases --jq '[.[].assets[].download_count] | add'
gh api repos/Farerworks/wifi-best --jq '{stars:.stargazers_count, forks:.forks_count, watchers:.subscribers_count, issues_and_prs:.open_issues_count}'
gh api repos/Farerworks/wifi-best/traffic/views      # 주인만, 14일
gh api repos/Farerworks/wifi-best/traffic/popular/referrers
```

**오늘(2026-12-02) 실제로 잰 숫자** (위 명령을 직접 실행)

| 버전 | 파일 | 받은 횟수 |
|---|---|---|
| v1.0.0 (2026-12-01 올림) | bestifi-1.0.0.apk | **3** |
| v0.9.0 | wifi-best-0.9.0.apk / -debug.apk | 2 / 2 |
| v0.8.0 · v0.7.0 · v0.6.0 | -debug.apk | 2 · 2 · 2 |
| v0.5.0 · v0.4.0 | -debug.apk | 1 · 1 |
| v0.3.1 | -debug.apk | 2 |
| **합계** | | **17** |

- 별 0, 포크 0, 지켜보기 0, 열린 이슈+PR 0. 저장소 만든 날 2026-11-28.
- Traffic(최근 14일): 방문 0, 복제 0, 들어온 곳 없음. 저장소를 오늘 공개해서 아직 쌓이지 않은 것으로 보여요 (이유는 확실하지 않음).
- 지금 17번은 대부분 **우리가 직접 받은 것**일 가능성이 커요 (공개 전 올린 버전들). 그래서 **오늘 숫자를 "0점"으로 적어 두고**, 다음 주부터 늘어난 만큼만 보는 걸 추천해요.

**받은 횟수의 주의점**
- **설치 수가 아니에요.** 받기만 하고 안 깐 사람, 두 번 받은 사람이 섞여요. 지운 사람은 알 수 없어요.
- **Obtainium**이 새 버전을 확인할 때 파일까지 받는지, 정보만 보는지는 **모름** (공식 README에 설명 없음 [9]). 실제로 업데이트를 설치할 때는 파일을 받으니 한 번 더 세질 거예요.
- 검색 로봇, 미러 사이트, 자동 빌드(CI)가 받아 가도 숫자가 올라가요. 정확히 얼마나 부풀려지는지는 **모름**.

### 3-2. 그 밖의 공짜 신호 (추적 픽셀 없이)

- **GitHub 이슈·Discussions 글 수**: 진짜 사용자의 가장 확실한 흔적이에요.
- **글에 달린 반응**: GeekNews, 디스콰이엇, 레딧(r/fossdroid, r/androidapps), 스레드에 올린 글의 추천·댓글 수. 손으로 적어요.
- **이름 검색**: "베스티파이", "BestiFi", "wifi-best"를 구글·네이버·GitHub에서 한 달에 한 번 검색. 누가 우리를 소개했는지 알 수 있어요.
- **Traffic의 referrers**: 위 글들 중 어디서 사람이 왔는지 보여 줘요 (14일만 남으니 주마다 적기).
- **Google Search Console**: 우리 도메인 사이트가 있어야 써요. `bestifi.app`은 아직 안 샀으니 지금은 해당 없음 (STATUS.md "아직 정할 것").
- **Obtainium 앱 목록**: 사람들이 추가하는 앱 목록(Obtainium 쪽 설정 모음)에 우리 앱이 올라갔는지는 확인 방법을 이번에 찾지 못했어요 → **모름**.

### 3-3. 나중에: F-Droid와 구글 플레이

**F-Droid**
- F-Droid는 서버 기록에서 IP·기기 정보·들어온 주소를 지운 뒤 **주간 숫자만** fdroid.gitlab.io/metrics 에 JSON으로 공개해요 [4].
- 오늘 직접 열어 보니 `originserver.f-droid.org` 기록(2026-11-16 주)에 **파일별 받은 횟수**가 있어요. 예: WiFiAnalyzer `/repo/com.vrem.wifianalyzer_72.apk` 1,028번 [5].
- 단, 그 목록의 가장 작은 값이 **100**이었어요 → **한 주에 100번이 안 되는 파일은 안 보이는 것**으로 보여요 (직접 본 결과에서 추정, 공식 설명은 못 찾음).
- 또 **미러·캐시 서버에서 받은 것은 빠져요** [4]. 대부분이 미러로 받으니 실제보다 훨씬 적게 나와요.
- 결론: 처음엔 F-Droid 숫자가 "안 보이거나 0"일 가능성이 커요. 실망할 일이 아니에요.
- 확인 명령 (등록 후, 패키지 이름으로 찾기):
  `curl -s https://fdroid.gitlab.io/metrics/originserver.f-droid.org/index.json` → 최신 주 파일을 열어 `io.github.farerworks.wifibest` 검색.

**구글 플레이 (Play Console)**
- 사용자 늘어남(설치+다시 켬)과 줄어듦(삭제+비활성), 기기별 설치, 평점(일별 평균), 스토어 방문과 클릭 [6][7].
- **Android vitals**: 앱 멈춤(crash)·응답 없음(ANR)·배터리·메모리. 사용자가 공유에 동의한 기기의 데이터만, 28일 평균으로 봐요. 멈춤 비율 1.09%, ANR 0.47%를 넘으면 플레이에서 덜 보일 수 있어요 [8].
- 이건 구글이 폰에서 모으는 것이라 **우리 앱이 추적하는 게 아니에요**. 우리 원칙과 부딪히지 않아요.

### 3-4. 주간 점검 (약 10분)과 월간 돌아보기

**어디에 적나** (추천 2가지 중 고르기)
- A. `docs/metrics.md` 파일에 표 한 줄씩 추가 → 기록이 저장소에 남고, 다른 세션도 읽을 수 있어요.
- B. 구글 시트 → 그래프 그리기 쉬워요. 대신 세션들이 못 읽어요.

**매주 같은 요일에 적을 것**

| 날짜 | 1.0 이후 받은 횟수(합계) | 이번 주 늘어난 수 | 별 | 포크 | 이슈/글 | 14일 방문(순방문) | 들어온 곳 상위 3 | 메모(올린 글 등) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-02 | 3 (전체 17) | 0점 | 0 | 0 | 0 | 0 (0) | 없음 | 저장소 공개, 1.0 출시 |

순서: ① PowerShell 한 줄 실행 ② `gh api` 저장소·traffic 두 줄 ③ GeekNews·스레드 글 반응 보기 ④ 표에 한 줄 적기.

**우리 규모에서 "자라고 있다"는 신호 (제안, 근거 있는 기준은 없어요)**
- 받은 횟수가 **우리가 올린 글 없이도** 매주 조금씩 늘어요 (글 올린 주의 반짝 증가보다 이게 중요).
- **모르는 사람**이 이슈나 질문을 처음 올려요.
- 들어온 곳(referrers)에 **우리가 안 올린 사이트**가 나타나요.
- 별이 두 자리가 돼요.

**매달 첫 주 (약 30분)**
- 한 달 동안 늘어난 받은 횟수, 별, 이슈를 비교해요.
- 어떤 글·채널이 가장 많이 데려왔는지(referrers 메모) 정리해요.
- 이름 검색 한 번. 받은 의견 중 많이 나온 것 3개를 ROADMAP 후보로 적어요.

## 4. 성장 방향

각 선택지는 **효과 / 노력 / 위험 / 원칙(추적 없음)과 맞나** 순서로 적었어요. 결정은 본부가 해요.

**1. 더 많은 언어 (Weblate)**
- 효과: 큼. 지금은 한국어·영어뿐이에요. 플레이 앱 다운로드가 많은 나라는 인도 22.1%, 브라질 9.4%, 미국 7.1%, 인도네시아 7%, 멕시코 4.6% 순이에요 (2024-11~2025-11) [10]. 그래서 후보는 **포르투갈어(브라질), 스페인어(멕시코 등), 인도네시아어**. 인도는 영어로 어느 정도 커버된다고 볼 수도 있지만 확인된 근거는 없어요. (주의: 이 보고서 본문과 표의 인도 숫자가 서로 달라요 [10].)
- 노력: 작음~보통. Hosted Weblate "Libre" 무료 플랜 조건(공개·자유 라이선스)에 맞아요. 등록 방법은 [OPEN_SOURCE.md 2장](docs/references/OPEN_SOURCE.md). 번역은 자원봉사자가 해요.
- 위험: 번역이 낡으면 이상한 문구가 남아요. 원본이 한국어라 기준 언어를 정해야 해요.
- 원칙: 잘 맞아요.

**2. 홈 화면 위젯 (Glance)**
- 효과: 보통. 앱을 안 열어도 "지금 68점 · 1위 81점"이 보여 자주 떠올리게 해요. 1.0 다음 판으로 이미 정해 둔 일이에요 (DECISIONS 2026-11-30).
- 노력: 쉬움~보통. Glance는 Compose 방식으로 위젯을 만드는 AndroidX 도구예요 [11]. 단 백그라운드 스캔이 30분에 1번이라 "마지막 결과 + 시각"으로 보여야 해요 (FEATURES.md).
- 위험: 값이 오래되면 믿음을 잃어요. Glance는 아직 활발히 개발 중이라고 공식 안내에 있어요 [11].
- 원칙: 맞아요 (폰 안에서만).

**3. 자리 학습 (자주 가는 자리를 폰 안에서 익히기)**
- 효과: 보통. 집·회사·단골 카페에서 "여기선 늘 이게 1위"를 바로 알려 줄 수 있어요. 이미 자리 지문과 자리별 기록이 있어 그 위에 쌓는 일이에요 (ROADMAP 0.6).
- 노력: 보통. "자리 익히기"(1~2분 여러 번 재기)는 DECISIONS 2026-11-29에 "나중에"로 적혀 있어요.
- 위험: 와이파이 기록은 사실상 위치 정보예요 (ROADMAP "하지 않는 것"). 폰 밖으로 절대 안 나가게, 지우기 쉽게 해야 해요. 백그라운드 스캔은 배터리 문제로 이어질 수 있어요 (플레이에 "과한 백그라운드 와이파이 스캔" 지표가 있어요 [8]).
- 원칙: 폰 안에서만 하면 맞아요.

**4. 가게 주인용 기능 (가게 와이파이 점검)**
- 효과: 새 사용자층. 공유기 점검·채널 그래프가 이미 있어서, "손님용 보고서"(점수, 채널 조언)와 **와이파이 접속 QR**을 더하는 정도예요. 와이파이 QR은 `WIFI:T:WPA;S:이름;P:비밀번호;;` 같은 정해진 형식이 있어요 [12].
- 노력: 보통 (보고서 화면, 인쇄·PDF·이미지 저장).
- 위험: 가게 주인은 개발자 커뮤니티 밖에 있어서 알리기가 어려워요. 비밀번호를 QR에 넣는 건 사용자가 직접 입력할 때만.
- 원칙: 맞아요. 서버 없이 만들 수 있어요.

**5. 아이폰 버전**
- 요약: 아이폰은 **주변 와이파이 목록을 읽을 수 없어요**. 할 수 있는 건 "지금 붙은 와이파이 재기"와 아는 와이파이에 직접 붙어서 재는 실험 수준뿐이에요. 자세한 건 [PLATFORMS.md 2-1, 5, 7장](docs/references/PLATFORMS.md).
- 효과: 한국은 iOS가 44.33%로 커요 (2026-11) [13]. 하지만 핵심 기능(순위 매기기)이 빠진 "줄인 버전"이에요.
- 노력: 큼 (새 플랫폼, 애플 개발자 비용, 심사).
- 위험: 기대와 다른 앱이라 실망 리뷰. ROADMAP도 "iOS는 하지 않는 것"에 넣어 두었어요.
- 원칙: 맞지만, 가치가 작아요.

**6. 후원 / 유료**
- 선택지: GitHub Sponsors(한국 가능, 개인은 수수료 없음), Liberapay(한국은 PayPal로만), 플레이 유료 "응원 버전", 원하는 만큼 내기. 조건과 정책은 [OPEN_SOURCE.md 5장](docs/references/OPEN_SOURCE.md)에 있어요.
- 핵심 주의: F-Droid는 후원 링크를 메타데이터에 넣을 수 있어요. 플레이는 세금 공제 기부만 예외라 **앱 안 후원 버튼은 플레이판에서 문제가 될 수 있어요** (OPEN_SOURCE.md 5-2).
- 효과: 돈은 작을 가능성이 커요 (규모를 알 근거 없음, **모름**). 대신 "믿을 수 있는 앱" 이미지에 도움.
- 노력: 작음 (FUNDING.yml 한 줄). 원칙: 앱 밖 링크면 맞아요.

**7. 그 밖에**
- **F-Droid 신청**: 준비 끝, 사용자가 GitLab에서 직접 신청하면 돼요 (STATUS 8번). FOSS 사용자가 가장 먼저 찾는 곳이에요. 검토 기간은 이번에 확인 못 함 (**모름**).
- **구글 플레이 출시**: 가장 많은 사람이 쓰는 곳. 2023-11-13 이후 만든 개인 계정은 **테스터 12명이 14일 연속** 비공개 테스트를 해야 정식 출시가 돼요 [14]. 등록비 25달러 (STATUS.md).
- **윈도우 데스크톱 버전**: 윈도우는 주변 와이파이 찾기가 돼요 (위치 권한 필요). PLATFORMS.md 2-3, 5장. 노트북으로 카페에 가는 사람에게 맞지만 노력이 커요.
- **소개 글 올리기**: GeekNews·디스콰이엇·스레드 (STATUS 9번). 돈 안 들고, 3장의 숫자로 효과를 바로 볼 수 있어요.

### 추천 순서 (제안)

1. **오늘 숫자를 0점으로 적고 주간 점검 시작** (3-4). 이후 모든 일의 효과를 보려면 먼저 있어야 해요.
2. **F-Droid 신청** — 이미 준비가 끝났고, 공짜이고, 우리 원칙(광고·추적 없음)을 가장 잘 알아주는 곳이에요. 검토 기다리는 동안 다른 일을 할 수 있어요.
3. **소개 글 (GeekNews 등)** — F-Droid를 기다리는 동안 GitHub 링크로. referrers로 어느 글이 통했는지 봐요.
4. **후원 링크(FUNDING.yml)** — 노력이 거의 없고 F-Droid 메타데이터에도 같이 쓰여요.
5. **위젯** — 이미 정한 다음 판 기능. 기존 사용자가 자주 떠올리게 해요.
6. **번역 열기 (Weblate)** — F-Droid에 올라가면 외국 사용자가 보기 시작하니 그때가 좋아요.
7. **구글 플레이** — 가장 큰 배포 지렛대지만 테스터 12명·14일이 필요해요. 3번 글로 테스터를 모으며 준비하면 자연스러워요.
8. **자리 학습, 가게 주인용** — 사용자 의견이 모인 뒤 고르기.
9. **아이폰·윈도우** — 맨 뒤. 노력에 비해 지금 효과가 작아요.

이유 한 줄: **사람들이 앱을 찾을 수 있는 곳(배포)이 가장 큰 지렛대**이고, 그중 F-Droid는 준비가 끝나 비용이 0이에요. 기능은 배포 뒤에 들어오는 의견을 보고 고르는 게 덜 헛걸음이에요.

### 출처 (3~4장)

모두 2026-12-02에 확인했어요.

1. GitHub REST API 릴리스 파일(`download_count` 항목): https://docs.github.com/en/rest/releases/assets — 실제 숫자는 https://api.github.com/repos/Farerworks/wifi-best/releases 와 `/repos/Farerworks/wifi-best`, `/traffic/views`, `/traffic/clones`, `/traffic/popular/referrers` 를 직접 호출
2. GitHub API 요청 한도(로그인 없이 시간당 60번): https://docs.github.com/en/rest/using-the-rest-api/rate-limits-for-the-rest-api
3. GitHub Traffic(쓰기 권한자만, 14일): https://docs.github.com/en/repositories/viewing-activity-and-data-for-your-repository/viewing-traffic-to-a-repository
4. F-Droid 통계 방식(주간 JSON, 캐시 서버 기록 제외): https://f-droid.org/en/2021/03/01/fdroid-metrics-and-clean-insights.html
5. F-Droid 공개 통계 데이터(직접 열어 봄): https://fdroid.gitlab.io/metrics/ , https://fdroid.gitlab.io/metrics/originserver.f-droid.org/2026-11-16.json
6. Play Console 앱 통계(사용자 늘어남·줄어듦, 평점): https://support.google.com/googleplay/android-developer/answer/139628
7. Play Console 사용자층 보기(획득, 클릭, 활성 기기, 유지): https://support.google.com/googleplay/android-developer/answer/6263332
8. Android vitals(기준값, 28일, 동의한 사용자만): https://developer.android.com/topic/performance/vitals
9. Obtainium 공식 저장소: https://github.com/ImranR98/Obtainium
10. AppTweak 나라별 앱 다운로드(2024-11~2025-11): https://www.apptweak.com/en/reports/app-downloads-by-country
11. Jetpack Glance: https://developer.android.com/develop/ui/compose/glance
12. 와이파이 QR 형식(ZXing): https://github.com/zxing/zxing/wiki/Barcode-Contents
13. StatCounter 한국 모바일 OS 점유율(2026-11): https://gs.statcounter.com/os-market-share/mobile/south-korea
14. 플레이 새 개인 계정 테스트 조건(12명·14일): https://support.google.com/googleplay/android-developer/answer/14151465
- 저장소 안 문서: `docs/STATUS.md`, `docs/DECISIONS.md`, `docs/ROADMAP.md`, `docs/references/FEATURES.md`, `PLATFORMS.md`, `OPEN_SOURCE.md`
