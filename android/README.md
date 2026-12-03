# 대한바른자세걷기협회 Android 앱

패키지: `org.bareunwalking.app` · v1.0.0 (versionCode 1)

실제 Android Activity로 실행되는 앱입니다. 첫 화면, 하단 메뉴, 걷기 타이머, 기록 보관·삭제, 앱 이용안내는 네이티브 화면입니다. 협회 블로그·프로그램·신청·문의는 HTTPS WebView로 운영 사이트와 연결합니다.

## 기능

- 네이티브 홈 및 하단 메뉴
- 시작 / 일시정지 / 이어하기 / 종료 저장
- 최대 최근 100개 걷기 시간 기록, 기기 내부 저장 및 삭제
- 인터넷 없이 타이머와 기존 기록 이용
- 협회 최신 게시글, 교육 신청 및 기관 문의
- 외부 사이트는 브라우저, 전화번호는 전화 앱으로 연결
- Android 뒤로가기 및 시스템 화면 여백 처리
- 앱 개인정보 안내와 협회 개인정보처리방침 연결

위치·신체활동·알림 권한이나 광고/분석 SDK가 없습니다. 자동 걸음 수·거리 측정, 백그라운드 위치 기록, 의료 진단 기능은 없습니다. 걷기 시간은 사용자가 시작하고 종료한 구간으로 계산하며 화면을 꺼도 포함됩니다. 휴대폰 재시작 시 저장하지 않은 진행 구간은 중단됩니다.

## 빌드

JDK 17 이상, Gradle 8.13, Android SDK Platform 36, Build Tools 35.0.0이 필요합니다. Android SDK 약관은 권한 있는 담당자가 동의해야 합니다.

이 디렉터리의 local.properties에 SDK 경로를 지정하거나 ANDROID_HOME 환경변수를 설정합니다.

```sh
gradle :app:assembleDebug :app:bundleRelease
```

- 테스트 APK: `app/build/outputs/apk/debug/app-debug.apk`
- 서명 전 App Bundle: `app/build/outputs/bundle/release/app-release.aab`

debug APK는 테스트 전용이며 플레이스토어 제출용이 아닙니다. release AAB는 아래 업로드 키로 서명해야 합니다. 기기 실측·Play 사전 출시 보고서를 완료하기 전에는 공개용 검증 완료로 취급하지 마세요.

## 업로드 서명

기존 플레이 앱과 동일한 패키지라면 기존 업로드 키와 versionCode를 먼저 확인하세요. 신규 앱이면 담당자 소유의 업로드 키를 생성·보관한 뒤 다음 환경변수를 제공해 release를 빌드합니다.

- `ANDROID_UPLOAD_KEYSTORE`: 업로드 키 절대 경로
- `ANDROID_UPLOAD_STORE_PASSWORD`
- `ANDROID_UPLOAD_KEY_ALIAS`
- `ANDROID_UPLOAD_KEY_PASSWORD`

키·비밀번호를 Git이나 일반 문서에 넣지 마세요. 이 프로젝트에는 업로드 키가 없습니다. Play App Signing 설정은 계정 담당자가 확인해야 합니다.

## 제출 준비

`store/listing-ko.md`와 `store/release-checklist.md`는 등록용 초안입니다. 개인정보 URL은 앱 내부 안내만으로 대체할 수 없으므로 앱 데이터 처리 내용을 포함하는 공개 HTTPS 페이지를 먼저 확인해야 합니다. 데이터 보안·건강 앱 선언·콘텐츠 등급·대상 연령은 계정 담당자가 실제 수집·서버 운영 상태에 맞게 확인합니다.

## 빌드 결과

2026-12-04 APK/AAB 빌드 및 Lint 검사 완료. 상세 확인 범위와 미완료 작업은 `store/build-verification.md`를 확인하세요. Gradle Wrapper가 포함되어 `./gradlew`로 빌드할 수 있습니다.
