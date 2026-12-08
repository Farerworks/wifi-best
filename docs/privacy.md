# 개인정보 처리방침 — 베스트 와이파이

최종 수정일: 2026-12-06 · 만든 곳: Farerworks Studio · 문의: farerworks@gmail.com

베스트 와이파이(이하 "앱")는 주변 와이파이를 점수로 비교해 주는 안드로이드 앱입니다. 앱은 개인정보를 수집하지 않도록 만들었습니다.

## 1. 수집하지 않는 정보
- **위치(GPS)를 읽거나 저장하지 않습니다.**
- 이름, 이메일, 전화번호 같은 개인 식별 정보를 받지 않습니다. 계정과 로그인이 없습니다.
- 광고, 분석 도구, 추적 도구가 없습니다.

## 2. 권한을 쓰는 이유
- **위치 권한(정확한 위치)**: 안드로이드는 주변 와이파이 목록과 연결된 공유기 정보를 위치 권한으로 보호합니다. 앱은 이 목록을 보기 위해서만 권한을 요청하며, 위치 자체는 읽지 않습니다.
- **근처 기기 권한(안드로이드 13 이상)**: 주변 와이파이 목록을 보기 위해 필요합니다.
- **위치 "항상 허용"(선택)**: "앱을 닫아도 알려주기"를 켤 때만 요청합니다. 앱이 닫혀 있을 때 와이파이 목록을 보려면 안드로이드가 이 권한을 요구합니다.
- **알림(선택)**: 위 알림 기능을 켤 때만 요청합니다.
- **인터넷**: 아래 3번의 속도 측정에만 씁니다.

## 3. 외부로 나가는 통신
- **속도 측정**과 **모바일 데이터와 비교**를 사용자가 누를 때만 Cloudflare의 공개 속도 측정 서버(`speed.cloudflare.com`)에서 파일을 내려받고, 무작위 데이터를 올려 보내 속도를 잽니다. **끊김 검사**를 누르면 30초 동안 같은 서버에 내용 없는 아주 작은 요청을 0.5초마다 보내 응답 시간을 잽니다. 좋은 자리 찾기의 **여기 재기**를 누르면 같은 서버에서 최대 5MB를 약 3초 동안 내려받아 속도를 잽니다. 올려 보내는 데이터는 아무 의미 없는 무작위 바이트예요. 이때 Cloudflare는 일반적인 웹 접속처럼 사용자의 IP 주소를 볼 수 있습니다. 앱은 Cloudflare에 다른 정보를 보내지 않습니다.
- **연결 안정성 확인**은 사용자의 공유기(같은 네트워크 안)까지만 작은 연결을 보내며, 인터넷으로 나가지 않습니다.
- 그 밖에 앱이 스스로 외부로 보내는 정보는 없습니다.

## 4. 폰 안에 저장하는 정보
다음 정보는 사용자의 폰 안에만 저장되고, 어디로도 보내지 않습니다.
- 속도 측정 결과(와이파이 이름, 공유기 주소(BSSID), 시각, 속도, 응답 시간)
- 연결 안정성 기록(끊김 횟수, 응답 없음 비율 등)
- 자리 지문(주변 공유기 최대 12개의 주소와 신호 세기)과 사용자가 붙인 자리 이름
- 앱이 비정상 종료됐을 때의 오류 정보(오류 종류와 위치만, 메시지는 저장하지 않음)

**삭제**: 앱의 "앱 정보 → 기록 모두 지우기"로 언제든 모두 지울 수 있습니다. 앱을 지우면 모든 기록도 함께 지워집니다. 앱은 기기 백업에 포함되지 않도록 설정되어 있습니다.

## 5. 문제 신고
"문제 신고하기"를 누르면 사용자의 이메일 앱이 열리고, 앱 버전·안드로이드 버전·폰 기종·점수와 개수 같은 진단 정보가 들어간 메일이 작성됩니다. 와이파이 이름과 주소는 넣지 않습니다. 메일은 사용자가 직접 보낼 때만 전송됩니다.

## 6. 결과 공유
"결과 공유하기"를 누르면 상위 와이파이 이름과 점수가 담긴 글을 사용자가 고른 앱으로 보냅니다. 사용자가 직접 고를 때만 공유됩니다.

## 7. 아동
앱은 연령과 관계없이 개인정보를 수집하지 않습니다.

## 8. 변경
이 방침이 바뀌면 이 페이지와 앱의 업데이트 내역에 알립니다.

---

# Privacy Policy — Wi-Fi Best

Last updated: 2026-12-06 · Made by Farerworks Studio · Contact: farerworks@gmail.com

- **No location is read or stored.** No accounts, no ads, no analytics.
- The location permission (and, on Android 13+, nearby devices) is needed only because Android protects the Wi-Fi list with it. "Allow all the time" and notifications are asked only if you turn on background alerts.
- The app contacts Cloudflare's public speed test server (`speed.cloudflare.com`) only when you start a speed test or a mobile data comparison (it downloads a test file and uploads meaningless random bytes) or a steadiness check (30 seconds of empty requests, one every half second), or tap "Test here" in the seat finder (up to 5 MB downloaded for about 3 seconds); Cloudflare sees your IP address as with any web request. Stability checks only reach your own router.
- Speed tests, stability records, seat fingerprints (up to 12 nearby router addresses and signals), seat names and the last crash (types and stack frames only) are stored on the phone only. "Delete all records" removes them; uninstalling removes everything. The app is excluded from device backups.
- "Report a problem" opens your email app with diagnostics that contain no network names or addresses; nothing is sent unless you send it. "Share result" sends the top networks and scores only to the app you choose.
