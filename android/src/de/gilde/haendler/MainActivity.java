package de.gilde.haendler;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class MainActivity extends Activity {
    static final String EXTRA_ORACLE = "oracle";
    private static final int REQ_SAVE = 11, REQ_LOAD = 12, REQ_NOTIF = 13;
    private WebView web;
    private boolean pageReady = false, pendingOracle = false;
    private String pendingExport = null;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#1a1024"));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebViewClient(new WebViewClient() {
            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                Uri u = Uri.parse(url);
                if ("file".equals(u.getScheme())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { }
                return true;
            }
            @Override
            public void onPageFinished(WebView v, String url) {
                pageReady = true;
                if (pendingOracle) { pendingOracle = false; startOracle(); }
            }
        });
        setContentView(web);
        pendingOracle = getIntent() != null && getIntent().getBooleanExtra(EXTRA_ORACLE, false);
        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && intent.getBooleanExtra(EXTRA_ORACLE, false)) {
            if (pageReady) startOracle(); else pendingOracle = true;
        }
    }

    private void startOracle() {
        web.postDelayed(new Runnable() {
            @Override public void run() { web.evaluateJavascript("window.appOracle&&window.appOracle()", null); }
        }, 300);
    }

    private void js(final String code) {
        runOnUiThread(new Runnable() {
            @Override public void run() { web.evaluateJavascript(code, null); }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("(window.appBack&&window.appBack())?'yes':'no'", new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String v) {
                if (v == null || !v.contains("yes")) finish();
            }
        });
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (req == REQ_SAVE && pendingExport != null) {
                OutputStream os = getContentResolver().openOutputStream(uri);
                os.write(pendingExport.getBytes("UTF-8"));
                os.close();
                pendingExport = null;
                js("window.appMsg&&window.appMsg('Sicherung als Datei gespeichert.')");
            } else if (req == REQ_LOAD) {
                InputStream is = getContentResolver().openInputStream(uri);
                BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null && sb.length() < 2000000) sb.append(line).append('\n');
                br.close();
                js("window.appRestore&&window.appRestore(" + JSONObject.quote(sb.toString()) + ")");
            }
        } catch (Exception e) {
            js("window.appMsg&&window.appMsg('Die Datei konnte nicht gelesen oder geschrieben werden.')");
        }
    }

    public class Bridge {
        @JavascriptInterface
        public void vibrate(String pattern) {
            try {
                JSONArray a = new JSONArray(pattern);
                long[] p = new long[a.length() + 1];
                p[0] = 0;
                for (int i = 0; i < a.length(); i++) p[i + 1] = a.getLong(i);
                Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                if (v != null && v.hasVibrator()) v.vibrate(p, -1);
            } catch (Exception e) { }
        }

        @JavascriptInterface
        public void copy(String text) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Gilde-Sicherung", text));
        }

        @JavascriptInterface
        public void sync(int streak, String learnedDay) {
            getSharedPreferences(Reminder.PREFS, MODE_PRIVATE).edit()
                .putInt("streak", streak).putString("learned", learnedDay == null ? "" : learnedDay).apply();
        }

        @JavascriptInterface
        public void setReminder(final boolean on, int hour, int minute) {
            getSharedPreferences(Reminder.PREFS, MODE_PRIVATE).edit()
                .putBoolean("on", on).putInt("h", hour).putInt("m", minute).apply();
            Reminder.schedule(MainActivity.this);
            if (on && Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIF);
                    }
                });
            }
        }

        @JavascriptInterface
        public void exportFile(String text, final String name) {
            pendingExport = text;
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("text/plain");
                    i.putExtra(Intent.EXTRA_TITLE, name);
                    try { startActivityForResult(i, REQ_SAVE); } catch (Exception e) {
                        js("window.appMsg&&window.appMsg('Auf diesem Gerät gibt es keinen Dateimanager zum Speichern.')");
                    }
                }
            });
        }

        @JavascriptInterface
        public void importFile() {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("*/*");
                    try { startActivityForResult(i, REQ_LOAD); } catch (Exception e) {
                        js("window.appMsg&&window.appMsg('Auf diesem Gerät gibt es keinen Dateimanager zum Laden.')");
                    }
                }
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] perms, int[] results) {
        if (req == REQ_NOTIF && results.length > 0 && results[0] != PackageManager.PERMISSION_GRANTED) {
            js("window.appMsg&&window.appMsg('Ohne Erlaubnis für Benachrichtigungen kann die Erinnerung nicht erscheinen. Du kannst sie in den Android-Einstellungen der App erlauben.');"
                + "var n=document.getElementById('remnote');if(n)n.textContent='Benachrichtigungen sind für die App ausgeschaltet. Erlaube sie in den Android-Einstellungen.'");
        }
    }
}
