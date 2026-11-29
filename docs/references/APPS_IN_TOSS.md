# 앱인토스(Apps in Toss)로 만들기 검토

> 2026-11-29 조사. 참고 자료만 담았고, 결정한 것은 없어요.
> 공식 개발자 문서(developers-apps-in-toss.toss.im)를 기준으로 했어요. 수수료와 정책은 자주 바뀌니까, 실제로 할 때는 콘솔에서 다시 확인해야 해요.

## 한 줄 요약
앱인토스 미니앱으로는 **주변 와이파이를 검색할 수 없어요.** 우리 앱의 핵심인 "와이파이 순위"를 미니앱 안에서는 만들 수 없어요. 대신 일부 기능만 따로 떼어 낸 "작은 버전"은 만들 수 있어요.

---

## 1. 앱인토스가 뭔가요
- 토스 앱 안에서 돌아가는 **미니앱**이에요. 사용자는 앱을 따로 설치하지 않고 토스 안에서 바로 열어요.
- 만드는 방법은 두 가지예요. **웹(WebView)**으로 만들거나, **React Native**로 만들어요.
- 로그인은 **토스 로그인만** 쓸 수 있어요. 돈을 버는 방법은 앱인토스 광고(전면형·보상형·배너)와 인앱 결제예요.
- 사업자가 없는 개인도 출시할 수 있어요. 다만 수익을 정산받으려면 사업자 등록이 필요해요.
- 광고 수익에서는 운영비와 앱인토스 수수료 15%가 빠져요. 0% 행사는 2026년 3월 31일까지였어요.
- 사용 대상은 만 19세 이상이고, 안드로이드 7 이상 또는 iOS 16 이상이에요.

## 2. 우리 기능을 하나씩 대보면

| 우리 기능 | 앱인토스에서 | 이유 |
|---|---|---|
| 주변 와이파이 검색과 순위 | ❌ 불가 | 와이파이 검색 API가 없어요. SSID, 신호 세기(RSSI), 채널도 읽을 수 없어요 |
| 지금 연결된 와이파이 점수 | ❌ 불가 | 알 수 있는 건 "지금 와이파이에 연결돼 있음/아님"뿐이에요 (`getNetworkStatus`) |
| 채널 그래프, 자리 찾기 미터 | ❌ 불가 | 신호 세기를 읽을 수 없어요 |
| 더 좋은 와이파이 알림 (백그라운드) | ❌ 불가 | 백그라운드 실행, 로컬 알림, 위젯 문서가 없어요. 푸시는 우리 서버에서 보내는 방식만 있어요 |
| 속도 측정 (다운로드, 응답 시간) | ✅ 가능 | 웹 기술로 파일을 받아 보면 돼요. 앱인토스 웹 환경에서는 일반 웹 API를 제한 없이 쓸 수 있어요 |
| 와이파이 vs 모바일 데이터 비교 | △ 일부 | 어느 쪽에 연결됐는지는 알 수 있어요. 하지만 두 쪽을 동시에 재는 건 어려워요 |
| 자리(장소) 기억 | ✅ 가능 | 위치 API(`getCurrentLocation`)로 "이 장소에서 잰 속도"를 저장할 수 있어요 |
| 앱 다운로드 링크로 안내 | ❌ 금지 | 정책상 다른 앱 설치를 권하거나 앱 마켓·외부 다운로드로 보내면 안 돼요 |

## 3. 미니앱으로 만들 수 있는 "작은 버전" 아이디어 (참고용)
- **"이 자리 와이파이 속도 재기"**: 버튼 하나로 속도와 응답 시간을 재고, 결과를 점수와 쉬운 말로 보여 줘요. 장소별 기록도 남겨요.
- **"카페 와이파이 지도"**: 사람들이 잰 결과를 장소별로 모아 보여 줘요. 이건 **서버**가 필요하고, 개인정보 처리도 새로 생겨요.
- 둘 다 우리 안드로이드 앱과는 **다른 제품**이 돼요. 코드도 거의 공유되지 않아요 (Kotlin 대신 웹/React).

## 4. 좋은 점과 걸리는 점

**좋은 점**
- 토스 사용자에게 바로 노출돼요. 설치가 필요 없어요.
- **아이폰 사용자도** 쓸 수 있어요. 우리 안드로이드 앱은 아이폰에서 안 돼요.
- 디자인을 토스 디자인 시스템(TDS)으로 맞출 수 있어요. 우리 앱도 이미 토스 느낌이라 잘 어울려요.

**걸리는 점**
- 핵심 기능(와이파이 순위)이 빠져서 "베스트 와이파이"라는 정체성이 약해져요.
- 토스 로그인만 쓸 수 있고, 만 19세 이상만 쓸 수 있어요.
- 미니앱 안에서는 우리 안드로이드 앱이나 F-Droid로 안내할 수 없어요.
- "광고 없음 · 계정 없음 · 추적 없음"이라는 우리 앱의 약속과 결이 달라요. 광고로 돈을 벌고, 토스 계정을 쓰게 돼요.
- 오픈소스로 공개해도 되는지는 문서에서 찾지 못했어요.
- SDK 버전 강제 업데이트 같은 토스 쪽 일정을 따라가야 해요. 예: WebView 미니앱은 2026년 9월 14일까지 SDK 3.x로 올려야 했어요.

## 5. 다른 서비스의 비슷한 사례
- 애플도 비슷한 미니앱 파트너 프로그램을 만들었어요. 수수료는 15%예요 (GeekNews 보도).
- 개인 디자이너가 혼자 앱인토스에 게임을 낸 후기가 있어요. 검토에 2~3일 걸렸다고 해요 (브런치).

## 출처
- 개발자센터: https://developers-apps-in-toss.toss.im
- FAQ: https://developers-apps-in-toss.toss.im/guide/en/faq
- 네트워크 상태 API: https://developers-apps-in-toss.toss.im/documentation/common/network-environment/network
- 위치 권한: https://developers-apps-in-toss.toss.im/documentation/common/permission/location
- 위치 조회: https://developers-apps-in-toss.toss.im/documentation/sdk/domains-api/device/device.getlocation
- 권한 목록: https://developers-apps-in-toss.toss.im/documentation/api-and-sdk-en/sdk/domains-api/permissions
- 스마트 메시지(푸시): https://developers-apps-in-toss.toss.im/documentation/common/growth/smart-message
- 서비스 오픈 정책: https://developers-apps-in-toss.toss.im/guide/undefined.md
- 정산(수수료): https://developers-apps-in-toss.toss.im/settlement/intro.html
- React Native 시작: https://developers-apps-in-toss.toss.im/tutorials/react-native.html
- WebView 시작: https://developers-apps-in-toss.toss.im/tutorials/webview.html
- 개인 출시 후기: https://brunch.co.kr/@yohanux/11
- 애플 미니앱 프로그램: https://news.hada.io/topic?id=24442
