# 베스티파이 (BestiFi)

**지금 앉은 자리에서 제일 좋고 안 끊기는 와이파이를 골라 주는 안드로이드 앱.**

카페, 공항, 지하철처럼 와이파이가 여러 개 잡히는 곳에서, 신호 세기만 나열하는 대신
신호·대역·채널 혼잡도·보안·끊김을 합쳐 0~100점으로 순위를 매기고, 왜 그 점수인지 쉬운 말로 설명합니다.
위치는 읽지도, 저장하지도 않습니다.

An Android app that picks the best, steadiest Wi-Fi for the seat you are in, and explains every
score in plain words. No location, ads, accounts or tracking.

> 프로젝트 진행 상황은 [docs/STATUS.md](docs/STATUS.md), 결정 기록은 [docs/DECISIONS.md](docs/DECISIONS.md)에 있어요.

- Kotlin, Jetpack Compose (Material 3), minSdk 26 (Android 8.0), targetSdk 37
- 한국어(기본), English
- 온디바이스 전용: 서버, 계정, 광고, 추적 없음
- License: GPL-3.0-or-later (글꼴 Pretendard는 SIL Open Font License 1.1, `third_party/pretendard/LICENSE.txt`)

## 설치 / Install

- **깃허브 출시**: [최신 출시](https://github.com/Farerworks/wifi-best/releases/latest)에서 `bestifi-x.y.z.apk`를 받아 설치하세요. 안드로이드 8.0 이상.
  서명: Farerworks Studio, SHA-256 `d1:01:68:99:2e:d5:f4:b5:4a:c1:b9:6b:12:79:61:d1:4a:7f:36:70:23:de:3e:9c:49:a6:31:c5:0c:02:af:7b`
- **Obtainium으로 자동 업데이트**: [Obtainium](https://github.com/ImranR98/Obtainium)을 설치한 뒤 앱에서 추가(+)를 누르고
  `https://github.com/Farerworks/wifi-best`를 붙여 넣으세요. 새 버전이 나오면 알려 주고 바로 설치해 줍니다.
  폰에 Obtainium이 있으면 이 주소를 눌러도 됩니다: `obtainium://add/https://github.com/Farerworks/wifi-best`
- **F-Droid**: 신청 준비 중입니다.

Download the APK from the [latest release](https://github.com/Farerworks/wifi-best/releases/latest), or add
`https://github.com/Farerworks/wifi-best` to [Obtainium](https://github.com/ImranR98/Obtainium) to get updates automatically.

## 스크린샷 / Screenshots

예시 데이터(가상의 카페)로 그린 화면입니다. `./gradlew :app:recordRoborazziDebug`로 다시 만들 수 있습니다.

| 목록 | 다크 모드·스캔 대기 | 상세 | 연결된 와이파이 |
|---|---|---|---|
| ![](docs/screenshots/1_list.png) | ![](docs/screenshots/2_list_dark_cooldown.png) | ![](docs/screenshots/3_detail_best.png) | ![](docs/screenshots/4_detail_connected.png) |

## 디자인 / Design

연한 회색(다크 모드에서는 검은) 바탕에 둥근 카드, 색은 코발트 파랑 하나와 점수 색(초록·주황·빨강)만 씁니다.
맨 위 카드가 "지금 이 자리 베스트"를 점수 링과 한 줄 평가로 먼저 보여주고, 자세한 계산은 "자세히" 안에 접어 둡니다.
디자인 원칙과 이유는 [docs/design/DIRECTION.md](docs/design/DIRECTION.md)에 있습니다. 색과 구성 요소는 이 앱이 직접 정의했습니다(`app/.../ui/theme/Theme.kt`, `ui/Components.kt`).
글꼴은 [Pretendard](https://github.com/orioncactus/pretendard)(OFL-1.1)입니다.

## 스코어링 알고리즘 / How the score works

각 AP(공유기)를 따로 채점한 뒤 같은 이름(SSID)끼리 묶습니다.

```
score = 0.45 × 신호 + 0.25 × 대역 + 0.20 × 채널 혼잡도 + 0.10 × 보안
```

| 항목 | 계산 |
|---|---|
| 신호 (RSSI) | −40 dBm = 100, −85 dBm = 0, 그 사이는 직선, 범위 밖은 잘라냄 |
| 대역 | 6 GHz = 100, 5 GHz = 85, 2.4 GHz = 50 |
| 채널 혼잡도 | `100 − 12 × 간섭 합계` (0 미만은 0). 같은 채널 AP는 1로 셈. 2.4 GHz에서는 한 칸 옆 0.5, 두 칸 옆 0.25 (그래서 1/6/11번 채널끼리는 간섭 없음). 5·6 GHz는 같은 채널만 셈. 같은 SSID의 AP는 빼고 셈 |
| 보안 | WPA3 = 100, WPA2/WPA3 혼합 = 90, WPA2(개인·기업) = 80, OWE(암호화된 공개망) = 70, 알 수 없음 = 60, 공개망 = 40, WEP·WPA1 = 20 |

### 연결 안정성 / Stability

순간 속도가 빨라도 자주 끊기면 좋은 연결이 아닙니다. 앱이 켜져 있는 동안 **연결된 와이파이**를 지켜봅니다.

- 1초마다 신호 세기(스캔이 아니라 연결 정보라서 스캔 제한과 무관), 2초마다 공유기(기본 게이트웨이)에 작은 TCP 연결을 보내 응답 시간과 무응답을 잽니다. 외부 서버로는 보내지 않습니다.
- 와이파이가 끊겼다가 같은 이름으로 다시 붙으면 끊김 1번으로 셉니다. 다른 와이파이로 옮기면 기록을 새로 시작합니다.
- 최근 5분, 30초 이상 지켜본 뒤 안정성 점수(0~100)를 냅니다: `100 − 끊김×15(최대 45) − 무응답 1%당 3(최대 60) − 응답 흔들림 20ms 초과분×0.5(최대 25) − 신호 표준편차 4dB 초과분×3(최대 20)`.
- 안정성을 아는 와이파이는 `0.35 신호 + 0.20 대역 + 0.15 혼잡도 + 0.10 보안 + 0.20 안정성`으로 채점합니다. 나머지는 위의 기본 공식 그대로입니다.
- 확인 연결에 응답하지 않는 공유기는 무응답으로 치지 않고 신호와 끊김만 셉니다.

- **같은 SSID 병합**: 같은 이름의 AP(메시, 듀얼밴드 공유기)는 한 줄로 보이고 "AP n개"로 표시합니다.
  표시하는 신호는 가장 센 AP의 값이고, 점수는 그중 **가장 점수가 높은 AP**의 값입니다.
  가장 센 AP로 채점하면 2.4 GHz 쪽이 더 세게 잡히는 듀얼밴드 공유기가 손해를 보기 때문입니다.
- **숨김 네트워크**는 "(숨김 네트워크)"로 표시하고 서로 묶지 않습니다.
- **감점 사유**: 신호 약함(−70 dBm 이하), 2.4 GHz 대역, 채널 혼잡(혼잡도 70점 미만), 암호화 없음, 구형 암호화.
  잃은 점수가 큰 순서로 보여줍니다.
- 연결된 네트워크가 1위가 아니면 "더 나은 후보 있음"을 표시합니다.

가중치와 상수는 `core-scoring/.../ScoringWeights.kt` 한곳에 있습니다.

### 나쁜 연결 알아채기 / Bad connections

- **인터넷 확인**: 안드로이드가 새 네트워크마다 하는 인터넷 확인 결과를 씁니다. 인터넷이 안 되는 와이파이는 10점으로 묶이고, 로그인 페이지가 필요한 와이파이는 15점을 잃습니다.
- **경고**: 연결된 와이파이가 인터넷이 안 되거나, 로그인이 필요하거나, 안정성이 60점 아래면 맨 위에 경고 카드를 띄웁니다.
- **모바일 데이터와 비교**: 사용자가 누르면 같은 파일(최대 5MB, 4초)을 와이파이와 모바일 데이터로 각각 받아 비교합니다. 1.5배 이상 빠른 쪽을 권합니다. 데이터가 더 빠르면 그 와이파이의 자동 연결을 끄는 방법을 안내합니다(앱이 대신 끌 수는 없습니다).
- **서울시 와이파이 팁**: `SEOUL`과 `SEOUL_Secure`가 함께 잡히면, 한 번만 로그인하면 이후 자동 연결되는 `SEOUL_Secure`를 권합니다.

### 앱을 닫아도 알려주기 (선택) / Background alerts (opt-in)

- 기본은 꺼져 있고, 화면 맨 아래 스위치로 켭니다.
- 와이파이에 연결될 때(약 20초 뒤)와 15분마다, 폰이 이미 가지고 있는 와이파이 목록으로 확인합니다. 목록이 10분보다 오래됐을 때만 다시 스캔합니다(백그라운드는 안드로이드가 30분에 한 번 정도만 허용).
- 지금 와이파이보다 10점 이상 좋은 와이파이가 있거나, 지금 와이파이에 인터넷이 안 되거나 로그인이 필요하면 알림을 보냅니다. 같은 알림은 1시간 안에 다시 보내지 않고, 앱이 화면에 떠 있을 때는 보내지 않습니다.
- 안드로이드 10부터는 앱이 닫혀 있을 때 와이파이 정보를 보려면 위치 권한을 **"항상 허용"**으로 받아야 합니다. 그래서 이 기능을 켤 때만 그 권한을 묻습니다. 위치는 읽거나 저장하지 않습니다.
- 백그라운드에서는 연결 안정성을 재지 않습니다(앱을 열었을 때만).

### 자리 기억하기 / Seat memory

- GPS 대신 **주변 공유기 신호 조합(지문)**으로 장소와 자리를 알아봅니다. 가장 센 공유기 12개와 신호 세기를 저장합니다.
- 공유기의 40% 이상이 겹치면 같은 장소, 신호 차이가 평균 8dB 이하면 비슷한 자리로 봅니다. 신호 값이 원래 몇 dB씩 흔들리기 때문에 테이블 단위가 아니라 몇 미터 단위 구역을 구분합니다.
- 앱을 내리거나 다른 와이파이로 옮길 때 연결된 와이파이의 안정성을 자리 지문과 함께 저장합니다(같은 와이파이는 10분에 한 번까지). 속도 측정에도 지문을 함께 저장합니다.
- 30일 안에 같은 장소에 다시 오면 목록에 "지난번 비슷한 자리 · 85 Mbps · 끊김 없음 · 3일 전"처럼 보여주고, 비슷한 자리에서 잰 안정성은 지금 연결하지 않은 와이파이의 점수에도 반영합니다("지난번 끊김"처럼 표시).

- 자리에 "창가"처럼 이름을 붙이면, 그 근처에서 남긴 기록에 이름이 함께 보입니다.
- 빠른 설정 패널에 버튼을 추가하면 앱을 열지 않고 "지금 68점 · 1위 81점"처럼 마지막 결과를 볼 수 있습니다.

### 공유기 점검 / Router check

연결된 와이파이의 상세 화면에서, 그 공유기를 관리하는 사람에게 도움이 되는 조언을 보여줍니다.
- **채널**: 2.4GHz는 1/6/11번, 5GHz는 레이더 확인(DFS)이 없는 36~48, 149~161번 중 이웃 간섭이 가장 적은 채널을 찾아, 간섭이 1 이상 줄어들 때만 바꾸라고 권합니다. 같은 이름의 메시 AP는 간섭으로 세지 않습니다.
- **5GHz 쌍둥이**: `iptime`과 `iptime5G`처럼 같은 공유기의 5GHz 네트워크가 보이면 그쪽에 연결하라고 권합니다.
- **거리**: 신호가 −70dBm 이하이면 공유기 위치나 거리를 바꿔 보라고 권합니다.

## 구조 / Modules

```
app/            안드로이드 앱: Compose UI, 와이파이 스캔, 속도 측정
core-scoring/   순수 Kotlin 스코어링 엔진. 안드로이드 의존성 없음 (데스크톱·CLI 재사용 목적)
data-history/   Room으로 측정 기록 저장
docs/           SCAN_THROTTLING.md: 안드로이드 스캔 제한과 대응 방식
```

## 알아둘 제약 / Platform limits

- **스캔 횟수 제한**: 안드로이드 9부터 포그라운드 앱은 2분에 4번만 스캔을 요청할 수 있습니다.
  앱은 남은 횟수와 대기 시간을 보여주고, 제한 중에도 마지막 결과와 그 시각을 계속 보여줍니다.
  자세한 내용은 [docs/SCAN_THROTTLING.md](docs/SCAN_THROTTLING.md).
- **위치 서비스**: 위치가 꺼져 있으면 안드로이드가 스캔 결과를 주지 않습니다.
- **연결**: 일반 앱은 와이파이를 대신 바꿀 수 없습니다. 앱은 시스템 와이파이 화면을 열어 줍니다.
- **같은 SSID 안의 AP 선택**은 폰이 정하며 앱이 바꿀 수 없습니다.

## 개인정보 / Privacy

전문: [docs/privacy.md](docs/privacy.md)

- **위치(GPS) 데이터를 수집하거나 저장하지 않습니다.** 위치 권한은 안드로이드가 와이파이 목록과
  연결된 AP 정보를 그 권한으로 보호하기 때문에만 요청합니다. "항상 허용"은 알림 기능을 켤 때만 묻습니다.
- 측정 기록(SSID, BSSID, 시각, 속도, 응답 시간)은 폰 안의 데이터베이스에만 있습니다.
- 네트워크 요청은 사용자가 "속도 측정"을 누를 때만 일어납니다.

## 속도 측정 / Speed test

- 연결된 와이파이에 묶어서 측정합니다. 와이파이에 인터넷이 없으면 모바일 데이터로 넘어가지 않고 실패로 표시합니다.
- 다운로드: 최대 8초 또는 25 MB. 업로드: 최대 6초 또는 10 MB (무작위 데이터).
- 응답 시간: 작은 HTTPS 요청 5번의 중앙값 (앱은 ICMP ping을 보낼 수 없음). 많이 쓸 때 응답: 다운로드 중에 0.25초마다 같은 요청을 보내 잰 중앙값.
- 기본 측정 서버는 **Cloudflare의 공개 속도 측정 주소**(`speed.cloudflare.com`)입니다.
  주소는 `app/.../measure/SpeedTester.kt`의 `SpeedTestConfig`에서 바꿀 수 있습니다.

## 빌드 / Build

필요한 것: JDK 17 이상, Android SDK (platform `android-37.2`, build-tools).

```bash
./gradlew assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew test               # 단위 테스트
```

`local.properties`에 `sdk.dir`을 지정하거나 `ANDROID_HOME` 환경 변수를 설정하세요.

**정식 서명**: `./gradlew assembleRelease`는 `~/farerworks-signing/wifibest.properties`(또는 환경 변수 `WIFIBEST_SIGNING`이 가리키는 파일)가 있으면 Farerworks Studio 키로 서명합니다. 이 파일과 키는 저장소에 넣지 않습니다. 없으면 서명하지 않은 APK가 나오며, F-Droid는 이 상태에서 직접 빌드하고 서명합니다.

## F-Droid

- 구글 전용 SDK나 비자유 라이브러리를 쓰지 않습니다 (AndroidX, Kotlin, Room만 사용).
- APK의 의존성 메타데이터 블록을 넣지 않도록 설정했습니다 (`dependenciesInfo`).
- 속도 측정이 제3자 서비스(Cloudflare)에 기본으로 연결되므로 F-Droid에서
  `NonFreeNet` 안티피처 표시를 미리 밝혀 둡니다.
- 메타데이터(설명, 스크린샷)는 `fastlane/metadata/android/` 아래에 있습니다 (한국어, 영어).
- F-Droid용 빌드 설정 초안과 신청 순서: [docs/launch/fdroid/](docs/launch/fdroid/)

## License

```
Copyright 2026 Farerworks Studio

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, either version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but WITHOUT ANY
WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
PARTICULAR PURPOSE. See the GNU General Public License for more details.
```

전문은 [LICENSE](LICENSE)를 보세요.

<br>
<p align="center">
  <a href="https://github.com/Farerworks">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/brand/farerworks_dark.svg">
      <img src="docs/brand/farerworks.svg" alt="Farerworks Studio" height="28">
    </picture>
  </a>
  <br>
  <sub>© 2026 Farerworks Studio</sub>
</p>
