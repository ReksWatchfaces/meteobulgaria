package bg.meteobulgaria.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.media.Ringtone;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.graphics.Color;

public class MainActivity extends Activity {
    private WebView webView;
    private static final int NOTIFICATION_PERMISSION_REQUEST = 4102;
    private Ringtone previewRingtone;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7,20,38));
        getWindow().setNavigationBarColor(Color.rgb(7,20,38));
        createAlarmChannels();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST);
        }
        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(7,20,38));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        webView.addJavascriptInterface(new AlarmBridge(), "AndroidAlarm");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        setContentView(webView);
        if (state == null) webView.loadUrl("file:///android_asset/index.html");
        else webView.restoreState(state);
    }

    private static String safeSound(String sound) {
        return "notification".equals(sound) || "ringtone".equals(sound) ? sound : "alarm";
    }

    private static int soundType(String sound) {
        switch (safeSound(sound)) {
            case "notification": return RingtoneManager.TYPE_NOTIFICATION;
            case "ringtone": return RingtoneManager.TYPE_RINGTONE;
            default: return RingtoneManager.TYPE_ALARM;
        }
    }

    private void createAlarmChannels() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
        String[] sounds = {"alarm", "notification", "ringtone"};
        String[] names = {"Стандартна аларма", "Кратко известие", "Мелодия"};
        for (int i = 0; i < sounds.length; i++) {
            String id = "meteobulgaria_alarm_" + sounds[i];
            if (manager.getNotificationChannel(id) == null) {
                NotificationChannel channel = new NotificationChannel(id, "Аларма – " + names[i], NotificationManager.IMPORTANCE_HIGH);
                channel.setDescription("Звуково известие от МЕТЕО БЪЛГАРИЯ");
                channel.enableVibration(true);
                Uri sound = RingtoneManager.getDefaultUri(soundType(sounds[i]));
                if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                channel.setSound(sound, attributes);
                manager.createNotificationChannel(channel);
            }
        }
    }

    private PendingIntent alarmPendingIntent(String label, String sound) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("alarm_label", label);
        intent.putExtra("alarm_sound", safeSound(sound));
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(this, 4103, intent, flags);
    }

    public class AlarmBridge {
        @JavascriptInterface public void previewSound(String sound) {
            runOnUiThread(() -> {
                try {
                    if (previewRingtone != null) previewRingtone.stop();
                    Uri uri = RingtoneManager.getDefaultUri(soundType(sound));
                    if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                    previewRingtone = RingtoneManager.getRingtone(MainActivity.this, uri);
                    if (previewRingtone != null) previewRingtone.play();
                } catch (Exception ignored) { }
            });
        }

        @JavascriptInterface public void stopPreviewSound() {\n            runOnUiThread(() -> {\n                try { if (previewRingtone != null) { previewRingtone.stop(); previewRingtone = null; } }\n                catch (Exception ignored) { }\n            });\n        }\n\n        @JavascriptInterface public boolean setAlarm(long whenMillis, String label, String sound) {
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                runOnUiThread(() -> requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST));
                return false;
            }
            NotificationManager notifications = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (!notifications.areNotificationsEnabled()) {
                runOnUiThread(() -> {
                    Intent settingsIntent = new Intent();
                    if (Build.VERSION.SDK_INT >= 26) {
                        settingsIntent.setAction(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                        settingsIntent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                    } else {
                        settingsIntent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        settingsIntent.setData(Uri.parse("package:" + getPackageName()));
                    }
                    startActivity(settingsIntent);
                });
                return false;
            }

            AlarmManager manager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
                runOnUiThread(() -> {
                    Intent settingsIntent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    settingsIntent.setData(Uri.parse("package:" + getPackageName()));
                    settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(settingsIntent);
                });
                return false;
            }
            String safeLabel = label == null || label.trim().isEmpty() ? "МЕТЕО БЪЛГАРИЯ" : label.trim();
            PendingIntent pending = alarmPendingIntent(safeLabel, sound);
            if (Build.VERSION.SDK_INT >= 23) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pending);
            else manager.setExact(AlarmManager.RTC_WAKEUP, whenMillis, pending);
            return true;
        }

        @JavascriptInterface public void cancelAlarm() {
            AlarmManager manager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            manager.cancel(alarmPendingIntent("МЕТЕО БЪЛГАРИЯ", "alarm"));
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (webView != null) webView.saveState(out);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
