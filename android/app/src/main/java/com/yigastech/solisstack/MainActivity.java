package com.yigastech.solisstack;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.activity.EdgeToEdge;
import androidx.core.splashscreen.SplashScreen;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.WebViewListener;

public class MainActivity extends BridgeActivity {

    private View cover;
    private long coverShownAt;
    private final ObjectAnimator[] logoAnims = new ObjectAnimator[3];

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
        // Oyun adı yumuşakça belirir; logo hafifçe nefes alır (hareketli açılış)
        name.setAlpha(0f);
        name.animate().alpha(1f).setStartDelay(150).setDuration(500).start();
        startLogoAnimation(logo);
        coverShownAt = SystemClock.uptimeMillis();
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
                                // Logo hareketi en az ~0,9 sn görünsün; sayfa geç hazırlanırsa daha uzun beklenir
                                long wait = Math.max(250, coverShownAt + 900 - SystemClock.uptimeMillis());
                                new Handler(Looper.getMainLooper()).postDelayed(MainActivity.this::hideCover, wait);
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
        view.animate().alpha(0f).setDuration(220).withEndAction(() -> {
            stopLogoAnimation();
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent != null) parent.removeView(view);
        });
    }

    private void startLogoAnimation(View logo) {
        try {
            logoAnims[0] = ObjectAnimator.ofFloat(logo, View.SCALE_X, 1f, 1.07f);
            logoAnims[1] = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1f, 1.07f);
            logoAnims[2] = ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, 0f, -dp(8));
            for (ObjectAnimator a : logoAnims) {
                a.setRepeatCount(ValueAnimator.INFINITE);
                a.setRepeatMode(ValueAnimator.REVERSE);
                a.setDuration(900);
                a.setInterpolator(new AccelerateDecelerateInterpolator());
                a.start();
            }
        } catch (Exception e) {
            // Animasyon çalışmasa da oyun normal açılır
        }
    }

    private void stopLogoAnimation() {
        for (ObjectAnimator a : logoAnims) {
            if (a != null) a.cancel();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
