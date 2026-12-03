(() => {
  if ('serviceWorker' in navigator && location.protocol === 'https:') {
    navigator.serviceWorker.register('/sw.js').catch(() => {});
  }
  let promptEvent;
  const button = document.querySelector('[data-install]');
  const help = document.querySelector('[data-install-help]');
  const installed = () => matchMedia('(display-mode: standalone)').matches || navigator.standalone;
  const showInstalled = () => { if(button) { button.textContent = '앱으로 사용 중'; button.disabled = true; } if(help) help.textContent = '홈 화면의 아이콘으로 언제든 다시 열 수 있습니다.'; };
  if(installed()) showInstalled();
  window.addEventListener('beforeinstallprompt', event => { event.preventDefault(); promptEvent = event; if(button && !installed()) button.textContent = '휴대폰에 앱 설치'; });
  window.addEventListener('appinstalled', showInstalled);
  button?.addEventListener('click', async () => {
    if(promptEvent) { const pending = promptEvent; promptEvent = null; await pending.prompt(); await pending.userChoice; }
    else if(help) { help.hidden = false; help.textContent = /iphone|ipad/i.test(navigator.userAgent) ? 'Safari에서 이 페이지를 열고 공유 버튼을 누른 뒤 ‘홈 화면에 추가’를 선택하세요.' : 'Chrome 또는 삼성 인터넷에서 이 페이지를 열고 메뉴의 ‘앱 설치’ 또는 ‘홈 화면에 추가’를 선택하세요. 메뉴가 없다면 브라우저에서 다시 열어주세요.'; help.scrollIntoView({block:'nearest',behavior:'smooth'}); }
  });
})();
