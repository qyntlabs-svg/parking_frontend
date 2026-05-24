package com.smartpark.app;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.BridgeWebViewClient;

public class MainActivity extends BridgeActivity {

    @Override
    public void onStart() {
        super.onStart();

        // Override WebView URL loading to allow UPI intent deep links
        // This enables Razorpay to open GPay, PhonePe, Paytm etc. from WebView
        this.bridge.getWebView().setWebViewClient(new BridgeWebViewClient(this.bridge) {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();

                // Allow UPI intent URLs to open native UPI apps
                if (url.startsWith("upi://") || url.startsWith("tez://") ||
                    url.startsWith("phonepe://") || url.startsWith("paytmmp://") ||
                    url.startsWith("bhim://") || url.startsWith("credpay://")) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(intent);
                    } catch (ActivityNotFoundException e) {
                        // UPI app not installed — let WebView handle it
                    }
                    return true;
                }

                // Let Capacitor handle all other URLs normally
                return super.shouldOverrideUrlLoading(view, request);
            }
        });
    }
}
