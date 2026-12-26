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

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7,20,38));
        getWindow().setNavigationBarColor(Color.rgb(7,20,38));
        createAlarmChannel();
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

    private void createAlarmChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager.getNotificationChannel("meteobulgaria_alarm") == null) {
                NotificationChannel channel = new NotificationChannel("meteobulgaria_alarm", "Аларми МЕТЕО БЪЛГАРИЯ", NotificationManager.IMPORTANCE_HIGH);
                channel.setDescription("Звукови известия от алармата на МЕТЕО БЪЛГАРИЯ");
                channel.enableVibration(true);
                Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                channel.setSound(sound, new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                manager.createNotificationChannel(channel);
            }
        }
    }

    private PendingIntent alarmPendingIntent(String label) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("alarm_label", label);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(this, 4103, intent, flags);
    }

    public class AlarmBridge {
        @JavascriptInterface public boolean setAlarm(long whenMillis, String label) {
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
            PendingIntent pending = alarmPendingIntent(safeLabel);
            if (Build.VERSION.SDK_INT >= 23) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pending);
            else manager.setExact(AlarmManager.RTC_WAKEUP, whenMillis, pending);
            return true;
        }

        @JavascriptInterface public void cancelAlarm() {
            AlarmManager manager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            manager.cancel(alarmPendingIntent("МЕТЕО БЪЛГАРИЯ"));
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
