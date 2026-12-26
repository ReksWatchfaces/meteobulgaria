package bg.meteobulgaria.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.database.Cursor;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.media.Ringtone;
import android.media.MediaPlayer;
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
import android.location.Location;
import android.location.LocationManager;
import android.location.Geocoder;
import android.location.Address;
import java.util.List;
import java.util.Locale;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView webView;
    private static final int NOTIFICATION_PERMISSION_REQUEST = 4102;
    private Ringtone previewRingtone;
    private MediaPlayer previewPlayer;
    private static final int PICK_ALARM_SOUND = 4105;
    private static final String PREFS = "alarm_settings";
    private static final String CUSTOM_SOUND = "custom_sound_uri";
    private static final int ROAD_LOCATION_PERMISSION = 4110;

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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        }
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        webView.addJavascriptInterface(new AlarmBridge(), "AndroidAlarm");
        webView.addJavascriptInterface(new RoadLocationBridge(), "AndroidRoad");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        setContentView(webView);
        if (state == null) webView.loadUrl("file:///android_asset/index.html");
        else webView.restoreState(state);
    }

    private static String safeSound(String sound) {
        return "notification".equals(sound) || "ringtone".equals(sound) || "custom".equals(sound) || "rooster".equals(sound) || "cuckoo".equals(sound) || "samsung".equals(sound) ? sound : "alarm";
    }

    private static int soundType(String sound) {
        switch (safeSound(sound)) {
            case "notification": return RingtoneManager.TYPE_NOTIFICATION;
            case "ringtone": case "samsung": return RingtoneManager.TYPE_RINGTONE;
            default: return RingtoneManager.TYPE_ALARM;
        }
    }

    private Uri getSamsungMelodyUri() {
        RingtoneManager manager = new RingtoneManager(this);
        manager.setType(RingtoneManager.TYPE_RINGTONE);
        Cursor cursor = null;
        try {
            cursor = manager.getCursor();
            for (int i = 0; cursor != null && i < cursor.getCount(); i++) {
                cursor.moveToPosition(i);
                String title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX);
                if (title != null) {
                    String normalized = title.toLowerCase(Locale.ROOT);
                    if (normalized.contains("over the horizon") || normalized.contains("samsung")) {
                        Uri match = manager.getRingtoneUri(i);
                        if (match != null) return match;
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
    }

    private void createAlarmChannels() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
        String[] sounds = {"alarm", "notification", "ringtone", "rooster", "cuckoo", "samsung"};
        String[] names = {"Стандартна аларма", "Кратко известие", "Мелодия", "Петел", "Кукувица", "Samsung мелодия"};
        for (int i = 0; i < sounds.length; i++) {
            String id = "meteobulgaria_alarm_" + sounds[i] + ("samsung".equals(sounds[i]) ? "_v2" : "");
            if (manager.getNotificationChannel(id) == null) {
                NotificationChannel channel = new NotificationChannel(id, "Аларма – " + names[i], NotificationManager.IMPORTANCE_HIGH);
                channel.setDescription("Звуково известие от МЕТЕО БЪЛГАРИЯ");
                channel.enableVibration(true);
                Uri sound = "rooster".equals(sounds[i]) ? Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.rooster_crow) : "cuckoo".equals(sounds[i]) ? Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.cuckoo_call) : "samsung".equals(sounds[i]) ? getSamsungMelodyUri() : RingtoneManager.getDefaultUri(soundType(sounds[i]));
                if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                channel.setSound(sound, attributes);
                manager.createNotificationChannel(channel);
            }
        }
    }

    private PendingIntent alarmPendingIntent(String label, String sound, double latitude, double longitude) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("alarm_label", label);
        if (latitude >= -90 && latitude <= 90 && longitude >= -180 && longitude <= 180) {
            intent.putExtra("weather_lat", latitude);
            intent.putExtra("weather_lon", longitude);
        }
        String selected = safeSound(sound);
        intent.putExtra("alarm_sound", selected);
        if ("samsung".equals(selected)) {
            intent.putExtra("alarm_channel", "meteobulgaria_alarm_samsung_v2");
            Uri samsungUri = getSamsungMelodyUri();
            if (samsungUri != null) intent.putExtra("alarm_sound_uri", samsungUri.toString());
        }
        if ("custom".equals(selected)) {
            Uri custom = getCustomSoundUri();
            if (custom != null) intent.putExtra("alarm_channel", "meteobulgaria_alarm_custom_" + Integer.toHexString(custom.toString().hashCode()));
        }
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(this, 4103, intent, flags);
    }


    public class RoadLocationBridge {
        @JavascriptInterface public void openTrafficPortal(String url) {
            runOnUiThread(() -> {
                try {
                    Uri target = Uri.parse(url == null ? "" : url);
                    String host = target.getHost() == null ? "" : target.getHost().toLowerCase(Locale.ROOT);
                    boolean allowed = "https".equalsIgnoreCase(target.getScheme()) &&
                            ("traffic.api.bg".equals(host) || "www.google.com".equals(host) || "google.com".equals(host));
                    if (!allowed) target = Uri.parse("https://traffic.api.bg/road-status/");
                    Intent intent = new Intent(Intent.ACTION_VIEW, target);
                    startActivity(intent);
                } catch (Exception ignored) {
                    if (webView != null) webView.evaluateJavascript("window.location.href=" + JSONObject.quote("https://traffic.api.bg/road-status/"), null);
                }
            });
        }
        @JavascriptInterface public void requestRoadLocation() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, ROAD_LOCATION_PERMISSION);
                } else sendRoadLocation();
            });
        }
    }

    private void sendRoadLocation() {
        try {
            LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
            Location best = null;
            for (String provider : lm.getProviders(true)) {
                try {
                    Location candidate = lm.getLastKnownLocation(provider);
                    if (candidate != null && (best == null || candidate.getTime() > best.getTime())) best = candidate;
                } catch (SecurityException ignored) { }
            }
            if (best == null) {
                webView.evaluateJavascript("window.onRoadLocationError && window.onRoadLocationError('no_location')", null);
                return;
            }
            String country = Locale.getDefault().getCountry();
            String place = "";
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(best.getLatitude(), best.getLongitude(), 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);
                    if (address.getCountryCode() != null) country = address.getCountryCode();
                    if (address.getLocality() != null) place = address.getLocality();
                    else if (address.getAdminArea() != null) place = address.getAdminArea();
                }
            } catch (Exception ignored) { }
            org.json.JSONObject data = new org.json.JSONObject();
            data.put("lat", best.getLatitude());
            data.put("lon", best.getLongitude());
            data.put("country", country);
            data.put("place", place);
            webView.evaluateJavascript("window.onRoadLocation && window.onRoadLocation(" + data.toString() + ")", null);
        } catch (Exception e) {
            webView.evaluateJavascript("window.onRoadLocationError && window.onRoadLocationError('permission')", null);
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ROAD_LOCATION_PERMISSION) {
            boolean granted = false;
            for (int result : grantResults) if (result == PackageManager.PERMISSION_GRANTED) granted = true;
            if (granted) sendRoadLocation();
            else if (webView != null) webView.evaluateJavascript("window.onRoadLocationError && window.onRoadLocationError('permission')", null);
        }
    }

    public class AlarmBridge {
        @JavascriptInterface public void pickPhoneSound() {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("audio/*");
            startActivityForResult(pick, PICK_ALARM_SOUND);
        }

        @JavascriptInterface public void previewSound(String sound) {
            runOnUiThread(() -> {
                stopPreviewSound();
                try {
                    if ("rooster".equals(sound) || "cuckoo".equals(sound)) { previewPlayer = MediaPlayer.create(MainActivity.this, "rooster".equals(sound) ? R.raw.rooster_crow : R.raw.cuckoo_call); if (previewPlayer == null) throw new IllegalStateException("Sound unavailable"); previewPlayer.setOnCompletionListener(mp -> stopPreviewSound()); previewPlayer.start(); return; }
                    Uri uri = "custom".equals(sound) ? getCustomSoundUri() : "samsung".equals(sound) ? getSamsungMelodyUri() : RingtoneManager.getDefaultUri(soundType(sound));
                    if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                    previewPlayer = new MediaPlayer();
                    previewPlayer.setDataSource(MainActivity.this, uri);
                    previewPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
                    previewPlayer.setOnPreparedListener(MediaPlayer::start);
                    previewPlayer.setOnCompletionListener(mp -> stopPreviewSound());
                    previewPlayer.prepareAsync();
                } catch (Exception ignored) { stopPreviewSound(); }
            });
        }

        @JavascriptInterface public void pausePreviewSound() {
            runOnUiThread(() -> {
                try { if (previewPlayer != null && previewPlayer.isPlaying()) previewPlayer.pause(); }
                catch (Exception ignored) { }
            });
        }

        @JavascriptInterface public void stopPreviewSound() {
            runOnUiThread(() -> {
                try {
                    if (previewPlayer != null) { previewPlayer.stop(); previewPlayer.release(); previewPlayer = null; }
                } catch (Exception ignored) { previewPlayer = null; }
            });
        }

        @JavascriptInterface public boolean setAlarm(long whenMillis, String label, String sound, double latitude, double longitude) {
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
            String selectedSound = safeSound(sound);
            if ("custom".equals(selectedSound)) {
                Uri customUri = getCustomSoundUri();
                if (customUri == null) return false;
                createCustomAlarmChannel(customUri);
            }
            PendingIntent pending = alarmPendingIntent(safeLabel, selectedSound, latitude, longitude);
            if (Build.VERSION.SDK_INT >= 23) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pending);
            else manager.setExact(AlarmManager.RTC_WAKEUP, whenMillis, pending);
            return true;
        }

        @JavascriptInterface public void cancelAlarm() {
            AlarmManager manager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            manager.cancel(alarmPendingIntent("МЕТЕО БЪЛГАРИЯ", "alarm", 0, 0));
        }
    }

    private Uri getCustomSoundUri() {
        String value = getSharedPreferences(PREFS, MODE_PRIVATE).getString(CUSTOM_SOUND, null);
        return value == null ? null : Uri.parse(value);
    }

    private void createCustomAlarmChannel(Uri soundUri) {
        if (Build.VERSION.SDK_INT < 26) return;
        String id = "meteobulgaria_alarm_custom_" + Integer.toHexString(soundUri.toString().hashCode());
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager.getNotificationChannel(id) == null) {
            AudioAttributes attributes = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
            NotificationChannel channel = new NotificationChannel(id, "Аларма – звук от телефона", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Избран звук от телефона");
            channel.enableVibration(true);
            channel.setSound(soundUri, attributes);
            manager.createNotificationChannel(channel);
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_ALARM_SOUND && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Exception ignored) { }
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(CUSTOM_SOUND, uri.toString()).apply();
            if (webView != null) webView.evaluateJavascript("window.onPhoneSoundPicked && window.onPhoneSoundPicked()", null);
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
