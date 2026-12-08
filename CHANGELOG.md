# 변경 기록 / Changelog

이 문서는 [Keep a Changelog](https://keepachangelog.com/ko/1.1.0/) 방식을 따라요.

## 1.2.0
- 새 속도 측정 화면: 재는 동안 고리가 차오르고 숫자가 실시간으로 올라가요. 응답·받기·보내기가 차례로 채워지고, 중간에 그만둘 수 있어요
- 속도 결과를 쉬운 말로: "4K 영상과 영상통화도 OK예요" 한 줄과 메신저·HD 영상·영상통화·4K·게임 표시, 지난번과 비교, 이 와이파이 기록 중 순위
- 좋은 자리 찾기 새 모양: 큰 막대 5칸과 쉬운 말, "좋아지고 있어요 / 나빠지고 있어요", 지금과 최고를 보여 주는 색 띠, 새 최고에 진동
- 여기 재기: 멈춰 서서 누르면 약 4초 동안 속도를 재고, 잰 자리를 목록으로 모아 가장 빠른 곳을 알려줘요. 이름을 붙이면 자리로 저장돼요

## 1.1.0
- 와이파이와 모바일 데이터 비교: 양쪽의 받기·보내기 속도와 응답을 재서 어느 쪽이 나은지 대결 카드로 보여줘요. 결과는 그림으로 공유할 수 있어요
- 끊김 검사: 30초 동안 연결이 끊기거나 흔들리는지 재고, 통화·게임·영상에 괜찮은지 알려줘요
- 내 연결 정보: 와이파이 세대, 주파수, 신호, 연결 속도, 주소를 보고 공유기 설정 페이지를 바로 열어요
- 도구 탭 새 모양: 맨 위에 지금 연결된 와이파이와 지난 속도
- 비교 중 와이파이 측정이 잠깐 실패해도 "인터넷 안 돼요"라고 잘못 말하지 않고, 다시 재고 원인을 알려줘요
- 숨김 네트워크는 추천하지 않고 목록 끝에 접어 둬요
- 새로고침 아이콘을 안드로이드 기본 모양으로 바꾸고, 설정 탭 맨 아래에 스튜디오 로고를 넣었어요

## 1.0.0
- 아래 탭 4개(지금 / 기록 / 도구 / 설정)와 같은 모양의 위쪽 바
- 기록 탭: 자리별·날짜별로 보기, 표 파일(CSV)로 내보내기
- 수상한 와이파이 경고: 같은 이름에 잠금 없는 와이파이가 섞여 있으면 "가짜 의심"으로 표시하고 추천하지 않아요
- 이름이 **베스티파이 (BestiFi)**로 바뀌었어요. 새 앱 아이콘(자리 핀 + 와이파이)
- 새 디자인: 코발트 파랑, 점수 링, "좋아요 · 영상통화도 OK" 같은 한 줄 평가, 좋은 점·아쉬운 점 막대, 자세한 계산은 접어 두기, 선 아이콘
- 쉬운 문구: 숫자(dBm) 대신 "신호 좋음", 스캔 제한 이유 설명, 문제 화면마다 할 일 안내
- 속도 측정: 보내기(업로드) 속도와 많이 쓸 때 응답 시간
- 자리 기억: "맞아요 / 아니에요" 확인, 방마다 더 잘 구분, 자주 쓰는 자리 이름 고르기
- 채널 그래프에 추천 채널 한 줄, 좋은 자리 찾기에 색 변화와 진동
- 라이선스를 GPL-3.0(이후 버전 포함)으로 바꿨어요

## 0.9.0
- 자세히 보기: 채널 그래프, 좋은 자리 찾기(실시간 신호 측정기)
- 결과 공유하기
- 처음 실행할 때 3장짜리 안내
- 앱이 꺼졌을 때 오류 정보를 문제 신고에 함께 담기
- Farerworks Studio 정식 서명, 개인정보 처리방침

## 0.8.0
- 빠른 설정 버튼: 화면 위에서 내려 여는 패널에서 "지금 68점 · 1위 81점"을 바로 확인
- 자리에 이름 붙이기: "창가"처럼 이름을 붙이면 기록에 그 이름으로 보여줘요

## 0.7.0
- 앱 정보 화면: 만든 곳(Farerworks Studio), 문의 이메일, 소스 코드, 오픈소스 라이선스
- 문제 신고하기: 개인정보를 뺀 진단 정보를 이메일로 보내기
- 개인정보 안내와 기록 모두 지우기

## 0.6.0
- 자리 기억하기: GPS 없이 주변 공유기 신호로 같은 장소·비슷한 자리를 알아보고 지난 기록을 보여줘요
- 지난번 비슷한 자리에서 자주 끊겼던 와이파이는 점수가 내려가요
- 공유기 점검: 더 조용한 채널, 같은 공유기의 5GHz 와이파이, 거리 조언

## 0.5.0
- 앱을 닫아도 오는 알림(선택, 기본 꺼짐)

## 0.4.0
- 인터넷 안 됨·로그인 필요 와이파이 감지
- 나쁜 연결 경고, 모바일 데이터와 속도 비교
- 서울시 와이파이 SEOUL_Secure 팁

## 0.3.0 ~ 0.3.1
- 연결 안정성(끊김, 응답 없음, 신호 흔들림) 측정과 그래프
- 1위가 지금 와이파이보다 나은 이유

## 0.2.0
- 새 디자인, Pretendard 글꼴, 앱 아이콘

## 0.1.0
- 첫 버전: 와이파이 점수와 순위, 감점 이유, 속도 측정

---

## 0.9.0
- More: channel graph and a live signal meter to find a better seat
- Share the result
- Three-page intro on first launch
- Problem reports include the last crash
- Signed by Farerworks Studio, privacy policy

## 0.8.0
- Quick Settings tile: see "Now 68 · best 81" from the pull-down panel
- Name a seat: records made near it show that name, such as "by the window"

## 0.7.0
- About screen: made by Farerworks Studio, contact email, source code, open-source licences
- Report a problem: email diagnostics with nothing personal in them
- Privacy notice and a button to delete all records

## 0.6.0
- Seat memory: recognises the same place and a nearby seat from nearby routers, without GPS
- Networks that dropped often at a nearby seat last time score lower
- Router check: quieter channel, the same router's 5 GHz network, distance

## 0.5.0
- Alerts while the app is closed (opt-in, off by default)

## 0.4.0
- Detects Wi-Fi with no internet or a sign-in page
- Bad-connection warning, Wi-Fi vs mobile data speed comparison
- Seoul public Wi-Fi tip (SEOUL_Secure)

## 0.3.0 - 0.3.1
- Connection stability (drops, unanswered checks, signal swings) with charts
- Why the top network beats your current one

## 0.2.0
- New design, Pretendard font, app icon

## 0.1.0
- First version: scores and ranking, penalty reasons, speed test
