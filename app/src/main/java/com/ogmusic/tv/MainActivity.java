package com.ogmusic.tv;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String URL = "https://og-music-tv-v50.vercel.app/?teste";
    private WebView web;

    // O WebView da TV informa uma largura errada ao site e tudo fica ampliado. Usa a largura visivel.
    private static final String AJUSTE_TELA = "(function(){var d=document.documentElement;"
        + "Object.defineProperty(window,'innerWidth',{configurable:true,get:function(){return Math.min(d.clientWidth,screen.width)}});"
        + "Object.defineProperty(window,'innerHeight',{configurable:true,get:function(){return Math.min(d.clientHeight,screen.height)}});"
        + "window.dispatchEvent(new Event('resize'));})()";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String url) {
                v.evaluateJavascript(AJUSTE_TELA, null);
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) Toast.makeText(MainActivity.this, "Sem internet. Feche e abra de novo.", Toast.LENGTH_LONG).show();
            }
        });
        setContentView(web);
        web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        web.requestFocus();
        web.loadUrl(URL);
    }

    // O site usa o historico para o botao Voltar do controle.
    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    @Override
    protected void onPause() { super.onPause(); web.onPause(); }

    @Override
    protected void onResume() { super.onResume(); web.onResume(); }

    @Override
    protected void onDestroy() { web.destroy(); super.onDestroy(); }
}
