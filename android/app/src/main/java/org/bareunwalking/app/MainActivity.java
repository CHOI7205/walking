package org.bareunwalking.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.CookieManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;

public final class MainActivity extends Activity {
    private static final String ORIGIN = "https://bareunwalking.org";
    private final int GREEN = Color.rgb(21,63,60), BG = Color.rgb(243,247,244);
    private LinearLayout root, bottom;
    private FrameLayout content;
    private WalkStore store;
    private WebView web;
    private TextView clock;
    private Button toggle;
    private String screen = "home", webPath, webTitle;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() { public void run() { updateClock(); handler.postDelayed(this, 1000); } };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        store = new WalkStore(getSharedPreferences("walking", MODE_PRIVATE));
        if (android.os.Build.VERSION.SDK_INT >= 33) getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            } else view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets;
        });
        content = new FrameLayout(this); root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        bottom = new LinearLayout(this); bottom.setPadding(dp(8),dp(4),dp(8),dp(4)); bottom.setBackgroundColor(Color.WHITE);
        bottom.addView(nav("홈", () -> showHome())); bottom.addView(nav("걷기 기록", () -> showWalking())); bottom.addView(nav("협회 정보", () -> showInfo()));
        root.addView(bottom); setContentView(root);
        if (state != null && "walking".equals(state.getString("screen"))) showWalking();
        else if (state != null && "info".equals(state.getString("screen"))) showInfo();
        else if (state != null && "web".equals(state.getString("screen"))) openPage(state.getString("path","/"),state.getString("title","협회"));
        else showHome();
    }
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private GradientDrawable shape(int color) { GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(18));return d; }
    private LinearLayout column() { LinearLayout x=new LinearLayout(this);x.setOrientation(LinearLayout.VERTICAL);return x; }
    private void reset(String next) {
        screen=next; clock=null;toggle=null;
        if(web!=null) { web.stopLoading();web.destroy();web=null; }
        content.removeAllViews();
    }
    private LinearLayout page(String title) {
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        LinearLayout page=column();page.setPadding(dp(22),dp(24),dp(22),dp(24));
        scroll.addView(page);content.addView(scroll);text(page,title,26,true,GREEN);return page;
    }
    private TextView text(LinearLayout parent,String value,int size,boolean bold,int color) {
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(5),0,dp(9));
        if(bold)t.setTypeface(null,Typeface.BOLD);parent.addView(t);return t;
    }
    private Button action(LinearLayout parent,String title,Runnable run) {
        Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(16);b.setTextColor(Color.WHITE);b.setBackground(shape(GREEN));b.setMinHeight(dp(54));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);b.setLayoutParams(lp);b.setOnClickListener(v->run.run());parent.addView(b);return b;
    }
    private Button nav(String title,Runnable action) {
        Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(GREEN);b.setBackgroundColor(Color.WHITE);b.setMinHeight(dp(56));b.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->action.run());return b;
    }
    private LinearLayout card(LinearLayout page) {
        LinearLayout c=column();c.setPadding(dp(20),dp(18),dp(20),dp(20));c.setBackground(shape(Color.WHITE));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(18);c.setLayoutParams(p);page.addView(c);return c;
    }
    private void showHome() {
        reset("home");LinearLayout p=page("대한바른자세걷기협회");
        text(p,"건강한 일상, 바른 걸음에서",16,false,GREEN);
        LinearLayout hero=card(p);hero.setBackground(shape(GREEN));
        text(hero,"오늘도,\n바르게 함께 걸어요.",30,true,Color.WHITE);
        text(hero,"협회 교육과 소식을 만나고\n나의 걷기 시간을 기록하세요.",17,false,Color.WHITE);
        action(p,"걷기 시작 · 내 기록",this::showWalking);
        action(p,"걷기 블로그",()->openPage("/press/","걷기 블로그"));
        action(p,"교육 프로그램",()->openPage("/programs/","교육 프로그램"));
        action(p,"교육 신청",()->openPage("/apply/","교육 신청"));
        action(p,"활동 사례",()->openPage("/stories/","활동 사례"));
        text(p,"걷기 기록은 이 휴대폰 안에 저장됩니다.",14,false,Color.DKGRAY);
    }
    private void showWalking() {
        reset("walking");LinearLayout p=page("나의 걷기 기록");
        text(p,"편안한 속도로 걸으며 시간을 기록해 보세요.",16,false,Color.DKGRAY);
        LinearLayout c=card(p);text(c,"이번 걷기 시간",16,true,GREEN);
        clock=text(c,WalkStore.duration(store.elapsedMs()),40,true,GREEN);clock.setGravity(Gravity.CENTER);clock.setContentDescription("현재 걷기 시간");
        toggle=action(c,store.isRunning()?"일시정지":"걷기 시작",()->{if(store.isRunning())store.pause();else store.start();updateClock();});
        action(c,"걷기 종료 · 기록 저장",()->{
            if(store.elapsedMs()<1000){new AlertDialog.Builder(this).setMessage("걷기를 시작한 뒤 기록을 저장해 주세요.").setPositiveButton("확인",null).show();return;}
            store.save();showWalking();
        });
        text(p,"자동 걸음 수·거리 측정 기능은 없습니다. 시작 후 화면을 꺼도 종료할 때까지 시간이 포함됩니다. 휴대폰 재시작 시 진행 중이던 구간은 중단됩니다.",14,false,Color.DKGRAY);
        text(p,"최근 기록",21,true,GREEN);
        JSONArray history=store.history();
        if(history.length()==0)text(p,"첫 걸음을 기록해 보세요.",16,false,Color.DKGRAY);
        for(int i=0;i<history.length();i++) {
            JSONObject entry=history.optJSONObject(i);if(entry==null)continue;
            LinearLayout row=card(p);text(row,entry.optString("date"),16,true,GREEN);text(row,WalkStore.duration(entry.optLong("seconds")*1000),23,true,GREEN);
        }
        if(history.length()>0)action(p,"저장된 기록 모두 삭제",()->new AlertDialog.Builder(this).setTitle("걷기 기록을 삭제할까요?").setMessage("이 휴대폰의 저장된 기록이 삭제됩니다. 복구할 수 없습니다.").setNegativeButton("취소",null).setPositiveButton("삭제",(d,w)->{store.clearHistory();showWalking();}).show());
    }
    private void updateClock(){if(clock!=null)clock.setText(WalkStore.duration(store.elapsedMs()));if(toggle!=null)toggle.setText(store.isRunning()?"일시정지":"걷기 시작");}
    private void showInfo() {
        reset("info");LinearLayout p=page("협회 정보");
        text(p,"물리치료사의 전문성을 바탕으로\n바른 자세 걷기 교육을 제공합니다.",18,false,GREEN);
        action(p,"협회 소개",()->openPage("/about/","협회 소개"));
        action(p,"기관·단체 교육 문의",()->openPage("/contact/","교육 문의"));
        action(p,"전화 문의 02-3472-4177",()->external(Uri.parse("tel:0234724177")));
        action(p,"개인정보 및 앱 이용 안내",this::showPrivacy);
        text(p,"버전 1.0.0\n대한바른자세걷기협회",14,false,Color.DKGRAY);
    }
    private void showPrivacy() {
        reset("info");LinearLayout p=page("개인정보 및 앱 이용 안내");
        text(p,"걷기 시간 기록은 휴대폰 내부에만 저장되며 협회 서버로 전송하지 않습니다. 기록은 ‘걷기 기록’에서 삭제할 수 있으며 앱 삭제 시 함께 삭제됩니다. 계정 로그인, 위치, 걸음 수 센서 권한을 사용하지 않습니다.",16,false,Color.DKGRAY);
        text(p,"교육 신청·문의는 협회 홈페이지에 접속해 처리합니다. 신청 시 이름, 연락처 등 입력한 정보가 협회 서버로 전송됩니다. 자세한 항목·보관기간은 홈페이지 개인정보처리방침과 신청 화면에서 확인하세요.",16,false,Color.DKGRAY);
        text(p,"협회 웹페이지 표시를 위한 인터넷 연결이 필요합니다. 웹페이지는 서버에 일반적인 접속 정보를 남길 수 있습니다. 별도의 광고·분석 SDK는 포함하지 않습니다.",16,false,Color.DKGRAY);
        text(p,"걷기 타이머는 개인 활동 기록용이며 의료기기나 진단 도구가 아닙니다. 통증·어지러움 등 불편함이 있으면 걷기를 중단하고 필요한 도움을 받으세요.",16,false,Color.DKGRAY);
        action(p,"홈페이지 개인정보처리방침",()->openPage("/privacy/","개인정보처리방침"));
    }
    private void openPage(String path,String title) {
        if(path==null||!path.startsWith("/")||path.startsWith("//"))return;
        reset("web");webPath=path;webTitle=title;
        LinearLayout holder=column();content.addView(holder);
        LinearLayout toolbar=new LinearLayout(this);toolbar.setGravity(Gravity.CENTER_VERTICAL);toolbar.setPadding(dp(10),0,dp(10),0);
        Button back=new Button(this);back.setText("닫기");back.setTextSize(14);back.setOnClickListener(v->showHome());toolbar.addView(back);
        TextView heading=new TextView(this);heading.setText(title);heading.setTextColor(GREEN);heading.setTextSize(18);heading.setPadding(dp(10),0,0,0);toolbar.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        Button refresh=new Button(this);refresh.setText("새로고침");refresh.setTextSize(14);refresh.setOnClickListener(v->openPage(path,title));toolbar.addView(refresh);holder.addView(toolbar);
        ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);holder.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
        web=new WebView(this);holder.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        // Required by the owned site application forms; no native JavaScript bridge is exposed.
        web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);
        web.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.getSettings().setJavaScriptCanOpenWindowsAutomatically(false);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
                Uri uri=request.getUrl();
                if("https".equals(uri.getScheme()) && "bareunwalking.org".equals(uri.getHost()) && (uri.getPort()==-1||uri.getPort()==443))return false;
                if(request.isForMainFrame())external(uri);
                return true;
            }
            @Override public void onPageFinished(WebView view,String url){progress.setVisibility(View.GONE);}
            @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error){if(request.isForMainFrame())showWebError(path,title);}
        });
        web.loadUrl(ORIGIN+path);
    }
    private void showWebError(String path,String title) {
        reset("home");LinearLayout p=page("연결을 확인해 주세요");text(p,"인터넷 연결이 필요합니다. 연결 후 다시 시도해 주세요. 걷기 시간 기록은 인터넷 없이도 사용할 수 있습니다.",17,false,Color.DKGRAY);
        action(p,"다시 시도",()->openPage(path,title));action(p,"걷기 기록 열기",this::showWalking);
    }
    private void external(Uri uri) {
        String scheme=uri.getScheme();if(!("https".equals(scheme)||"http".equals(scheme)||"tel".equals(scheme)||"mailto".equals(scheme)))return;
        try {startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(Exception e){new AlertDialog.Builder(this).setMessage("이 링크를 열 수 있는 앱을 찾지 못했습니다.").setPositiveButton("확인",null).show();}
    }
    private void handleBack(){if(web!=null&&web.canGoBack())web.goBack();else if(!"home".equals(screen))showHome();else finish();}
    // Android 13+ uses the platform OnBackInvokedCallback registered in onCreate.
    // This override preserves back navigation only on Android 8 through 12.
    @android.annotation.SuppressLint("GestureBackNavigation")
    @Override public void onBackPressed(){if(android.os.Build.VERSION.SDK_INT<33)handleBack();}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("screen",screen);out.putString("path",webPath);out.putString("title",webTitle);}
    @Override protected void onResume(){super.onResume();handler.removeCallbacks(ticker);handler.post(ticker);}
    @Override protected void onPause(){handler.removeCallbacks(ticker);super.onPause();}
    @Override protected void onDestroy(){handler.removeCallbacks(ticker);if(web!=null)web.destroy();super.onDestroy();}
}
