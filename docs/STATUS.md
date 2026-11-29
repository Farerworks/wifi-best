# 상황판 (Status)

> 이 폴더를 처음 연 사람이 **"지금 어디까지 왔고, 다음은 뭔지"**를 1분 안에 알 수 있게 정리한 문서예요.
> 마지막 업데이트: 2026-11-29

## 한 줄 소개

**베스티파이 (Bestifi)**: 지금 앉은 자리에서 제일 좋고 안 끊기는 와이파이를 골라 주는 안드로이드 앱이에요.
Farerworks Studio의 첫 제품이에요. 오픈소스(Apache-2.0)이고, 광고와 로그인이 없고, 위치 정보도 모으지 않아요.

## 지금 단계

```
v0.9.0 (지금)  →  이름 + 새 디자인 적용  →  1.0  →  비공개 테스트  →  출시 (F-Droid, Play 스토어)
   ✅ 기능 완성        🔄 디자인 확정 중         ⬜          ⬜ 테스터 12명·14일     ⬜
```

- 앱 기능(점수, 안정성, 비교, 알림, 자리 기억, 공유기 점검, 채널 그래프, 자리 찾기)은 v0.9.0에서 다 들어갔어요.
- 실제 폰에서 쓰고 있고, 지금까지 반응이 좋아요.
- 화면에 보이는 앱 이름은 아직 "베스트 와이파이"예요. **새 디자인과 함께 한 번에 베스티파이로 바꿔요.**

## 정해진 것

| 무엇 | 결정 | 자세히 |
|---|---|---|
| 앱 이름 | 베스티파이 / Bestifi (판정 "조심": 비슷한 상표 BESTie가 있어요) | [NAMING.md](NAMING.md) |
| 내부 패키지 이름 | `io.github.farerworks.wifibest`, 바꾸지 않아요 | 바꾸면 폰에서 다른 앱이 돼요 |
| 디자인 원칙 | 결론 먼저, 점수 숫자 크게, 색은 두 개만(코발트 파랑), 자세한 건 접어 두기 | [design/DIRECTION.md](design/DIRECTION.md) |
| 참고한 앱 | WiFiman, NetSpot, WiFi Analyzer, Speedtest, 1.1.1.1, 토스 등 | [design/REFERENCES.md](design/REFERENCES.md) |
| 배포 | GitHub에 미리보기 버전 → F-Droid → Play 스토어 | [ROADMAP.md](ROADMAP.md) |
| 개인정보 | 위치·계정·광고·추적 없음 | [privacy.md](privacy.md) |

## 아직 정할 것 (본부 결정)

- [ ] 앱 아이콘: A 점수 링 / B 별 와이파이 / C 자리 핀 (디자인 논의 세션에서 고르기)
- [ ] 영문 표기: `Bestifi`로 할지 `BestiFi`로 할지 (디자인 문서는 BestiFi로 적혀 있어요)
- [ ] 도메인 `bestifi.app` 사기
- [ ] 저장소 공개 시점, 그리고 저장소 이름을 바꿀지 (지금은 비공개 `Farerworks/wifi-best`)
- [ ] 구글 플레이 개발자 등록 (25달러, 한 번만 내요)
- [ ] 후원 링크 (GitHub Sponsors 추천)

## 진행 중인 일과 담당 세션

Claude 앱 사이드바의 **"베스티파이"** 묶음 안에 있어요.

| 세션 | 역할 | 상태 |
|---|---|---|
| **베스티파이 개발 [연구실]** | 본부: 전략 총괄, 앱 코드 수정, 빌드, 출시 | 디자인 문서를 기다리는 중 |
| 앱 이름 정하기 | 이름 후보와 상표·도메인 확인 | 끝남 → [NAMING.md](NAMING.md) |
| 디자인 레퍼런스 찾기 | 잘 만든 앱 조사 | 조사 끝남, 질문 하나가 답을 기다려요 → [design/REFERENCES.md](design/REFERENCES.md) |
| 디자인 논의 | 디자인 방향 정하기 | 앱 아이콘만 남음 (시안 3개: [design/icon-concepts.html](design/icon-concepts.html)) → [design/DIRECTION.md](design/DIRECTION.md) |
| 출시·홍보 (스레드·인스타) | 계정 소개 글, 첫 글 초안, 출시 체크리스트 | 초안 완성 (글 ③의 이름 후보 목록만 비어 있음) → [launch/PROMO.md](launch/PROMO.md), [launch/LAUNCH.md](launch/LAUNCH.md) |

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

1. 디자인 방향 확정 → 본부에서 [DIRECTION.md의 구현 순서](design/DIRECTION.md) 13단계 진행
2. 화면 이름을 베스티파이로 바꾸고 새 앱 아이콘을 넣어서 1.0 만들기
3. 스레드와 인스타그램에서 과정을 보여주며 테스터 모으기
4. Play 스토어 비공개 테스트 (테스터 12명 이상, 14일)
5. F-Droid와 Play 스토어에 출시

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
| [design/color-options.html](design/color-options.html), [design/icon-concepts.html](design/icon-concepts.html) | 색 후보와 앱 아이콘 시안 (브라우저로 열어요) |
| [privacy.md](privacy.md) | 개인정보 처리방침 |
| [SCAN_THROTTLING.md](SCAN_THROTTLING.md) | 안드로이드 와이파이 스캔 제한 설명 (기술) |
| [../CHANGELOG.md](../CHANGELOG.md) | 버전별 바뀐 점 |
| [launch/PROMO.md](launch/PROMO.md) | 스레드·인스타 계정, 소개 글, 첫 글 3개, 테스터 모집 글 |
| [launch/LAUNCH.md](launch/LAUNCH.md) | 출시 체크리스트 |
