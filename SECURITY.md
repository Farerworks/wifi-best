# 보안 / Security

## 문제 알리기 / Reporting

보안 문제(개인정보가 새어 나가는 길, 권한 오용 등)를 찾으면 공개 이슈 대신 이메일로 알려 주세요.
Please report security problems by email instead of a public issue.

- farerworks@gmail.com

받은 뒤 1주일 안에 답장할게요. / We reply within a week.

## 서명 확인 / Signing certificate

공식 APK는 아래 인증서로 서명돼요. 다른 지문이면 공식 파일이 아니에요.
Official APKs are signed with this certificate. Any other fingerprint is not an official build.

```
SHA-256: d1:01:68:99:2e:d5:f4:b5:4a:c1:b9:6b:12:79:61:d1:4a:7f:36:70:23:de:3e:9c:49:a6:31:c5:0c:02:af:7b
```

확인 방법 / How to check: `apksigner verify --print-certs BestiFi.apk`

F-Droid에서 받은 앱은 F-Droid가 직접 서명해서 지문이 달라요. / Apps installed from F-Droid are signed by F-Droid and show F-Droid's fingerprint.
