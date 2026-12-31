package com.salarywidget;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setSupportZoom(false);
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new Bridge(), "AndroidBridge");

        setContentView(webView);
        webView.loadUrl("file:///android_asset/app.html");
    }

    public class Bridge {
        @JavascriptInterface
        public void syncSummary(String monthAmount, String days, String total) {
            WidgetStore.save(MainActivity.this, monthAmount, days, total);
            SalaryWidgetProvider.refresh(MainActivity.this);
        }

        @JavascriptInterface
        public String saveCsv(String name, String content) {
            try {
                if (android.os.Build.VERSION.SDK_INT >= 29) {
                    android.content.ContentValues v = new android.content.ContentValues();
                    v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name);
                    v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "text/csv");
                    v.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                            android.os.Environment.DIRECTORY_DOWNLOADS);
                    android.net.Uri uri = getContentResolver().insert(
                            android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    if (uri == null) return null;
                    java.io.OutputStream os = getContentResolver().openOutputStream(uri);
                    if (os == null) return null;
                    os.write(content.getBytes("UTF-8"));
                    os.close();
                    toast("账单已保存到「下载」文件夹");
                    return name;
                }
                java.io.File dir = getExternalFilesDir(null);
                if (dir == null) return null;
                java.io.File f = new java.io.File(dir, name);
                java.io.FileOutputStream fos = new java.io.FileOutputStream(f);
                fos.write(content.getBytes("UTF-8"));
                fos.close();
                toast("账单已保存：" + f.getAbsolutePath());
                return f.getAbsolutePath();
            } catch (Exception e) {
                toast("导出失败：" + e.getMessage());
                return null;
            }
        }

        private void toast(final String msg) {
            runOnUiThread(new Runnable() {
                public void run() {
                    android.widget.Toast.makeText(MainActivity.this, msg, android.widget.Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
