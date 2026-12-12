package com.aslan.solisstack;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // Açılışta sayfa yüklenirken siyah yerine tema rengi görünsün
        getWindow().getDecorView().setBackgroundColor(0xFF3B2458);
        getBridge().getWebView().setBackgroundColor(0xFF3B2458);
    }
}
