# Android 앱 빌드 검증 — 2026-12-04

패키지 `org.bareunwalking.app`, 버전 1.0.0 (1), minSdk 26, targetSdk 36.

## 확인 완료

- Android SDK 약관 동의 처리 및 Platform 36 / Build Tools 35.0.0 설치.
- Gradle 8.13 / AGP 8.13.2 / JDK 17로 `assembleDebug`, `bundleRelease`, `lintRelease`, `wrapper` 성공.
- Android Lint: 오류 0건, 경고 4건. 협회 신청 양식을 위한 JavaScript 사용 1건, 아이콘 리소스·테마 아이콘 관련 3건. JS 브리지는 노출하지 않음.
- APK Signature Scheme v2 서명 검증 통과. 이 서명은 테스트용 debug 서명으로 Play 제출용 아님.
- APK 패키지·버전·SDK·권한 확인. INTERNET 외 추가 권한 없음.
- AAB ZIP 무결성 및 BundleConfig, base manifest, classes.dex 존재 확인. 업로드 서명 없음.
- 타이머 검사 10개 통과: 초기 상태, 시간 증가, 중복 시작, 정지 구간 제외, 재생성 복원, 이어하기, 재시작 구간 무효화, 시간 표기.
- 소스 변경 공백 검사 통과.

## 남은 작업

- 실제 Android 기기 UI, 기록 저장/삭제, 인터넷 오류, 교육 신청 흐름 테스트. 이 환경에는 실행 가능한 에뮬레이터/실기기가 없어 수행하지 않음.
- Play Console 로그인 및 기존 앱·패키지·업로드 키 확인.
- 실제 담당자 관리 하의 업로드 서명, 내부 테스트 업로드, 앱 아이콘/기능 그래픽/실기기 스크린샷, 공개 개인정보처리방침, 데이터 보안 및 건강 앱 선언 검토.
- 앱 심사·스토어 공개는 아직 하지 않음.

## 생성 파일

| 파일 | 바이트 | SHA-256 |
| --- | ---: | --- |
| bareunwalking-test-1.0.0.apk | 34,162 | `67907f3bcc778519cf70566775cfbbab641af14e34d49a8d07ba7e2a1ee9078b` |
| bareunwalking-unsigned-1.0.0.aab | 28,476 | `2d1c88ac4f9484c26e317de8f0a594b36e1df7edefe32dc8da8fcc3b4d1bc472` |
