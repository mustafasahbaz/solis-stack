package com.yigastech.solisstack;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.activity.EdgeToEdge;
import androidx.core.splashscreen.SplashScreen;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.WebViewListener;

public class MainActivity extends BridgeActivity {

    private View cover;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // Açılışta sayfa yüklenirken siyah yerine tema rengi görünsün
        getWindow().getDecorView().setBackgroundColor(0xFF3B2458);
        getBridge().getWebView().setBackgroundColor(0xFF3B2458);
        // Telefonun "buyuk yazi" ayari oyun ekranlarini tasirmasin
        getBridge().getWebView().getSettings().setTextZoom(100);
        showCover();
    }

    // Android'in açılış ekranıyla aynı görüntü, oyun gerçekten çizilene kadar üstte kalır:
    // böylece arada boş mor sayfa ya da ikinci bir logo görünmez
    private void showCover() {
        FrameLayout layout = new FrameLayout(this);
        layout.setBackgroundColor(Color.rgb(0x3B, 0x24, 0x58));
        layout.setClickable(true);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.splash_icon);
        layout.addView(logo, new FrameLayout.LayoutParams(dp(288), dp(288), Gravity.CENTER));
        ImageView name = new ImageView(this);
        name.setImageResource(R.drawable.splash_branding);
        FrameLayout.LayoutParams bottom = new FrameLayout.LayoutParams(dp(200), dp(80), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        bottom.bottomMargin = dp(60);
        layout.addView(name, bottom);
        addContentView(layout, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        cover = layout;

        getBridge().addWebViewListener(
            new WebViewListener() {
                @Override
                public void onPageLoaded(WebView webView) {
                    webView.postVisualStateCallback(
                        0,
                        new WebView.VisualStateCallback() {
                            @Override
                            public void onComplete(long requestId) {
                                new Handler(Looper.getMainLooper()).postDelayed(MainActivity.this::hideCover, 250);
                            }
                        }
                    );
                }
            }
        );
        // Sayfa hiç hazır olmazsa bile örtü takılı kalmasın
        new Handler(Looper.getMainLooper()).postDelayed(this::hideCover, 5000);
    }

    private void hideCover() {
        if (cover == null) return;
        final View view = cover;
        cover = null;
        view.animate().alpha(0f).setDuration(220).withEndAction(() -> ((ViewGroup) view.getParent()).removeView(view));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
