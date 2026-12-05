# F-Droid 신청 안내

> 만든 날: 2026-12-02 · 신청은 사용자가 직접 해요 (GitLab 가입이 필요해요)

## 왜 F-Droid인가

- IzzyOnDroid는 등록 규칙에 "인공지능으로 일부라도 만든 앱은 받지 않는다"는 조항이 있어서 건너뛰었어요 ([DECISIONS.md](../../DECISIONS.md) 2026-12-02).
- F-Droid 등록 규칙에는 인공지능 관련 조항이 없어요 (2026-12-02 확인).
- F-Droid는 우리 코드를 가져가서 **자기들이 직접 빌드하고 자기 열쇠로 서명**해요. 그래서 깃허브 출시 파일(스튜디오 서명)과 F-Droid 판은 서로 덮어 깔 수 없어요. 둘 중 하나를 골라 쓰면 돼요.

## 준비된 것 (저장소 안)

| 필요한 것 | 상태 |
|---|---|
| 오픈소스 사용권 | ✅ GPL-3.0-or-later |
| 비자유 라이브러리·구글 서비스 없음 | ✅ AndroidX, Kotlin만 사용 |
| 앱 설명·아이콘·스크린샷 (`fastlane/metadata/android/`) | ✅ 한국어·영어 |
| 버전 표시 | ✅ `v1.1.0` (커밋 ae02cae) |
| 서명 파일 없이 빌드 | ✅ 깨끗한 복사본에서 확인 (2026-12-02) |
| F-Droid용 설정 파일 | ✅ 이 폴더의 [`io.github.farerworks.wifibest.yml`](io.github.farerworks.wifibest.yml) |

속도 측정이 Cloudflare 서버를 쓰기 때문에 설정 파일에 `NonFreeNet` 표시를 미리 넣었어요. 숨기는 것보다 먼저 밝히는 편이 심사가 빨라요.

## 신청 순서 (약 15분)

1. **GitLab 가입**: https://gitlab.com 에서 가입해요. 스튜디오 메일을 쓰면 좋아요.
2. **fdroiddata 복사(포크)**: https://gitlab.com/fdroid/fdroiddata 에 들어가서 오른쪽 위 **Fork**를 눌러요. 내 계정 아래에 복사본이 생겨요. (크기가 커서 몇 분 걸릴 수 있어요)
3. **새 가지 만들기**: 내 복사본에서 왼쪽 메뉴 **Code → Branches → New branch**. 이름은 `io.github.farerworks.wifibest`로 해요.
4. **설정 파일 넣기**: 그 가지에서 `metadata` 폴더로 들어가 **+ → New file**.
   - 파일 이름: `io.github.farerworks.wifibest.yml`
   - 내용: 이 폴더의 [`io.github.farerworks.wifibest.yml`](io.github.farerworks.wifibest.yml) 내용을 그대로 붙여 넣어요.
   - 커밋 메시지: `New App: io.github.farerworks.wifibest`
5. **자동 검사 기다리기**: 저장하면 GitLab이 자동으로 검사와 시험 빌드를 돌려요 (왼쪽 메뉴 **Build → Pipelines**). 빨간 표시가 나오면 화면을 캡처해서 저에게 보내 주세요. 고쳐 드릴게요.
6. **합치기 요청(머지 리퀘스트) 열기**: 초록이면 화면 위에 뜨는 **Create merge request**를 눌러요.
   - 대상은 `fdroid/fdroiddata`의 `master`예요.
   - 제목: `New App: io.github.farerworks.wifibest`
   - 본문에 체크 목록이 나와요. 사실대로 체크해요. 아래 "본문에 덧붙일 글"을 붙여 넣어도 돼요.
7. **기다리기**: 자원봉사자가 검토하고 질문을 남길 수 있어요. 메일 알림이 오면 저에게 보여 주세요. 보통 몇 주 걸리고, 합쳐진 뒤 1~2일 안에 F-Droid에 떠요.

## 본문에 덧붙일 글 (영어로 써야 해요)

```
BestiFi ranks the Wi-Fi networks around you (0-100) by signal, band, channel
congestion and security, and explains every score in plain words.

- Source: https://github.com/Farerworks/wifi-best (GPL-3.0-or-later)
- I am the developer (Farerworks Studio).
- No ads, no accounts, no trackers, no Google services. Location is never read or stored;
  the location permission is only needed because Android protects Wi-Fi scan results with it.
- Fastlane metadata (en-US, ko-KR) is in the repo.
- NonFreeNet: the optional speed test uses speed.cloudflare.com, only when the user taps it.
- Releases are tagged (v1.0.0, v1.1.0). Builds without any signing config.
- Built with AI assistance (Claude). I review, test on real devices and maintain it.
```

## 다음 버전부터

새 버전을 낼 때 `versionCode`를 올리고 `vX.Y.Z` 버전 표시만 붙이면 F-Droid가 알아서 찾아 빌드해요 (`UpdateCheckMode: Tags`). 다시 신청할 필요가 없어요.

## 나중에 할 수 있는 것

**같은 서명으로 내기(재현 가능한 빌드)**: F-Droid 빌드 결과가 우리 출시 파일과 한 글자도 다르지 않으면, F-Droid가 스튜디오 서명 파일을 그대로 내보내 줄 수 있어요. 그러면 깃허브 판과 F-Droid 판을 서로 덮어 깔 수 있어요. 맞추기가 까다로워서 첫 등록이 끝난 뒤에 해요.
