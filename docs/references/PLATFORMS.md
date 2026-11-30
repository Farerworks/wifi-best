# 다른 기기로 넓히기 조사 (PLATFORMS)

2026-11-30 조사. 대상: 베스티파이(Wi-Fi Best) 안드로이드 앱을 **아이폰 · 맥 · 윈도우**로 넓힐 수 있는지.
모든 내용 옆에 근거를 적었고, 주소는 맨 아래 [6. 출처](#6-출처)에 번호로 모았습니다.
`(일반 지식, 미확인)` 표시는 이번에 웹에서 직접 확인하지 못한, 원래 알던 내용입니다.

## 1. 한 줄 요약

**윈도우와 맥은 "주변 와이파이 목록 찾기"가 됩니다(둘 다 위치 권한 필요). 아이폰은 일반 앱이 주변 목록을 볼 방법이 없습니다.**
점수 계산 코드(`core-scoring`)는 거의 그대로 다시 쓸 수 있고, 와이파이를 읽는 부분만 기기마다 새로 만들어야 합니다.
추천 순서: **윈도우 → 맥 → (작게 줄인) 아이폰**.

## 2. 기기별 "주변 와이파이 목록 찾기" 가능 여부

### 2-1. 아이폰 / 아이패드 (iOS) — 어려움

| 무엇 | 결론 | 근거 |
|---|---|---|
| 일반 앱이 주변 와이파이 목록 보기 | **안 됨.** 애플 공식 문서가 "iOS에는 일반 용도의 와이파이 스캔 API가 없다"고 씀 | [1] |
| `NEHotspotHelper` (주변 목록을 받을 수 있는 유일한 길) | **사실상 안 됨.** 애플이 따로 허락하는 특별 권한(`com.apple.developer.networking.HotspotHelper`)이 필요. 용도는 "로그인이 필요한 공공 와이파이(핫스팟) 연결 돕기" 하나뿐이고, "다른 용도(위치 찾기 등)는 기술·사업상 제한으로 쓸 수 없다"고 명시 | [1][2] |
| 그 권한, 누가 받나? | 통신사·공공 와이파이 사업자 같은 핫스팟 운영자 (일반 지식, 미확인). 애플 직원(DTS)이 포럼에서 "**신청 대부분이 거절된다**", "처리에 보통 몇 주, 가끔 몇 달"이라고 답함 | [3] |
| iOS 26 변화 | `NEHotspotHelper`가 **iOS 26에서 "더 이상 권장 안 함(deprecated)"** 처리되고, 앱 확장 기반 `NEHotspotManager`로 바뀜. 역시 핫스팟 인증용이라 우리 용도는 여전히 안 됨 | [2][4] |
| 신호 세기(`signalStrength`) | 0.0~1.0 값이 있지만, 애플 직원 답변: "**내 핫스팟 헬퍼가 관리하는 망에서만** 실시간으로 바뀐다". 일반 와이파이에선 못 받음 | [5][6] |
| 지금 연결된 와이파이 정보 (`NEHotspotNetwork.fetchCurrent`, iOS 14+) | **이름(SSID), 공유기 주소(BSSID), 보안 방식만** 줌. 문서: "다른 항목은 채우지 않는다" → **신호 세기·채널은 없음**. 조건: ① "Access Wi-Fi Information" 권한(엑스코드에서 켜기, 특별 신청 불필요) + ② **정확한 위치 권한** 허락 등 | [7][8] |
| 옛 방식 `CNCopyCurrentNetworkInfo` | 위치 권한 + 같은 권한 필요. 애플 문서 기준 **iOS 27.0에서 deprecated** 표시. 새 앱은 `fetchCurrent`를 써야 함 | [9] |
| Wi-Fi Aware (iOS 26 새 기능), DeviceDiscoveryUI | 공유기 없이 **기기끼리 직접 연결**하는 기술(iPhone 12 이상). 주변 공유기 목록과는 상관없음 → 우리에게 쓸모 없음 | [1][10] |

정리: 아이폰에서 우리가 얻을 수 있는 건 **"지금 붙은 와이파이 이름·주소·보안 방식" + 우리가 직접 재는 속도·응답 시간**뿐입니다.

### 2-2. 맥 (macOS) — 가능 (조건 있음)

| 무엇 | 결론 | 근거 |
|---|---|---|
| 주변 목록 찾기 (`CoreWLAN`의 `CWInterface.scanForNetworks`) | **가능.** 신호(RSSI), 잡음, 채널(대역·폭), 보안 등 받음 | [11][12][13] |
| 위치 권한 | **필수.** 애플 헤더 문서: "위치 서비스가 켜져 있고 사용자가 이 앱에 위치 사용을 허락하지 않으면 SSID 정보를 받을 수 없다". 애플 직원이 macOS 14(Sonoma)의 의도된 변경이라고 확인 | [14] |
| 실제 앱 사례 | WiFi Explorer 제작사도 "macOS는 위치 권한이 있는 앱에게만 주변 망 이름·BSSID를 보여준다"고 안내 | [15] |
| 주의할 버그 | 15.1에서 **명령줄 프로그램**은 권한이 있어도 이름이 비어 나오고, 같은 코드를 **일반 GUI 앱**으로 만들면 됐다는 사례. 맥 앱(창 있는 앱)으로 만들어야 안전 | [16] |
| 맥 앱스토어 샌드박스 | 앱스토어 앱은 **샌드박스 필수**(심사 지침 2.4.5). `CWWiFiClient`에서 받은 객체를 쓰면 "특별 예외 없이" 샌드박스에서 동작. 필요한 권한: 위치(`com.apple.security.personal-information.location`), 속도 측정용 바깥 연결(`com.apple.security.network.client`). CoreWLAN 자체엔 제한 권한 없음 | [11][17][18][19][16] |
| `airport` 명령어 | macOS 14.4부터 "deprecated, 앞으로 삭제" 경고 후 동작 안 함. 대신 "무선 진단 앱이나 `wdutil`을 쓰라"고 나옴. `wdutil`은 관리자(sudo) 권한이 필요하다는 보고 → 앱에서 쓰기 부적합 | [20][21] |

### 2-3. 윈도우 (Windows 10/11) — 가능 (위치 권한 필요)

| 무엇 | 결론 | 근거 |
|---|---|---|
| 주변 목록 (Native Wifi API: `WlanScan`, `WlanGetAvailableNetworkList`, `WlanGetNetworkBssList`) | **가능.** 공유기별 신호(dBm 단위 RSSI), 0~100 연결 품질, 채널 중심 주파수, 정보 요소(IE: 채널 폭·와이파이 규격 해석 가능) 제공. 안드로이드 `ScanResult`와 거의 같은 수준 | [22][23] |
| WinRT `Windows.Devices.WiFi.WiFiAdapter` | 가능. 앱 설정(manifest)에 `wiFiControl` 능력이 없으면 `RequestAccessAsync`가 항상 거절(DeniedBySystem) | [24] |
| **위치 권한 변경 (2024년 가을 기능 업데이트 = 24H2)** | 사용자가 "정확한 위치"를 허락하지 않으면 위 함수들이 **ERROR_ACCESS_DENIED**를 돌려줌. 앱별로 **한 번만** 시스템 허락 창이 뜸. 설정 › 개인 정보 및 보안 › 위치에서 켜야 함. `ms-settings:privacy-location`으로 설정 화면 열기 권장 | [25] |
| 지금 연결된 와이파이 이름만 필요할 때 | `GetConnectedSsid`를 쓰라고 안내(위치 권한 창을 줄이는 방법) | [25] |
| 마이크로소프트 스토어 | **2025년 9월부터 개인 개발자 등록 무료**(약 200개 나라, 카드 불필요). 일반 윈도우 프로그램(Win32)도 올릴 수 있고, MSIX로 포장하면 **서명도 무료** | [26] |

## 3. 비슷한 앱 비교

평점은 2026-11-30 미국 앱스토어 기준(애플 검색 API). 맥 앱스토어는 API에 평점이 안 나와 "—"로 둠.

| 기기 | 앱 | 주요 기능 | 가격 | 평점 | 사용자 불만 / 한계 |
|---|---|---|---|---|---|
| 아이폰 | **AirPort Utility** (애플) | 애플 공유기 관리. 숨은 **와이파이 스캐너**는 아이폰 "설정 › AirPort 유틸리티"에서 켜야 보임 [27][28] | 무료 | 3.1 (2,045) | 마지막 업데이트 2019년. 스캐너가 너무 숨어 있음, 배터리 위해 끄라는 안내 [28]. 애플 앱이라 일반 앱이 못 하는 스캔을 함 (일반 지식, 미확인) |
| 아이폰 | **Network Analyzer** (Jiri Techet) | 같은 망 기기 찾기, 핑, 경로 추적, 포트·DNS. Pro는 속도 측정 등 [29] | 무료 / Pro $3.99 | 4.6 (6,945) / Pro 4.8 | 이름은 "WiFi Scan"이지만 설명엔 **주변 와이파이 목록 기능이 없음** = iOS 한계 그대로 [29] |
| 아이폰 | **Speedtest** (Ookla) | 속도·응답 시간 측정 [29] | 무료 | 4.5 (28,496) | 광고, 위치 권한 요구 (FEATURES.md 참고) |
| 아이폰 | **WiFiman** (Ubiquiti) | 설명상 "사용 가능한 와이파이 감지", 망 기기 찾기, 속도 측정, 광고 없음 [29] | 무료 | 4.8 (41,831) | iOS에서 정말 주변 목록을 보여주는지는 설명만으로 확인 못 함 (미확인). 안드로이드와 같은 설명 문구로 보임 |
| 아이폰 | **NetSpot** (Etwok) | iOS판은 **속도 기반** 히트맵, 기기 찾기, 핑. 맥·윈도우판과 달리 주변 망 분석 없음 [30][31] | 무료 / Plus 1회 구매 | 3.7 (356) | 평점 낮음 |
| 맥 | **WiFi Explorer** (Intuitibits) | 주변 망 SSID·BSSID·제조사·신호·잡음·채널·보안, 채널 겹침 그래프, 위험 알림, CSV 내보내기, Wi-Fi 7·6GHz·320MHz [29] | $11.99 (Pro 3: $89.99) | — | 위치 권한이 없으면 스캔 자체가 안 됨 [15] |
| 맥·윈도우 | **NetSpot** | 실시간 분석(SSID·BSSID·신호·대역·채널), 도면 히트맵, 배치 계획 [31] | 무료판 + PRO/Enterprise | — | 공유기 설치하는 사람용, 유료 구분 복잡 (FEATURES.md 참고) |
| 맥 | **무선 진단** (macOS 기본) | Option 키 + 와이파이 아이콘 → "무선 진단 열기". 연결 문제 분석·요약 [32] | 무료(기본) | — | 일반인이 찾기 어려움. 점수·추천 없음 |
| 맥 | Airtool, WiFi Signal | (이번에 스토어에서 찾지 못함, 미확인) | — | — | — |
| 윈도우 | **WiFi Analyzer** (Matt Hafner, MS 스토어) | 채널·신호 분석. Pro(앱 내 구매): 신호음, 필터, 연결 등 [33][34] | 무료 + Pro | 예전 리뷰 4.5 (203개, 오래된 수치) [35] | 현재 평점은 확인 못 함 (스토어 페이지 내용이 안 읽힘) |
| 윈도우·맥 | **inSSIDer** (지금은 Oscium 소유) | 주변 망 시각화, 채널 혼잡, 설정 문제를 쉬운 말로 안내 [36] | 무료(계정 필요) / MetaGeek Plus 연 $200 | — | 무료인데 **계정 가입 필수** |
| 윈도우 | **Acrylic Wi-Fi** | 2.4/5/6GHz, Wi-Fi 7, 신호·간섭·채널 혼잡, 보고서 [37] | 무료판 + Basic/Advanced 유료 | — | 전문가용, 기능 구분이 헷갈림 |

공통점: 맥·윈도우 앱은 모두 **"그래프 보여주고 판단은 사용자에게"**. 우리의 "0~100점 + 이유 + 1위가 왜 나은지"는 데스크톱에도 없습니다.

## 4. 코드 함께 쓰기 (Kotlin Multiplatform + Compose Multiplatform)

**배경 지식**
- **KMP(코틀린 멀티플랫폼)**: 코틀린 코드 하나를 안드로이드·iOS·데스크톱에서 같이 쓰는 기술. 2023년 11월 Kotlin 1.9.20에서 **정식(Stable)** [38].
- **CMP(컴포즈 멀티플랫폼)**: 우리가 쓰는 Jetpack Compose 화면을 다른 기기에서도 쓰는 기술. **iOS는 2025년 5월 v1.8.0에서 정식** [39], 데스크톱(JVM, 윈도우·맥)도 정식 [40]. 지금 정식 최신은 1.12.2(2026-10), 1.13은 출시 후보 단계 [41].

**우리 코드가 얼마나 재사용되나**

| 부분 | 재사용 | 이유 / 할 일 |
|---|---|---|
| `core-scoring` (점수 계산) | **높음** | 이미 "안드로이드에 의존하면 안 된다"는 순수 코틀린 모듈(`kotlin.jvm`). android.* 사용 없음. 데스크톱(JVM)은 **그대로** 쓸 수 있음. iOS까지 가려면 KMP 모듈로 바꾸고, `java.util.Locale`을 쓰는 숫자 포맷 1곳(`"%.2f".format(java.util.Locale.ROOT, …)`)만 바꾸면 됨 (직접 코드 확인) |
| Compose 화면 | **보통~높음** | CMP가 Material 3 지원. 단, 안드로이드 전용(권한 요청, 알림, 빠른 설정 타일, 와이파이 패널 열기)은 기기별로 다시 (일반 지식, 미확인) |
| `data-history` (Room 2.8.5, 기록 저장) | **보통** | Room은 KMP에서 안드로이드·iOS·JVM 데스크톱 지원. 단, 다른 기기용 DAO 함수는 전부 `suspend`여야 하고, 안드로이드 전용 기능 일부(미리 만든 DB, 자동 닫기 등) 없음. 지금 공식 문서는 새 이름 `androidx.room3`(3.1 알파) 기준 [42] |
| 와이파이 스캔 | **기기마다 새로** | `expect/actual`로 "스캔 결과 → 우리 데이터 모양" 변환만 기기별 작성 |
| Pretendard 글꼴 | 높음 | 글꼴 파일(.otf)을 CMP 리소스로 옮기면 됨. 라이선스는 SIL OFL이라 다른 기기도 OK (일반 지식, 미확인) |

**기기별 스캔 코드 만드는 법**
- **윈도우 (JVM)**: JNA로 `wlanapi.dll` 호출. JNA에 `WlanApi` 매핑이 있지만 **열기·인터페이스 목록·조회만** 있고 `WlanGetNetworkBssList`·`WlanScan`은 없어 **직접 몇 줄 추가**해야 함 [43].
- **맥**: ① Kotlin/Native는 `platform.CoreWLAN` 바인딩을 기본 제공 [44] → 네이티브 앱, 또는 ② JVM 앱 + 작은 Swift 도우미. CMP 데스크톱은 JVM이라 ②가 현실적 (일반 지식, 미확인).
- **iOS**: `platform.NetworkExtension`으로 `fetchCurrent`만 호출 [45]. 주변 목록은 불가.

**실제 사례**: 코틀린 공식 사례 목록에 Compose Multiplatform으로 **화면까지 공유**하는 회사로 Sony, Wrike, Bitkey(Block), PhonePe 등이, 로직만 공유하는 회사로 Duolingo, Netflix, Google Docs, Cash App, McDonald's 등이 있음 [46].

**한계 (알아둘 점)**
- **데스크톱 포장**: CMP는 `jpackage`로 .msi/.exe(윈도우), .dmg/.pkg(맥)를 만듦. **다른 OS용 파일은 못 만듦** — 윈도우 설치 파일은 윈도우에서, 맥은 맥에서 빌드해야 함 [47].
- **맥 서명·공증**: 요즘 macOS는 서명 안 된 앱을 안 열어 줌 → 애플 개발자 프로그램(연 99달러) 필요 [47][48]. 맥 앱스토어용 설정(`appStore = true`)도 지원 [47].
- **앱 크기**: JVM 데스크톱 앱은 자바 실행 환경을 같이 넣음. `jlink`로 필요한 부분만 넣을 수 있음 [47]. 그래도 보통 수십 MB 이상 (일반 지식, 미확인).
- **Swift와 섞기**: iOS·맥 전용 API를 쓰려면 Swift/Objective-C 지식이 조금 필요. KMP→Swift 연결은 Objective-C를 거침 (일반 지식, 미확인).

## 5. 추천

### 기기별 판정

| 기능 | 안드로이드(지금) | 윈도우 | 맥 | 아이폰 |
|---|---|---|---|---|
| (a) 주변 목록 찾기 | 가능 | **가능** (정확한 위치 허락 필요) | **가능** (위치 허락 필요, 창 있는 앱으로) | **어려움** (특별 권한, 거의 거절) |
| (b) 현재 연결 와이파이 점수 | 가능 | 가능 | 가능 | **일부만** (이름·보안만 앎. 신호·채널 없음 → 보안·속도·응답·안정성으로만 점수) |
| (c) 속도 측정 | 가능 | 가능 | 가능 | 가능 (보통 앱처럼 인터넷 연결만 쓰면 됨, 일반 지식, 미확인) |
| (d) 스토어 출시 | 가능 | **가능, 무료 등록** [26] | **일부만** (연 99달러, 샌드박스·위치 권한 설명 필요) [17][48] | **일부만** (연 99달러. 줄인 기능이라 "앱이 하는 일이 적다"는 심사 위험, 일반 지식, 미확인) |

### 추천 순서

1. **윈도우 먼저** — 스캔 정보가 안드로이드와 가장 비슷(dBm 신호·주파수·IE)해서 점수가 **그대로** 나옴. JVM이라 `core-scoring`을 **고치지 않고** 붙일 수 있음. 스토어 등록 무료. 노트북 사용자는 카페·도서관에서 "어디 붙을지" 고민이 많음.
2. **맥 두 번째** — 스캔 가능하고 화면 코드도 윈도우와 공유(같은 CMP 데스크톱). 다만 서명·공증·샌드박스·99달러 같은 준비가 더 많고, 위치 권한 관련 버그 보고가 있음.
3. **아이폰은 마지막, 작게** — 핵심 기능(주변 비교)이 불가능해서 "베스티파이"라고 부르기 어려움. 아래처럼 줄인 버전만 고려.

### 아이폰 "줄인 버전" 아이디어 (주변 스캔 없이)

- **"지금 와이파이 건강 점수"**: 연결된 와이파이 이름·보안 방식(`fetchCurrent`) + 우리가 재는 속도·응답 시간·흔들림·끊김으로 0~100점과 이유. 신호·채널 항목은 "아이폰에서는 알 수 없음"이라고 솔직히 표시.
- **와이파이 vs 모바일 데이터 비교**: "지금 와이파이보다 데이터가 빠름 → 와이파이 끄기 추천".
- **장소별 기록**: 와이파이 이름+공유기 주소(BSSID)로 "이 카페 지난번엔 몇 점이었나" 보여 주기(자리 지문 대신).
- **사용 안내**: 더 나은 와이파이를 찾으려면 아이폰 설정 화면에서 직접 고르도록 안내.
- 위 모두 위치 권한이 필요하므로 "위치를 저장하지 않는다"는 설명 문구가 꼭 필요 [7][9].

## 6. 출처

1. TN3111: iOS Wi-Fi API overview — https://developer.apple.com/documentation/technotes/tn3111-ios-wifi-api-overview
2. Hotspot Helper (NetworkExtension) — https://developer.apple.com/documentation/networkextension/hotspot-helper , https://developer.apple.com/documentation/networkextension/nehotspothelper
3. 애플 포럼 "Hotspot Helper Request" (DTS 답변) — https://developer.apple.com/forums/thread/772820
4. NEHotspotManager (iOS 26+) — https://developer.apple.com/documentation/networkextension/nehotspotmanager
5. NEHotspotNetwork.signalStrength — https://developer.apple.com/documentation/networkextension/nehotspotnetwork/signalstrength
6. 애플 포럼 "NEHotspotHelper entitlement: Wifi Signal Strength" — https://developer.apple.com/forums/thread/751316
7. NEHotspotNetwork.fetchCurrent — https://developer.apple.com/documentation/networkextension/nehotspotnetwork/fetchcurrent(completionhandler:)
8. Access Wi-Fi Information 권한 — https://developer.apple.com/documentation/bundleresources/entitlements/com.apple.developer.networking.wifi-info
9. CNCopyCurrentNetworkInfo — https://developer.apple.com/documentation/systemconfiguration/cncopycurrentnetworkinfo
10. Wi-Fi Aware 프레임워크 — https://developer.apple.com/documentation/wifiaware
11. CoreWLAN — https://developer.apple.com/documentation/corewlan , https://developer.apple.com/documentation/corewlan/cwinterface
12. scanForNetworks(withSSID:) — https://developer.apple.com/documentation/corewlan/cwinterface/scanfornetworks(withssid:)
13. CWNetwork — https://developer.apple.com/documentation/corewlan/cwnetwork
14. 애플 포럼 "macOS get SSID changes?" — https://developer.apple.com/forums/thread/732431
15. WiFi Explorer 자주 묻는 질문 — https://docs.intuitibits.com/wifiexplorer/frequently-asked-questions
16. 애플 포럼 Sequoia 15.1 SSID 빈 값 — https://developer.apple.com/forums/thread/769950 , Sonoma 목록 비는 문제 https://developer.apple.com/forums/thread/747952
17. App Review 지침 (2.4.5 샌드박스) — https://developer.apple.com/app-store/review/guidelines/
18. 위치 권한(macOS 샌드박스) — https://developer.apple.com/documentation/bundleresources/entitlements/com.apple.security.personal-information.location
19. 바깥 연결 권한 — https://developer.apple.com/documentation/bundleresources/entitlements/com.apple.security.network.client
20. 애플 포럼 "airport -z no longer functions in 14.4" — https://developer.apple.com/forums/thread/748397
21. airport 대체 관련 검색 결과(wdutil sudo 보고) — https://developer.apple.com/forums/thread/749405 (검색 요약으로만 확인)
22. WlanGetNetworkBssList — https://learn.microsoft.com/en-us/windows/win32/api/wlanapi/nf-wlanapi-wlangetnetworkbsslist
23. WLAN_BSS_ENTRY — https://learn.microsoft.com/en-us/windows/win32/api/wlanapi/ns-wlanapi-wlan_bss_entry
24. WiFiAdapter.RequestAccessAsync — https://learn.microsoft.com/en-us/uwp/api/windows.devices.wifi.wifiadapter.requestaccessasync
25. 와이파이·위치 API 동작 변경 — https://learn.microsoft.com/en-us/windows/win32/nativewifi/wi-fi-access-location-changes
26. MS 스토어 개인 개발자 무료 등록 (2025-09-10) — https://blogs.windows.com/windowsdeveloper/2025/09/10/free-developer-registration-for-individual-developers-on-microsoft-store/
27. AirPort Utility 앱스토어 — https://apps.apple.com/us/app/airport-utility/id427276530
28. AirPort Utility 스캐너 켜는 법 — https://help.ncf.ca/WiFi_Analyzer_for_iOS , https://airheads.hpe.com/blogs/gstefanick1/2020/10/20/apple-ios-8-wifi-scanning-returns (검색 요약으로 확인)
29. 앱스토어 정보(애플 검색 API, 2026-11-30): Network Analyzer https://apps.apple.com/us/app/network-analyzer-wifi-scan/id562315041 , WiFiman https://apps.apple.com/us/app/ubiquiti-wifiman/id1385561119 , Speedtest https://apps.apple.com/us/app/speedtest-by-ookla/id300704847 , WiFi Explorer https://apps.apple.com/us/app/wifi-explorer-scanner/id494803304
30. NetSpot iOS — https://apps.apple.com/us/app/netspot-wifi-analyzer/id1490247223
31. NetSpot 공식 — https://www.netspotapp.com/
32. 무선 진단 사용법 — https://support.apple.com/guide/mac-help/use-wireless-diagnostics-mchlf4de377f/mac
33. WiFi Analyzer (MS 스토어) — https://apps.microsoft.com/detail/9nblggh33n0n
34. WiFi Analyzer 제작자·변경 내역 — https://filehorse.com/download-wifi-analyzer , https://www.softpedia.com/progChangelog/WiFi-Analyzer-Changelog-253384.html (검색 요약으로 확인)
35. Network World 리뷰 — https://www.networkworld.com/article/3066872/windows-10-based-wi-fi-analyzers-no-frills-low-cost.html (검색 요약으로 확인)
36. inSSIDer (Oscium) — https://www.oscium.com/products/inssider/
37. Acrylic Wi-Fi — https://www.acrylicwifi.com/en/wlan-wifi-wireless-network-software-tools/wlan-scanner-acrylic-wifi-free/
38. Kotlin 1.9.20 / KMP Stable — https://blog.jetbrains.com/kotlin/2023/11/kotlin-multiplatform-stable/ (검색 요약으로 확인)
39. Compose Multiplatform v1.8.0 (2025-05-06) — https://github.com/JetBrains/compose-multiplatform/releases/tag/v1.8.0 , 발표 글 https://blog.jetbrains.com/kotlin/2025/05/compose-multiplatform-1-8-0-released-compose-multiplatform-for-ios-is-stable-and-production-ready/ (발표 글은 접속 차단, 검색 요약으로 확인)
40. 지원 플랫폼 안정성 표 — https://kotlinlang.org/docs/multiplatform/supported-platforms.html
41. CMP 릴리스 목록 — https://github.com/JetBrains/compose-multiplatform/releases
42. Room KMP — https://developer.android.com/kotlin/multiplatform/room
43. JNA WlanApi.java — https://github.com/java-native-access/jna/blob/master/contrib/platform/src/com/sun/jna/platform/win32/WlanApi.java
44. Kotlin/Native CoreWLAN 바인딩 — https://github.com/JetBrains/kotlin/blob/master/kotlin-native/platformLibs/src/platform/osx/CoreWLAN.def
45. Kotlin/Native NetworkExtension 바인딩 — https://github.com/JetBrains/kotlin/blob/master/kotlin-native/platformLibs/src/platform/ios/NetworkExtension.def
46. 코틀린 멀티플랫폼 사례 — https://kotlinlang.org/case-studies/?type=multiplatform
47. CMP 데스크톱 배포(native distribution) — https://kotlinlang.org/docs/multiplatform/compose-native-distribution.html
48. 애플 개발자 프로그램 비용 — https://developer.apple.com/programs/whats-included/

`(일반 지식, 미확인)`으로 쓴 것: 핫스팟 권한을 받는 주체, AirPort Utility만 스캔 가능한 이유, 데스크톱 앱 크기, Swift 연결 방식, Pretendard 라이선스, 안드로이드 전용 화면 기능 목록, 아이폰 심사 위험, 아이폰 속도 측정.
"검색 요약으로 확인"은 검색 결과 요약에서만 본 것이라 원문을 직접 열지 못한 출처입니다.

## 7. 아이폰: 직접 붙어서 재기

2026-11-30 추가 조사. 생각: 아이폰은 주변 목록을 못 보니(2-1), **사용자가 후보 와이파이(이름+비밀번호)를 우리 앱에 적어 두면**, 앱이 `NEHotspotConfigurationManager.shared.apply(_:)`로 **하나씩 붙어 보고** 속도·응답 시간을 재서 순위를 매기면 어떨까?
출처 번호는 앞 장에 이어 [49]부터 이 장 끝에 모았습니다. 앞 장 출처([1], [7])도 같이 씁니다.

### 7-1. 권한·심사

| 질문 | 답 | 근거 |
|---|---|---|
| "Hotspot Configuration" 권한(`com.apple.developer.networking.HotspotConfiguration`) 받기 | **엑스코드에서 켜기만 하면 됨.** 애플 문서: "엑스코드에서 Hotspot Configuration 능력을 켜라". 2-1의 Hotspot Helper처럼 따로 신청하는 절차는 문서에 없음 | [52][50] |
| 애플이 생각하는 용도 | 기술 문서 TN3111: ① 기기(카메라·플러그 등) 자체 와이파이에 **잠깐** 붙기 → `joinOnce = true`, ② 인터넷 회사 앱이 새 공유기에 **계속** 붙게 하기 → `joinOnce = false`. "여러 망을 돌아가며 비교" 용도는 언급 없음 | [1] |
| 심사 거절 사례 | 이 API 때문에 거절됐다는 공개 사례는 **이번에 못 찾음**. 다만 주된 기능이 매번 사용자 허락에 기대므로 "기능이 적다(4.2)"는 지적 위험은 남음 (일반 지식, 미확인) | — |

### 7-2. "연결할까요?" 허락 창

| 질문 | 답 | 근거 |
|---|---|---|
| 매번 뜨나? | 애플 문서: 앱이 **새 설정을 넣거나, 전에 넣은 설정을 바꾸려 할 때마다** 사용자 허락 창이 뜨고, 허락 없이는 못 바꿈 | [50] |
| 건너뛸 방법? | **없음.** 애플 직원(Quinn): "이 API로는 피할 수 없다", "와이파이 설정을 바꾸는 건 **항상** 사용자 허락이 필요하다". 회사 관리 기기(MDM 설정 파일)만 예외이고 일반 앱스토어 앱은 해당 없음 | [56] |
| 한 번 허락하면 그다음엔? | `joinOnce = true`는 설정을 **저장하지 않으므로** 다음 측정 때 같은 와이파이도 다시 물을 가능성이 큼 (문서에서 추론, 미확인). "이미 그 와이파이에 붙어 있으면 안 묻는다"는 답글은 있음(애플 공식 아님). 허락했는데 창이 **두 번** 떴다는 보고도 있음 | [56][59] |
| iOS 26 새 창 | iOS 26부터 붙을 때 "**암호 앱에 이 와이파이를 저장할까요?**" 창이 추가로 뜨고, 비밀번호가 틀려도 뜬다는 보고(2026-07). 애플 직원은 `joinOnce`를 썼는지만 되물음 | [61] |

→ 후보가 5개면 **허락 창을 최소 5번** 눌러야 한다고 보는 게 안전합니다.

### 7-3. `joinOnce = true` 동작

- 애플 문서: 앱이 **화면 앞에 있는 동안만** 붙어 있음. 다음 중 하나면 끊고 설정도 지움: **앱이 뒤로 간 지 15초 넘음**, 기기 잠자기, 앱 종료·충돌·삭제, 앱이나 사용자가 다른 와이파이로 바꿈 [49].
- 끊긴 뒤엔 원래 와이파이로 돌아감: 애플 직원 "앱이 뒤로 가면 기기 망을 버리고 **원래 망에 다시 붙는다**" [56]. 오류 코드에 `applicationIsNotInForeground`도 있어 **앞 화면에서만** 써야 함 [54].
- **알려진 버그**: 다시 붙으면 15초가 지나도 안 끊기는 문제. 애플(Matt Eaton)이 "지금 알려진 문제"라 인정하고 `joinOnce`를 끄고 `removeConfiguration`으로 지우라고 권함. 2024-12에 "iOS 18.x에서도 그대로"라는 답글 [59].
- 반대로 `joinOnce = false`면 iOS가 "설정에서 고른 것처럼" **저장**해 자동 연결 후보가 됨 → 사용자 설정을 어지럽힘. 애플 직원(2026-09, iOS 26): "임시로 붙을 땐 `true`를 쓰라" [60].
- 인터넷 없는 망에서 iOS 26이 **중간에 저장된 다른 망으로 조용히 옮겨 간다**는 보고도 있음 [60].

### 7-4. 붙은 직후 바로 잴 수 있나?

| 질문 | 답 | 근거 |
|---|---|---|
| 완료 콜백 = 연결 성공? | **아님.** 문서: "성공이 기기가 그 망에 붙었다는 뜻은 아니다. 지금 상태는 `fetchCurrent`로 확인하라" | [51] |
| 실패하면 알려 주나? | 애플 직원: 콜백은 요청을 **받아들였는지**만 알려 줌. 이후 실패는 사용자에게 창으로만 뜨고 앱엔 안 옴. "**일정 시간 뒤 포기(타임아웃)** 하는 수밖에 없다". 앱 클립 개발자의 "성공·실패 상관없이 오류가 항상 nil" 보고에 애플 직원이 "문서에 있는 한계"라 답함 | [57][58] |
| `fetchCurrent`로 확인 | 우리 앱이 **직접 넣은 설정으로 붙은 망**이면 위치 권한 없이도 값을 줌(조건 4개 중 하나). "Access Wi-Fi Information" 권한은 필요 | [7] |
| 그래도 불안정 | iOS 18.5에서 `fetchCurrent`가 **약 절반** 실패, 위치 권한을 받으면 나아졌다는 보고. 설정 화면과 앱의 연결 상태가 다르게 보이기도 함 | [64] |
| 걸리는 시간 | 콜백까지 **4~10초 이상** 걸린다는 질문에 애플 직원 "빠르게 할 방법 없음, 진행 상황도 못 받음". 3~5%는 "연결할 수 없음"이 뜨는데 iOS와 그 공유기의 궁합 문제라 함 | [62] |
| 인터넷 준비됐나? | 문서: 붙은 뒤에도 IP 설정 중일 수 있으니 **연결을 기다리는 API**(`URLSession`의 `waitsForConnectivity`, `NWConnection`)를 쓰라 | [51] |
| 와이파이에 인터넷이 없으면? | 그 망이 기본 길이 되면 앱 연결도 실패함. "모바일 데이터를 쓸까요?" 창이 뜰 수 있음. Wi-Fi 지원은 **"연결 지원(Connectivity Assist)"** 으로 바뀌어 설정 › Wi-Fi에 있고(2026-09 안내), 와이파이가 느리면 **모바일 데이터를 섞어 씀** | [65][67][68] |
| 측정이 정말 와이파이로 갔나? | `NWParameters.requiredInterfaceType`(연결에 쓸 통로 지정)과 `NWPathMonitor(requiredInterfaceType:)`(특정 통로 상태 보기)가 있음 → `.wifi`로 고정해야 "데이터로 잰 숫자"가 안 섞임 (사용법은 일반 지식, 미확인) | [69] |
| 로그인 필요한 와이파이(캡티브) | 로그인 창이 뜨고, 사용자가 취소하면 **iOS가 그 망을 떠남** | [65][66] |

### 7-5. 이미 설정에 저장된 와이파이 · 비밀번호

- **잠긴(WPA) 와이파이는 비밀번호가 꼭 필요.** `init(ssid:)`는 "**열린** 와이파이용", 잠긴 망은 `init(ssid:passphrase:isWEP:)` [53]. 아이폰에 저장된 비밀번호를 앱이 꺼내 쓰는 길은 문서에 없음 (일반 지식, 미확인).
- 이미 붙어 있는 망에 다시 `apply`하면 `alreadyAssociated`(13번, "이미 연결됨") 오류 사례 → 보통 "성공"으로 처리 [54][70].
- 사용자가 저장해 둔(지금은 안 붙은) 망을 같은 이름으로 넣으면 어떻게 되는지는 **공식 설명을 못 찾음** (미확인). MDM·통신사 설정에 같은 이름이 있으면 **추가 안 됨**은 문서에 있음 [51].
- `removeConfiguration`은 **우리 앱이 넣은 것만** 지움. 사용자나 다른 앱이 넣은 건 못 지움. 앱을 지우면 앱이 넣은 설정도 다 지워짐 [50].
- `getConfiguredSSIDs`는 "설정 안의 이름 목록"을 준다고만 문서에 있음. 우리 앱이 넣은 것만 보인다는 건 (일반 지식, 미확인) [55].
- iOS 18.5에서 사용자가 거절하지 않았는데 `userDenied`가 가끔 남 → 애플 직원 "버그로 신고할 만하다" [63].

### 7-6. 실제로 이렇게 쓰는 앱

| 종류 | 예 | 근거 |
|---|---|---|
| 기기 설정 앱 (카메라·IoT) | 애플이 권하는 정식 용도. 포럼에 IoT 기기·카메라 앱 사례가 많음. iOS 18부터는 **AccessorySetupKit**를 더 권함 | [1][64][65][67] |
| QR로 와이파이 붙기 | **WiFi QR Connect** (4.5점, 229개): QR을 찍으면 앱이 자동으로 연결 시도. 애플 직원도 "QR 읽기 → 직접 해석 → `NEHotspotConfigurationManager`로 붙기"가 정석이라 답함 | [71][72] |
| 플러그인 | Flutter `wifi_iot`, React Native `react-native-wifi-reborn`이 이 API를 감쌈. `wifi_iot`엔 iOS 17.4에서 허락 창이 안 뜨고 실패한다는 이슈가 열려 있음 | [73][74] |
| **여러 망을 차례로 붙어 비교하는 앱** | 이번 조사에서 **못 찾음** | — |

### 7-7. 판정: **일부만 가능** (실험 기능 수준)

기술적으론 됩니다. 하지만 "쉽고 자동인 비교"는 안 됩니다.

**한계 목록**
1. **망마다 허락 창** (+iOS 26은 "암호 저장?" 창까지). 건너뛸 방법 없음 [50][56][61].
2. **비밀번호를 사용자가 알아야 함.** 아이폰에 저장된 비밀번호는 못 씀 [53].
3. **망 하나에 오래 걸림.** 붙기 4~10초+ [62] + IP 준비 대기 [51] + 측정 약 10초 = 대략 **20~30초/개** (추정, 미확인).
4. **재는 동안 앱을 벗어나면 안 됨.** 15초 넘게 뒤로 가거나 화면이 꺼지면 끊김 [49].
5. **사용자의 지금 연결이 끊김.** 끝나면 원래 망으로 돌아가지만 버그로 안 돌아갈 수 있음 [56][59].
6. **결과 확인을 직접 해야 함.** 콜백을 못 믿어 `fetchCurrent` + 타임아웃 필요 [57][64].
7. **로그인 필요한 와이파이(카페·공항)** 는 로그인 창 때문에 자동 측정이 사실상 어려움 [65].
8. **대역·공유기 못 고름.** 설정 항목은 이름(또는 이름 앞부분 `ssidPrefix`)·비밀번호·숨김 여부 정도이고 **BSSID·2.4/5GHz 선택 항목이 없음** [53]. `ssidPrefix`는 "이름이 ○○로 시작하는 망"이라 같은 이름의 2.4/5GHz를 못 가름 [65]. 신호 세기도 여전히 못 받음(2-1).
9. **모바일 데이터 섞임.** 와이파이 통로로 고정해야 공정한 비교 [68][69].

**현실적인 아이폰 화면 흐름 (안)**
1. **후보 등록**: QR 찍기(카페 벽 QR) 또는 이름+비밀번호 입력. "주변 목록은 아이폰이 막아서 못 보여 드려요" 안내.
2. **"하나씩 재기" 시작 전 설명**: "와이파이마다 '연결할까요?'가 떠요. 끝날 때까지 앱을 켜 두세요."
3. 망마다: 허락 → 붙었는지 확인(`fetchCurrent`, 20초 넘으면 "실패") → 와이파이로만 속도·응답 재기 → 다음 망.
4. **결과**: 0~100점 순위(신호·채널 없이 속도·응답·흔들림·보안으로) + "1위 와이파이로 붙기" 버튼(이때만 `joinOnce = false`로 저장할지 묻기).
5. 끝나면 우리 앱이 넣은 임시 설정을 `removeConfiguration`으로 정리.

→ 5장의 "줄인 버전"(지금 와이파이 건강 점수)에 **덤으로 붙이는 "직접 비교" 기능** 정도가 맞습니다. 이것만으로 앱의 중심을 삼기엔 불편이 큽니다.

### 7장 출처

49. NEHotspotConfiguration.joinOnce — https://developer.apple.com/documentation/networkextension/nehotspotconfiguration/joinonce
50. NEHotspotConfigurationManager — https://developer.apple.com/documentation/networkextension/nehotspotconfigurationmanager
51. apply(_:completionHandler:) — https://developer.apple.com/documentation/networkextension/nehotspotconfigurationmanager/apply(_:completionhandler:)
52. Hotspot Configuration 권한 — https://developer.apple.com/documentation/bundleresources/entitlements/com.apple.developer.networking.hotspotconfiguration
53. NEHotspotConfiguration (만드는 방법·설정 항목) — https://developer.apple.com/documentation/networkextension/nehotspotconfiguration
54. NEHotspotConfigurationError (오류 코드 목록) — https://developer.apple.com/documentation/networkextension/nehotspotconfigurationerror
55. getConfiguredSSIDs — https://developer.apple.com/documentation/networkextension/nehotspotconfigurationmanager/getconfiguredssids(completionhandler:)
56. 애플 포럼 "Programmatically Connecting to WiFi in iOS" (Quinn) — https://developer.apple.com/forums/thread/111307
57. 애플 포럼 "apply method error always return Success" (Quinn) — https://developer.apple.com/forums/thread/765186
58. 애플 포럼 앱 클립 연결 확인 (Quinn, 2025-02) — https://developer.apple.com/forums/thread/774823
59. 애플 포럼 "joinOnce Problems" (Matt Eaton 2022, iOS 18.x 답글 2024-12) — https://developer.apple.com/forums/thread/700612
60. 애플 포럼 iOS 26 망 이탈 (Quinn, 2026-09) — https://developer.apple.com/forums/thread/848895
61. 애플 포럼 iOS 26 "암호 저장" 창 (2026-07) — https://developer.apple.com/forums/thread/837056
62. 애플 포럼 "apply some questions" 4~10초 (Quinn) — https://developer.apple.com/forums/thread/765557
63. 애플 포럼 userDenied 버그 iOS 18.5 (Quinn) — https://developer.apple.com/forums/thread/786689
64. 애플 포럼 "NEHotspotNetwork headaches" iOS 18.5 — https://developer.apple.com/forums/thread/789321
65. 애플 포럼 "Working with a Wi-Fi Accessory" (Quinn, 2025-11 수정) — https://developer.apple.com/forums/thread/734344
66. 애플 포럼 "The iOS Wi-Fi Lifecycle" (Quinn) — https://developer.apple.com/forums/thread/734361
67. 애플 포럼 "Use mobile data" 창 — https://developer.apple.com/forums/thread/724445
68. 연결 지원(Connectivity Assist) 안내 (2026-09-14) — https://support.apple.com/en-us/102228
69. NWPathMonitor — https://developer.apple.com/documentation/network/nwpathmonitor , NWParameters.requiredInterfaceType — https://developer.apple.com/documentation/network/nwparameters/requiredinterfacetype
70. 애플 포럼 "NEHotspotConfigurationErrorDomain 13" — https://developer.apple.com/forums/thread/693241
71. 애플 포럼 "Join Wi-Fi Network from QR Code" (Quinn) — https://developer.apple.com/forums/thread/97060
72. WiFi QR Connect 앱스토어 — https://apps.apple.com/us/app/id1577760901
73. WiFiFlutter(wifi_iot) 이슈 #375 iOS 17.4 — https://github.com/flutternetwork/WiFiFlutter/issues/375
74. react-native-wifi-reborn — https://www.npmjs.com/package/react-native-wifi-reborn (검색 요약으로 확인)

`(일반 지식, 미확인)`으로 쓴 것: 심사 위험, 같은 망 재허락 여부, 저장된 비밀번호 사용 불가, 저장된 망에 덮어쓸 때 동작, `getConfiguredSSIDs` 범위, 망당 걸리는 시간 추정, `requiredInterfaceType` 사용법.
