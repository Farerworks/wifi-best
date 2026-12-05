# 상황판 (Status)

> 이 폴더를 처음 연 사람이 **"지금 어디까지 왔고, 다음은 뭔지"**를 1분 안에 알 수 있게 정리한 문서예요.
> 마지막 업데이트: 2026-12-02

## 한 줄 소개

**베스티파이 (BestiFi)**: 지금 앉은 자리에서 제일 좋고 안 끊기는 와이파이를 골라 주는 안드로이드 앱이에요.
Farerworks Studio의 첫 제품이에요. 오픈소스(GPL-3.0)이고, 광고와 로그인이 없고, 위치 정보도 모으지 않아요.

## 지금 단계

```
v0.9.0 (지금) → 이름·디자인·문구 적용 → 새 기능 4가지 → 1.0 → 깃허브 출시·Obtainium → F-Droid 출시 → (나중) 구글 플레이
  ✅ 기능 완성      ✅ 적용 끝, 폰 확인 완료 ⬜            ⬜         ⬜                       ⬜ 테스터 12명·14일
```

- 앱 기능(점수, 안정성, 비교, 알림, 자리 기억, 공유기 점검, 채널 그래프, 자리 찾기)은 v0.9.0에서 다 들어갔어요.
- 실제 폰에서 쓰고 있고, 지금까지 반응이 좋아요.
- 새 디자인, 쉬운 문구 5가지, 베스티파이 이름, 새 아이콘(자리 핀)을 코드에 넣었어요. 실제 폰에 설치해서 확인했어요 (2026-11-29). "장소"와 "자리" 용어도 정했어요.

## 정해진 것

| 무엇 | 결정 | 자세히 |
|---|---|---|
| 앱 이름 | 베스티파이 / BestiFi (판정 "조심": 비슷한 상표 BESTie가 있어요) | [NAMING.md](NAMING.md) |
| 내부 패키지 이름 | `io.github.farerworks.wifibest`, 바꾸지 않아요 | 바꾸면 폰에서 다른 앱이 돼요 |
| 디자인 원칙 | 결론 먼저, 점수 숫자 크게, 색은 두 개만(코발트 파랑), 자세한 건 접어 두기 | [design/DIRECTION.md](design/DIRECTION.md) |
| 앱 아이콘 | "다. 통통한 핀" (자리 핀 + 와이파이, 코발트 바탕) | [design/icon-concepts-v2.html](design/icon-concepts-v2.html) |
| 참고한 앱 | WiFiman, NetSpot, WiFi Analyzer, Speedtest, 1.1.1.1, 토스 등 | [design/REFERENCES.md](design/REFERENCES.md) |
| 배포 | 깃허브 출시(+Obtainium) → F-Droid, 구글 플레이는 나중에. IzzyOnDroid는 인공지능 규칙 때문에 건너뜀 | [references/STORE_AND_LAUNCH.md](references/STORE_AND_LAUNCH.md) |
| 문구 | 쉬운 말로 바꾸기 5가지를 디자인 적용 때 같이 해요 | [references/COPY_AND_PERMISSIONS.md](references/COPY_AND_PERMISSIONS.md) |
| 다음 기능 | 업로드·응답 속도, 홈 화면 위젯, 기록 화면(+내보내기), 수상한 와이파이 경고 | [references/FEATURES.md](references/FEATURES.md) |
| 개인정보 | 위치·계정·광고·추적 없음 | [privacy.md](privacy.md) |

## 아직 정할 것 (본부 결정)

- [ ] **서명 키 백업** (도장 파일과 비밀번호를 컴퓨터 밖 다른 두 곳에 따로). 잃으면 업데이트를 다시는 못 내요. 지금은 이 컴퓨터에만 있어요 (2026-12-04 사용자: "일단 그냥 보관")
- [ ] 도메인 `bestifi.app` 사기
- [ ] 저장소 이름을 바꿀지 (지금 공개 `Farerworks/wifi-best`)
- [ ] 사업 메모를 비공개 저장소로 옮길지 (돈 버는 계획, 경쟁 분석, 숫자, 홍보 초안, 상표 메모). 유료 기능 가격이나 상표를 정하기 전에 다시 이야기해요 (2026-12-04 사용자: "나중에 다시 논의")
- [ ] 구글 플레이 개발자 등록 (25달러, 한 번만 내요. 출시 순서상 나중)
- [ ] 후원 링크 (GitHub Sponsors 추천). 오픈소스 준비물 5가지 중 4가지는 했어요(SECURITY.md 서명 지문, 이슈 양식, CONTRIBUTING.md, 변경 기록 형식). 후원 파일만 남았어요

## 진행 중인 일과 담당 세션

Claude 앱 사이드바의 **"베스티파이"** 묶음 안에 있어요.

| 세션 | 역할 | 상태 |
|---|---|---|
| **1 본부실 [BF]** | 본부: 전략 총괄, 앱 코드 수정, 빌드, 출시 | 디자인 적용과 폰 확인 끝, 새 기능 4가지 차례 |
| 2 디자인실 [BF] | 디자인 방향 정하기 | 화면 다듬기 기준 끝 → [design/POLISH.md](design/POLISH.md) (위쪽 바 모양만 사용자 결정 남음). 로고 "다. 통통한 핀" 적용. 설정 탭 맨 아래 스튜디오 로고 합침 (2026-12-04, PR #1). 메뉴 구성 검토 끝 → [design/NAVIGATION.md](design/NAVIGATION.md) (사용자 결정 7개 남음). 이전 결과: [design/DIRECTION.md](design/DIRECTION.md) |
| 3 자료실 [BF] | 잘 만든 앱, 경쟁 기능, 문구, 스토어, 오픈소스 운영 조사. 2026-12-02부터 시장·성장 조사도 맡아요 | 성장 조사 끝남 → [references/GROWTH.md](references/GROWTH.md) |
| 4 홍보실 [BF] | 계정 소개 글, 첫 글 초안, 출시 체크리스트 | 초안 완성 (글 ③의 이름 후보 목록만 비어 있음) → [launch/PROMO.md](launch/PROMO.md), [launch/LAUNCH.md](launch/LAUNCH.md) |
| 5 작명실 [BF] | 이름 후보와 상표·도메인 확인 | 끝남 → [NAMING.md](NAMING.md) |

**규칙**
- 논의 세션은 문서만 써요. **앱 코드는 본부 세션만** 고쳐요.
- 결정한 내용은 꼭 `docs/`에 문서로 남겨요. 세션끼리는 기억을 나누지 못해서, 문서가 서로를 잇는 다리예요.

**본부의 정리 순서** (세션이 일을 마칠 때마다)
1. 그 세션이 쓴 문서와 보고를 읽어요.
2. 새로 정해진 것을 [DECISIONS.md](DECISIONS.md) 맨 위에 한 줄로 적어요.
3. 이 상황판의 세션 상태, "아직 정할 것", "다음에 할 일"을 고쳐요.
4. 세션끼리 내용이 서로 다르면(예: 영문 표기) "아직 정할 것"에 올리고 사용자에게 물어요.
5. 커밋해서 GitHub에 올려요.

## 다음에 할 일 (순서대로)

1. ✅ 디자인 13단계 중 1~12단계, 문구 5가지, 이름, 새 아이콘 적용
2. ✅ 실제 폰에 설치해서 확인 (2026-11-30: 새 위쪽 바, 올리기 속도 측정, 방마다 자리 알아보기, 안드로이드 13 이상 위치 권한 없이 찾기까지 모두 확인)
3. ✅ 새 기능: 업로드·응답 속도, 아래 탭 4개와 기록 화면(+파일로 내보내기), 수상한 와이파이 경고 (위젯은 1.0 다음 판)
4. ✅ 1.0.0 (versionCode 11): 가게용 세로 사진 6장과 대표 그림(한국어·영어), 바뀐 점, 스튜디오 열쇠로 서명한 설치 파일 (2026-11-30)
5. ✅ 저장소와 개인정보 안내 공개 (2026-12-02). 공개 전에 처음 커밋 24개의 개인 이름을 스튜디오 이름으로 바꿨어요. 개인정보 안내 주소: https://github.com/Farerworks/wifi-best/blob/main/docs/privacy.md
6. ✅ 깃허브에 1.0.0 출시 (2026-12-02): https://github.com/Farerworks/wifi-best/releases/tag/v1.0.0 (스튜디오 서명 설치 파일)
6-1. ✅ 깃허브에 1.1.0 출시 (2026-12-05, versionCode 18): https://github.com/Farerworks/wifi-best/releases/tag/v1.1.0 (스튜디오 서명). F-Droid 설정 파일도 1.1.0으로 바꿨어요. 앞으로 시험판은 versionCode 19부터, 스튜디오 서명으로 만들어요
6-2. 속도 측정 링 미터, 좋은 자리 찾기 새 모양, 멈춰서 재기 코드 완성 (2026-12-05, [screenshots/speed/](screenshots/speed/)). 폰 확인이 남았어요. 상세 화면(와이파이 눌렀을 때)의 속도 결과는 아직 예전 모양이에요
7. ⏭️ IzzyOnDroid는 건너뜀 (인공지능으로 만든 앱은 받지 않는 규칙). 대신 README에 Obtainium 설치 안내를 넣었어요
8. F-Droid 신청 (사용자가 GitLab에서 직접): 설정 파일과 순서는 [launch/fdroid/](launch/fdroid/). 준비는 끝났어요. 사용자가 "F-Droid 먼저"로 정했어요 (2026-12-02) ← **지금 여기**
9. 스레드·인스타·GeekNews·디스콰이엇에 소개하기 (깃허브 출시 링크로 먼저 해도 돼요). **세계 시장도 함께** 봐요: 홍보실 계획: [launch/GLOBAL.md](launch/GLOBAL.md) (2026-12-02)
   - 대표 기능 다듬기: 와이파이와 모바일 데이터 한눈에 비교. 측정(양쪽 받기·보내기·응답)과 도구 탭 전용 화면은 본부가 1차로 만들었고, 화면 모양은 디자인실, 비슷한 앱 확인은 자료실에 맡겼어요 (2026-12-02). 디자인안 도착: [design/COMPARE.md](design/COMPARE.md) (대결 카드). 입구는 도구 탭 카드만, 공유 이미지는 만들어요 (2026-12-02 사용자). **새 비교 화면 코드 완성** (2026-12-02, 화면 그림 [screenshots/compare/](screenshots/compare/)). 폰에 시험판을 깔아 도구 탭 표시까지 확인했어요 (2026-12-03). 도구 탭에 끊김 검사와 내 연결 정보 추가 (2026-12-03, [screenshots/tools/](screenshots/tools/)). 폰에서 실제 측정 확인이 남았어요. 비슷한 앱 조사: [references/WIFI_VS_DATA.md](references/WIFI_VS_DATA.md) (직접 경쟁 앱 못 찾음)
10. (나중) 구글 플레이 비공개 테스트 (테스터 15~20명, 14일) → 정식 출시

## 문서 지도

| 문서 | 내용 |
|---|---|
| [../README.md](../README.md) | 앱 소개, 빌드 방법 |
| [STATUS.md](STATUS.md) | 이 문서. 지금 상황 |
| [DECISIONS.md](DECISIONS.md) | 언제 무엇을 왜 정했는지 (결정 기록) |
| [ROADMAP.md](ROADMAP.md) | 왜 이 앱을 만드는지, 버전별 계획 |
| [NAMING.md](NAMING.md) | 이름 결정과 상표·도메인 확인 결과 |
| [design/DIRECTION.md](design/DIRECTION.md) | 디자인 방향과 구현 순서 |
| [design/REFERENCES.md](design/REFERENCES.md) | 참고한 앱 조사 |
| [design/NAVIGATION.md](design/NAVIGATION.md) | 아래 탭 바, 탭별 화면 배치, 메뉴 구현 순서 |
| [design/POLISH.md](design/POLISH.md) | 화면 다듬기: 고칠 점, 숫자 기준표(간격·글자·버튼), 따라 할 순서 |
| [design/color-options.html](design/color-options.html), [design/icon-concepts.html](design/icon-concepts.html), [design/icon-concept-c.html](design/icon-concept-c.html) | 색 후보, 앱 아이콘 시안, 확정 아이콘 C1 (브라우저로 열어요) |
| [privacy.md](privacy.md) | 개인정보 처리방침 |
| [SCAN_THROTTLING.md](SCAN_THROTTLING.md) | 안드로이드 와이파이 스캔 제한 설명 (기술) |
| [../CHANGELOG.md](../CHANGELOG.md) | 버전별 바뀐 점 |
| [launch/PROMO.md](launch/PROMO.md) | 스레드·인스타 계정, 소개 글, 첫 글 3개, 테스터 모집 글 |
| [launch/LAUNCH.md](launch/LAUNCH.md) | 출시 체크리스트 |
| [references/FEATURES.md](references/FEATURES.md) | 경쟁 앱 12개 비교, 우리에게 없는 기능 13가지 |
| [references/COPY_AND_PERMISSIONS.md](references/COPY_AND_PERMISSIONS.md) | 말투 원칙, 권한 묻는 법, 우리 문구 17개 점검 |
| [references/STORE_AND_LAUNCH.md](references/STORE_AND_LAUNCH.md) | F-Droid·플레이 등록 방법, 스크린샷 계획, 홍보 채널 |
| [metrics.md](metrics.md) | 주간 숫자 점검 (매주 수요일): 받은 횟수, 별, 방문, 들어온 곳 |
| [references/GROWTH.md](references/GROWTH.md) | 성장 조사: 비슷한 앱 규모·돈 버는 방식, 필요한 사람 무리, 추적 없이 숫자 재기, 키울 방향과 추천 순서 (2026-12-02) |
| [references/OPEN_SOURCE.md](references/OPEN_SOURCE.md) | 오픈소스 운영: README, 번역, 참여 안내, 출시, 후원, 라이선스 |
| [references/APPS_IN_TOSS.md](references/APPS_IN_TOSS.md) | 앱인토스(토스 안 작은 앱) 검토: 주변 와이파이를 볼 수 없어 핵심 기능은 불가 |
| [design/icon-concepts-v2.html](design/icon-concepts-v2.html) | 로고 두 번째 시안 ("다" 확정) |
