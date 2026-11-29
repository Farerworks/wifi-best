# 경쟁 앱 기능 조사 (FEATURES)

2026-11-29 조사. 대상 버전: Wi-Fi Best(베스티파이) 0.9.0.
다른 앱의 **기능을 설명**한 것이고, 문구·그림은 가져오지 않았습니다.
`(일반 지식)` 표시는 웹에서 이번에 확인하지 못하고 기존에 알던 내용이라는 뜻입니다.

## 1. 한 줄 요약

경쟁 앱은 대부분 **"숫자와 그래프를 보여주고 판단은 사용자에게"** 맡기거나(WiFiAnalyzer, WiFiman),
**공유기 주인용**(NetSpot, Google Home, Fing)이거나, **속도만** 잽니다(Ookla).
"지금 이 자리에서 어디에 붙을지"를 점수·이유·안정성으로 답해 주는 앱은 여전히 없습니다.
우리가 채울 빈칸은 **업로드/부하 중 응답 시간, 홈 화면 위젯, 기록 보기·내보내기, 보안 경고 조금 더** 정도입니다.

## 2. 경쟁 앱별 표

| 앱 | 핵심 기능 | 사람들이 좋아하는 점 | 불만 (리뷰 기반) | 우리와 비교 |
|---|---|---|---|---|
| **WiFiman** (Ubiquiti) | 주변 AP·채널 목록, 속도 측정(와이파이/모바일), 같은 망 기기 찾기, 최근 버전에 응답 시간 그래프. 실시간 신호·로밍 모니터링은 UniFi 장비가 있어야 함 | 완전 무료, 광고 없음. Play 평점 높음(약 4.7) | 속도 측정이 Ookla보다 느리게 나온다, 제조사 데이터 수집 같다, 리뷰 요청 팝업, 위젯 오류, 권한이 많다 | 좋은 기능 상당수가 UniFi 장비 전용. 우리는 장비 없이 어느 카페에서나 동작 |
| **NetSpot** | 집 도면 위에 걸어 다니며 신호를 찍는 **히트맵**(신호, 신호 대 잡음비 등), 설치 전 배치 계획, 속도 측정 | 히트맵으로 집 안의 죽은 구역이 눈에 보임 | 히트맵은 유료(Plus/Home)인지 무료인지 공식 안내끼리도 엇갈림. 측정에 걷는 시간이 많이 듦. 리뷰 대부분이 회사가 고른 것 | 공유기 **설치하는 사람**용. 우리는 **이미 있는 와이파이 중 고르는 사람**용. 겹치는 건 "자리 기억하기" 정도 |
| **WiFiAnalyzer** (VREM, 오픈소스) | 채널별 신호 그래프, AP별 신호 시간 그래프, 채널 등급, 채널 폭(40~320MHz) 표시, 6GHz, 거리 추정, AP 정보 내보내기, 제조사(OUI) 조회, 필터(대역·신호·보안·SSID), 스캔 일시정지 | GPL-3.0, F-Droid 판은 광고 없음, 인터넷 권한 없음, 데이터 수집 없음. "광고 없는 분석 앱" 추천 1순위 | 화면이 빽빽하고 초보에게 어렵다. 판단은 안 해 줌. Play에는 이름 비슷한 가짜 복제 앱이 있음 | 우리 F-Droid 직접 경쟁자. 그래프는 그쪽이 더 많고, **점수·이유·안정성·속도·자리 기억**은 우리만 있음 |
| **Fing** | 같은 망에 붙은 기기 찾기와 기기 종류 알아맞히기, 속도 측정, 포트·DNS 도구. 유료: 자주 스캔, 침입 기기 알림, 공유기 취약점 점검 | 우리 집에 누가 붙었는지 가장 쉽게 보여줌 | **구독 강요**(무료는 하루 1번 같은 제한), 안드로이드에서 유료 계정을 못 알아봄, 고객 지원 불만 | 목적이 다름(기기 관리). 신호 분석은 약함 |
| **Speedtest** (Ookla) | 다운로드·업로드·핑·지터, **대기/다운로드 중/업로드 중 3단계 응답 시간**, 동영상 테스트, 기록, 통신사 커버리지 지도, 장애 정보(Downdetector), 유료 VPN | 업계 기준처럼 쓰임, 지도 | **광고**(측정을 방해할 정도라는 리뷰), 위치 권한을 계속 요구, 무겁다. 리뷰어 지적: 어떤 연결(와이파이/데이터)로 쟀는지 헷갈림 | 우리는 **어느 와이파이로 쟀는지 묶어서** 저장하고 데이터와 나란히 비교. 업로드·부하 중 응답 시간은 우리에게 없음 |
| **Cloudflare 1.1.1.1** | 빠르고 사생활 보호하는 DNS, WARP(VPN 비슷한 터널) | 단순하고 무료 | (주로 2019~2021 글) 배터리를 많이 쓴다, 한참 쓰다 인터넷이 끊긴다 | 와이파이 고르기 앱은 아님. 우리는 Cloudflare 속도 측정 **서버**만 씀 |
| **Google Home** (Nest Wifi) | 인터넷 속도 측정, **메시 테스트**(공유기끼리 연결 상태), 기기별 속도 측정, 지난 결과 | 구글 공유기 사용자에게 쉬움 | (일반 지식) 구글 공유기가 없으면 와이파이 기능은 거의 쓸 수 없음 | 자기 공유기 전용. 우리는 남의 와이파이(카페·공항)도 비교 |
| **Wifi Analyzer** (farproc, 원조) | 채널 그래프, 채널 추천, 신호 측정 | 가볍고 빠르고 단순 | 하단 광고(설정에서 잠시 숨기기만 가능). **지금은 사이트·앱 모두 사라짐**, 최신 안드로이드에서 안 된다는 글 | "단순하고 가벼운" 감성은 이어받을 만함 |
| **Network Cell Info Lite** | 모바일·와이파이 신호를 1초 단위로 보여주는 계기판, 위치별 신호 기록 지도, 속도 측정(다운·업·핑·지터), 기지국 대략 위치 | 모바일 신호 분석이 자세함 | 광고 있는 Lite판, 기기마다 값이 부정확할 수 있음(제조사가 API를 제대로 안 만든 경우) | **모바일 신호 세기**를 보여준다는 점이 우리 "데이터와 비교"에 참고됨 |
| **analiti** | 채널 사용률(공기 점유율) 기록 그래프, 보안 방식 상세, PDF 보고서, 핑·DNS 속도, 기기 스캔 | 무료 앱 중 가장 깊은 수치 | RSSI·SNR 같은 용어를 알아야 함(전문가용) | 깊이는 그쪽, 쉬운 설명은 우리 |
| **Instabridge** | 다른 사람이 공유한 와이파이 비밀번호 지도 | 오프라인에서도 비밀번호 찾기 | 광고 폭탄, 함께 깔리는 런처, 권한 과다, **비밀번호가 바뀌어도 반영 안 됨** | 우리 원칙(서버·수집 없음)과 정반대. 피해야 할 예 |
| **F-Droid 기타** | WiFiScanner(`org.bitbatzen.wlanscanner`): 단순 스캔 목록. FIND3 Scanner: 와이파이·블루투스 신호로 실내 위치 학습 | 오픈소스 | 기능이 적고 업데이트 정보가 적음 | FIND3은 우리 "자리 지문"과 같은 아이디어(신호 조합으로 장소 구분) |

## 3. 우리에게 없는데 있으면 좋을 기능

| # | 무엇 | 누가 이미 함 | 안드로이드에서 가능? | 난이도 |
|---|---|---|---|---|
| 1 | **업로드 속도** 측정 (화상통화·사진 올리기용) | Ookla, NCI, WiFiman | **가능.** Cloudflare 속도 서버는 업로드 주소도 있음(일반 지식). 데이터 사용량 표시 필요 | 쉬움 |
| 2 | **부하 중 응답 시간**: 다운로드하는 동안 응답 시간이 얼마나 늘어나는지("버퍼블로트"). 카페 와이파이가 "신호 좋은데 느린" 이유를 설명해 줌 | Ookla(3단계 핑), Cloudflare 웹 속도 측정(일반 지식) | **가능.** 다운로드 중에 지금 하는 HTTPS 응답 시간 측정을 같이 돌리면 됨 | 보통 |
| 3 | **홈 화면 위젯** ("지금 68점 · 1위 81점") | WiFiman, 여러 분석 앱 | **가능.** 단 백그라운드 스캔은 30분에 1번이라 위젯 값은 "마지막 결과 + 시각"으로 보여야 함 | 쉬움~보통 (Glance 라이브러리 쓰면 쉬움, AndroidX라 F-Droid 문제 없음) |
| 4 | **측정 기록 화면 + 내보내기(CSV)**: 장소·자리·와이파이별 속도와 끊김을 한눈에 | Ookla(기록), VREM(AP 내보내기), analiti(PDF) | **가능.** 이미 Room에 저장 중. 공유는 `ACTION_SEND`로 사용자가 직접 | 쉬움 |
| 5 | **와이파이 규격·채널 폭 표시** (Wi-Fi 6/7, 80/160MHz) 와 점수 반영 | VREM, analiti | **가능(제한적).** `ScanResult.getWifiStandard()`는 Android 11+, 채널 폭은 8.0+. 기기마다 값이 빠질 수 있음 | 쉬움 |
| 6 | **수상한 와이파이 경고**: 같은 이름인데 보안 방식이 다른 망(가짜 "쌍둥이" 의심), 저장한 이름의 공개망 | analiti(보안 상세), Fing 유료(공유기 점검) | **가능.** 스캔 결과만으로 판단 가능. 단 "의심"으로만 말해야 함(확실하지 않음) | 쉬움 |
| 7 | **공유기 제조사 표시** (BSSID 앞자리로 iptime, KT 등) | VREM, WiFiman | **가능.** 오프라인 OUI 목록을 앱에 넣어야 함(목록 라이선스 확인 필요). 무작위 MAC을 쓰는 AP는 안 나옴 | 쉬움 |
| 8 | **모바일 신호 세기** 미리 보기: 데이터를 쓰지 않고도 "지금 LTE/5G 신호 약함" 표시 | Network Cell Info | **가능.** `TelephonyManager`로 신호 세기는 읽을 수 있음. 기지국 정보는 위치 권한 필요. 속도는 실제로 재야 정확 | 보통 |
| 9 | **DNS 응답 속도/확인** ("주소 찾기가 느려서 느린 것") | analiti, Cloudflare 1.1.1.1 | **가능.** 연결된 네트워크에 묶어서 몇 개 주소를 조회해 보면 됨 | 보통 |
| 10 | **더 좋은 와이파이로 "한 번에" 연결** | 없음(누구도 일반 앱으로는 못 함) | **제한적.** Android 10+에서 앱이 와이파이를 직접 바꿀 수 없음. `WifiNetworkSuggestion`은 "추천"만 하고 고르는 건 시스템이 정하며, 비밀번호를 앱이 알아야 하고 첫 사용 때 사용자 승인이 뜸. `ACTION_WIFI_ADD_NETWORKS`는 사용자 확인 후 저장. 지금처럼 와이파이 패널(`Settings.Panel.ACTION_WIFI`)을 여는 게 현실적 | 보통(추천 API) / 이미 함(패널) |
| 11 | **걸어 다니며 찍는 간단 지도** (도면 없이 "자리 A/B/C" 비교표) | NetSpot(도면 히트맵), NCI(위치별 신호 지도) | **가능.** 우리 자리 지문으로 GPS 없이 "자리별 비교표"는 가능. 도면 히트맵은 사용자가 위치를 찍어야 해서 큼 | 보통(비교표) / 어려움(히트맵) |
| 12 | **같은 망 기기 목록** (누가 내 와이파이에) | Fing, WiFiman | **제한적.** Android 11+는 앱이 ARP 표를 못 읽음(일반 지식). mDNS 등으로 일부만 찾음. 우리 목적과도 거리가 멂 | 어려움 (권하지 않음) |
| 13 | **통신사 커버리지 지도 / 장애 정보** | Ookla(Speedtest Maps, Downdetector), NCI | **불가(우리 원칙상).** 여러 사람 데이터를 모으는 서버가 필요 → ROADMAP의 "하지 않는 것" | — |

참고 (이미 하고 있어서 표에서 뺀 것): 다른 앱이 스캔한 결과도 받아 쓰기(`SCAN_RESULTS_AVAILABLE_ACTION`, Android 10+), 와이파이 패널 열기, 응답 흔들림(지터), 빠른 설정 타일.

## 4. 우리만 가진 강점 (잃지 말 것)

1. **판단을 대신 해 줌**: 0~100점 한 개 + 감점 이유를 잃은 점수 순서로. 다른 앱은 그래프만 줌.
2. **"1위가 지금 와이파이보다 나은 이유" 비교.** 조사한 앱 중 아무도 안 함.
3. **연결 안정성(끊김·무응답·흔들림)을 점수에 넣음.** WiFiman은 UniFi 장비가 있어야 비슷한 걸 보여줌.
4. **와이파이 vs 모바일 데이터 나란히 비교 + 자동 연결 끄는 방법 안내.** Ookla는 어떤 연결로 쟀는지조차 헷갈린다는 지적이 있음.
5. **GPS 없는 자리 기억**(공유기 신호 지문)과 "지난번 비슷한 자리" 기록. 남의 와이파이에서도 동작.
6. **남의 와이파이에서도 쓸 수 있음.** NetSpot·Google Home·Fing·WiFiman 고급 기능은 내 공유기/장비 전제.
7. **광고·계정·추적·서버 없음, Apache-2.0, F-Droid.** Ookla·Instabridge·Fing 불만의 대부분을 원천 차단.
8. **초보용 한국어 설명 + 한국 상황 팁**(SEOUL_Secure, iptime 5G 쌍둥이).
9. **스캔 제한을 숨기지 않고 남은 횟수·대기 시간을 보여줌.**

## 5. 리뷰에서 반복되는 불만 → 우리가 피해야 할 것

| 반복되는 불만 | 어디서 | 우리가 할 일 |
|---|---|---|
| 광고가 측정을 방해, 앱이 무거움 | Ookla, farproc, NCI Lite, Instabridge | 광고 영원히 없음. 앱 크기·시작 속도 관리 |
| 구독·유료 벽, 무료는 하루 1번 | Fing, NetSpot 히트맵 | 핵심 기능을 잘라 팔지 않기 |
| 위치 권한을 계속 요구, "항상 허용" 경고 | Ookla(안드로이드 리뷰) | 지금처럼 **알림 켤 때만** "항상 허용". 권한이 왜 필요한지 화면에서 한 줄 설명 유지 |
| 데이터 수집 같다, 권한이 너무 많다 | WiFiman, Instabridge | 인터넷 요청은 사용자가 누를 때만, 권한 목록 최소. F-Droid `NonFreeNet` 표시는 미리 설명 |
| 속도 결과가 다른 앱과 다르다 | WiFiman vs Ookla | 측정 서버·방식·한계(최대 8초/25MB)를 결과 옆에 표시. "다른 앱과 다를 수 있음" 안내 |
| 리뷰 요청 팝업 | WiFiman | 넣지 않기 |
| 위젯이 "불러올 수 없음"으로 멈춤 | WiFiman | 위젯을 만들면 값이 오래됐을 때 "몇 분 전" 표시, 실패해도 마지막 값 유지 |
| 화면이 빽빽하고 어렵다 | VREM, analiti | 그래프는 상세 화면 안쪽에. 첫 화면은 "베스트 1개 + 버튼 1개" 유지 |
| 정보가 낡았는데 반영 안 됨(비밀번호 등) | Instabridge | 자리 기록에 "3일 전"처럼 날짜를 항상 붙이고, 30일 넘으면 쓰지 않기(지금 방식 유지) |
| 배터리를 많이 먹는다 | Cloudflare WARP(오래된 글) | 백그라운드는 15분 주기 유지, 안정성 측정은 앱이 열려 있을 때만(지금 방식) |
| 최신 안드로이드에서 안 됨, 개발 중단 | farproc | targetSdk를 계속 올리고, 오픈소스라 누구나 이어받을 수 있게 문서화 |
| 이름이 비슷한 가짜 앱 | VREM 복제 앱 | 앱 이름·패키지·서명 정보를 README와 F-Droid 설명에 분명히 |

## 6. 가져올 것 5가지

1. **업로드 속도 + 부하 중 응답 시간** — "신호 좋은데 왜 느려?"에 답하는 숫자. 속도 측정에 붙이기만 하면 됨.
2. **홈 화면 위젯** — 빠른 설정 타일의 확장. 마지막 결과와 시각을 정직하게 표시.
3. **측정 기록 화면 + CSV 내보내기** — 이미 저장 중인 데이터를 보여주기만 하면 됨.
4. **수상한 와이파이(같은 이름·다른 보안) 경고** — 스캔만으로 가능, 공공장소 사용자에게 바로 도움.
5. **와이파이 규격(Wi-Fi 6/7)·채널 폭 표시와 점수 반영** — 몇 줄짜리 API, 같은 5GHz끼리도 차이를 설명 가능.

## 7. 출처

실제로 이번에 열어 보거나 검색 결과로 확인한 곳입니다.

- WiFiAnalyzer F-Droid: https://f-droid.org/en/packages/com.vrem.wifianalyzer/
- WiFiAnalyzer GitHub: https://github.com/VREMSoftwareDevelopment/WifiAnalyzer
- WiFiScanner F-Droid: https://f-droid.org/id/packages/org.bitbatzen.wlanscanner/
- FIND3 Scanner F-Droid: https://f-droid.org/en/packages/com.internalpositioning.find3.find3app/
- WiFiman (AppBrain): https://www.appbrain.com/app/com.ubnt.usurvey
- WiFiman 리뷰 모음: https://justuseapp.com/en/app/1385561119/ubiquiti-wifiman/reviews
- WiFiman 공식 도움말: https://help.ui.com/hc/en-us/articles/205204150
- WiFiman 2.13.0 변경 내역: https://www.apkmirror.com/?p=11088529
- NetSpot 안드로이드: https://netspotapp.com/android
- NetSpot 3.0 / 3.2 안내: https://www.netspotapp.com/help/netspot-for-android-3-0-with-wifi-heatmaps , https://netspotapp.com/help/netspot-3-2-for-android-with-free-wifi-heatmaps
- 안드로이드 분석 앱 비교(테스트 리뷰): https://bestforandroid.com/wifi-signal-apps
- Fing 리뷰: https://www.producthunt.com/products/fing/reviews , https://www.trustpilot.com/review/fing.com?page=3
- Fing 무료/유료 차이: https://help.fing.com/hc/en-us/articles/16670646589468 , https://betanews.com/article/analyze-your-network-from-an-android-or-ios-device-with-fing/
- Ookla Speedtest: https://apps.apple.com/us/app/id300704847 , https://unitq.com/unitq-scorecards/speedtestbyookla , https://alternativeto.net/software/speed-test/about
- Cloudflare WARP 반응: https://www.ghacks.net/2019/09/25/cloudflares-warp-vpn-is-now-available-to-all-a-first-look/ , https://community.cloudflare.com/t/warp-stops-working/289748 , https://www.knowyourmobile.com/news/cloudflare-1111-with-warp-app/
- Google Home 메시·속도 테스트: https://support.google.com/googlenest/answer/7620337 , https://www.androidpolice.com/2021/09/14/wi-fi-feeling-a-little-sluggish-latest-google-home-update-lets-you-quantify-per-device-speeds/
- farproc Wifi Analyzer: https://alternativeto.net/software/wifi-analyzer/about , https://mobile.softpedia.com/android/Wifi-Analyzer-Android-Review-820.html
- Network Cell Info Lite: https://www.m2catalyst.com/nci-lite , https://www.apkmirror.com/?p=3122830
- analiti: https://analiti.com
- Instabridge 리뷰: https://kimola.com/reports/unlock-user-insights-with-instabridge-feedback-analysis-google-play-en-us-154377 , https://ca.trustpilot.com/review/instabridge.com
- 약한 와이파이에서 안 넘어가는 문제: https://forums.androidcentral.com/threads/wifi-wont-switch-to-strongest-ap.891257 , https://r2.community.samsung.com/t5/Galaxy-S/Wifi-doesn-t-switch-to-stronger-network/td-p/11123737
- 안드로이드 스캔 제한·권한: https://developer.android.com/develop/connectivity/wifi/wifi-scan
- 안드로이드 WifiNetworkSuggestion: https://developer.android.com/develop/connectivity/wifi/wifi-suggest

`(일반 지식)`으로 쓴 것: Google Home이 구글 공유기 없이는 거의 쓸모없다는 점, Cloudflare 업로드 측정 주소, Android 11+ ARP 표 차단, Cloudflare 웹 속도 측정의 부하 중 응답 시간.
Reddit 글은 검색에서 직접 찾지 못해 인용하지 않았습니다. Google Play 리뷰 원문도 직접 열지 못해, 리뷰 내용은 위 모음 사이트 기준입니다(일부는 iOS 리뷰 포함).
