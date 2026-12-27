# 개인정보 처리방침 — CropTriage (`com.northfield.croptriage`)

**시행일:** 2026년 12월 27일
**개발자:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK
**지원 연락처:** maanindersinghsidhu@gmail.com
**표준 정책 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage

## 1. 오프라인 우선 아키텍처 및 로컬 데이터
CropTriage는 핵심 증상 진단, 유기농 IPM 희석 수학, CameraX 매크로 검사, 단일 베드 처리 기록 등을 완전히 오프라인으로 실행할 수 있도록 설계되었습니다. 가든 베드, 진단 결과 및 살포 일정은 Android Room과 DataStore를 사용하여 기기에 로컬로 저장됩니다. 당사는 귀하의 로컬 정원 로그를 수집, 판매하거나 제3자 광고주 또는 데이터 브로커와 공유하지 않습니다.

## 2. 카메라 권한 (`android.permission.CAMERA`)
카메라 Access는 잎 뒷면을 검사하거나 병반 사진을 촬영하기 위해 **접사 조명 레티クル**을 열 때만 요청됩니다. 비디오 미리보기 프레임은 엄격하게 기기 내에 유지되며, 사용자가 **AI 사진 진단**을 명시적으로 실행하지 않는 한 절대 업로드되지 않습니다.

## 3. 선택적 프로 서비스 (Google 로그인, Cloud Firestore &amp; Firebase AI Logic)
- **Google 로그인 및 클라우드 동기화(선택 사항):** Google Credential Manager를 통해 로그인을 선택한 경우, Firebase 인증 UID 및 정원 기록은 테넌트 범위 Cloud Firestore 데이터베이스(`crop-triage`) 내부의 격리된 사용자 소유 문서 트래(`/users/{uid}/...`)에 저장됩니다.
- **Gemini 2.5 Flash 사진 진단(Pro):** **잎 촬영 및 분석**을 명시적으로 탭하면, 선택된 사진과 증상 메모가 HTTPS를 통해 Firebase AI Logic(`gemini-2.5-flash`)으로 안전하게 전송되어 구조화된 IPM 진단 결과만을 반환합니다.
- **Google Play Billing:** 구독 및 평생 구매(`croptriage_pro_monthly`, `croptriage_pro_yearly`, `croptriage_pro_lifetime`)는 Google Play Billing에 의해서만 독점 처리되며, Northfield Software LTD는 결제 카드 세부 정보를 전혀 수신하지 않습니다.

## 4. 데이터 내보내기 및 삭제
언제든지 CSV, 일반 텍스트, JSON 또는 PDF 형식으로 대장을 내보낼 수 있습니다. 앱 내에서 개별 로그를 삭제하거나, `maanindersinghsidhu@gmail.com`으로 문의하거나, 로그아웃하고 로컬 앱 데이터를 삭제하여 선택적 클라우드 동기화 기록의 완전한 삭제를 요청할 수 있습니다.
