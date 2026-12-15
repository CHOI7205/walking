export const schoolNoticeUrl='/press/smart-footsteps-school-2027/';
export function renderSchoolNotice(origin=''){
  return `<aside class="callout" aria-labelledby="school-notice-title"><span class="pill">2027년 참여 학교 모집</span><h2 id="school-notice-title">스마트 발걸음! 우리 아이 바른 성장 프로젝트</h2><p>권선구 관내 초등학교 6학년 대상 · 2027년 3~9월 학교 방문 교육</p><p><strong>2026년 12월 30일(수) 18시까지</strong> 신청서 작성 후 공문 제출 · 선착순 최대 3개교</p><p>제출·문의: 권선구보건소 건강관리과 <a href="tel:03151910401">031-5191-0401</a></p><a class="text-link" href="${origin+schoolNoticeUrl}">안내문과 신청 방법 보기 <span aria-hidden="true">↗</span></a></aside>`;
}
