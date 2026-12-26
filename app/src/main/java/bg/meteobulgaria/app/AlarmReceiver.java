package bg.meteobulgaria.app;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.database.Cursor;
import android.content.ContentUris;
import android.provider.MediaStore;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.location.Location;
import android.location.LocationManager;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.json.JSONObject;

public class AlarmReceiver extends BroadcastReceiver {
    private static String safeSound(String sound) {
        return "notification".equals(sound) || "ringtone".equals(sound) || "custom".equals(sound) || "rooster".equals(sound) || "cuckoo".equals(sound) || "samsung".equals(sound) ? sound : "alarm";
    }

    private static Uri getSamsungMelodyUri(Context context) {
        Cursor cursor = null;
        try {
            String[] projection = {MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE};
            cursor = context.getContentResolver().query(MediaStore.Audio.Media.INTERNAL_CONTENT_URI, projection, null, null, MediaStore.Audio.Media.TITLE + " ASC");
            while (cursor != null && cursor.moveToNext()) {
                String title = cursor.getString(1);
                if (title != null) {
                    String normalized = title.toLowerCase(Locale.ROOT);
                    if (normalized.contains("over the horizon") || normalized.contains("samsung")) {
                        long id = cursor.getLong(0);
                        return ContentUris.withAppendedId(MediaStore.Audio.Media.INTERNAL_CONTENT_URI, id);
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
    }

    private static String weatherCondition(int code, boolean english) {
        if (code == 0) return english ? "Clear" : "Ясно";
        if (code <= 2) return english ? "Partly cloudy" : "Променлива облачност";
        if (code == 3) return english ? "Cloudy" : "Облачно";
        if (code == 45 || code == 48) return english ? "Fog" : "Мъгла";
        if (code >= 51 && code <= 67) return english ? "Rain" : "Дъжд";
        if (code >= 71 && code <= 77) return english ? "Snow" : "Сняг";
        if (code >= 80 && code <= 82) return english ? "Rain showers" : "Валежи";
        if (code >= 85 && code <= 86) return english ? "Snow showers" : "Снеговалежи";
        if (code >= 95) return english ? "Thunderstorm" : "Гръмотевична буря";
        return english ? "Current weather" : "Текущо време";
    }

    @Override public void onReceive(Context context, Intent intent) {
        final PendingResult pendingResult = goAsync();
        final Context app = context.getApplicationContext();
        final Intent alarmIntent = intent;

        // Show the alarm immediately. Weather lookup runs afterwards and updates
        // the same notification, so a slow network cannot suppress the alarm.
        try {
            if (Build.VERSION.SDK_INT < 33 || app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                String immediateLabel = alarmIntent.getStringExtra("alarm_label");
                if (immediateLabel == null || immediateLabel.trim().isEmpty()) immediateLabel = "МЕТЕО БЪЛГАРИЯ";
                String immediateChannel = alarmIntent.getStringExtra("alarm_channel");
                if (immediateChannel == null || immediateChannel.isEmpty()) immediateChannel = "meteobulgaria_alarm_" + safeSound(alarmIntent.getStringExtra("alarm_sound")) + ("samsung".equals(safeSound(alarmIntent.getStringExtra("alarm_sound"))) ? "_v2" : "");
                NotificationManager immediateManager = (NotificationManager) app.getSystemService(Context.NOTIFICATION_SERVICE);
                Intent openApp = new Intent(app, MainActivity.class);
                openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                int openFlags = PendingIntent.FLAG_UPDATE_CURRENT;
                if (Build.VERSION.SDK_INT >= 23) openFlags |= PendingIntent.FLAG_IMMUTABLE;
                PendingIntent openPending = PendingIntent.getActivity(app, 4104, openApp, openFlags);
                Notification.Builder immediate = Build.VERSION.SDK_INT >= 26
                        ? new Notification.Builder(app, immediateChannel) : new Notification.Builder(app);
                Locale immediateLocale = Locale.getDefault();
                SimpleDateFormat immediateDateFormat = new SimpleDateFormat("EEEE, d MMMM · HH:mm", immediateLocale);
                immediateDateFormat.setTimeZone(TimeZone.getDefault());
                String immediateDateTime = immediateDateFormat.format(new Date());
                String immediateDateLabel = "en".equalsIgnoreCase(immediateLocale.getLanguage()) ? "Date and time: " : "Дата и час: ";
                immediate.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                        .setContentTitle("⏰ " + immediateLabel)
                        .setContentText(immediateDateLabel + immediateDateTime)
                        .setAutoCancel(false)
                        .setOngoing(true)
                        .setVisibility(Notification.VISIBILITY_PUBLIC)
                        .setCategory(Notification.CATEGORY_ALARM)
                        .setPriority(Notification.PRIORITY_MAX)
                        .setContentIntent(openPending);
                immediateManager.notify(4103, immediate.build());
            }
        } catch (Exception ignored) { }

        new Thread(() -> {
            try {
                String label = alarmIntent.getStringExtra("alarm_label");
                if (label == null || label.trim().isEmpty()) label = "МЕТЕО БЪЛГАРИЯ";
                Locale userLocale = Locale.getDefault();
                boolean english = "en".equalsIgnoreCase(userLocale.getLanguage());
                TimeZone weatherZone = TimeZone.getDefault();
                String dateLabel = english ? "Date and time" : "Дата и час";
                String feelsLabel = english ? "Feels like" : "Усеща се като";
                String weatherText = "";
                String title = "⏰ " + label;
                double lat = alarmIntent.getDoubleExtra("weather_lat", 999);
                double lon = alarmIntent.getDoubleExtra("weather_lon", 999);

                try {
                    if (app.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                            app.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        LocationManager lm = (LocationManager) app.getSystemService(Context.LOCATION_SERVICE);
                        Location best = null;
                        for (String provider : lm.getProviders(true)) {
                            try {
                                Location candidate = lm.getLastKnownLocation(provider);
                                if (candidate != null && (best == null || candidate.getTime() > best.getTime())) best = candidate;
                            } catch (SecurityException ignored) { }
                        }
                        if (best != null && System.currentTimeMillis() - best.getTime() < 6L * 60L * 60L * 1000L) {
                            lat = best.getLatitude();
                            lon = best.getLongitude();
                        }
                    }
                } catch (Exception ignored) { }

                double temp = Double.NaN, feels = Double.NaN, rain = 0, wind = 0;
                int weatherCode = -1;
                if (lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180) {
                    HttpURLConnection connection = null;
                    try {
                        String endpoint = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
                                + "&current=temperature_2m,apparent_temperature,precipitation,wind_speed_10m,weather_code&timezone=auto";
                        connection = (HttpURLConnection) new URL(endpoint).openConnection();
                        connection.setConnectTimeout(6000);
                        connection.setReadTimeout(6000);
                        connection.setRequestMethod("GET");
                        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) response.append(line);
                        reader.close();
                        JSONObject root = new JSONObject(response.toString());
                        String zone = root.optString("timezone", "");
                        if (!zone.isEmpty()) weatherZone = TimeZone.getTimeZone(zone);
                        JSONObject current = root.getJSONObject("current");
                        temp = current.optDouble("temperature_2m", Double.NaN);
                        feels = current.optDouble("apparent_temperature", temp);
                        rain = current.optDouble("precipitation", 0);
                        wind = current.optDouble("wind_speed_10m", 0);
                        weatherCode = current.optInt("weather_code", -1);
                    } catch (Exception ignored) {
                    } finally {
                        if (connection != null) connection.disconnect();
                    }
                }

                SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM · HH:mm", userLocale);
                dateFormat.setTimeZone(weatherZone);
                String dateTimeText = dateLabel + ": " + dateFormat.format(new Date());
                StringBuilder details = new StringBuilder(dateTimeText);
                if (!Double.isNaN(temp)) {
                    title = "⏰ " + label + " · " + Math.round(temp) + "°C";
                    details.append("\n").append(weatherCondition(weatherCode, english));
                    details.append("\n🌡️ ").append(Math.round(temp)).append("°C · ").append(feelsLabel).append(" ").append(Math.round(feels)).append("°C");
                    String advice;
                    if (english) {
                        if (feels <= 0) advice = "Wear a heavy winter coat, hat, scarf and gloves.";
                        else if (feels <= 8) advice = "Wear a warm coat, sweater and closed shoes.";
                        else if (feels <= 15) advice = "A jacket or sweatshirt and long trousers are suitable.";
                        else if (feels <= 22) advice = "A light jacket or cardigan may be enough.";
                        else advice = "Choose light, breathable clothing.";
                        if (rain >= 0.2) advice += " Take an umbrella or raincoat.";
                        if (wind >= 30) advice += " Strong wind: choose a windproof jacket.";
                        details.append("\n👕 Clothing: ").append(advice);
                        details.append("\n🌧️ Precipitation: ").append(String.format(Locale.US, "%.1f", rain)).append(" mm · 💨 Wind: ").append(Math.round(wind)).append(" km/h");
                    } else {
                        if (feels <= 0) advice = "Облечи дебело зимно яке, шапка, шал и ръкавици.";
                        else if (feels <= 8) advice = "Облечи топло яке, пуловер и затворени обувки.";
                        else if (feels <= 15) advice = "Подходящи са яке или суитшърт и дълъг панталон.";
                        else if (feels <= 22) advice = "Леко яке или жилетка може да са достатъчни.";
                        else advice = "Избери леки, дишащи дрехи.";
                        if (rain >= 0.2) advice += " Вземи чадър или дъждобран.";
                        if (wind >= 30) advice += " Има силен вятър – предпочети ветроустойчиво яке.";
                        details.append("\n👕 Облекло: ").append(advice);
                        details.append("\n🌧️ Валежи: ").append(String.format(Locale.US, "%.1f", rain)).append(" mm · 💨 Вятър: ").append(Math.round(wind)).append(" km/h");
                    }
                } else {
                    details.append("\n").append(english ? "Open METEO BULGARIA for the latest local forecast." : "Отвори МЕТЕО БЪЛГАРИЯ за актуалната местна прогноза.");
                }
                weatherText = details.toString();

                NotificationManager manager = (NotificationManager) app.getSystemService(Context.NOTIFICATION_SERVICE);
                String soundChoice = safeSound(alarmIntent.getStringExtra("alarm_sound"));
                String channelId = alarmIntent.getStringExtra("alarm_channel");
                if (channelId == null || channelId.isEmpty()) channelId = "meteobulgaria_alarm_" + soundChoice + ("samsung".equals(soundChoice) ? "_v2" : "");
                if (Build.VERSION.SDK_INT >= 33 && app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
                Intent open = new Intent(app, MainActivity.class);
                open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                int flags = PendingIntent.FLAG_UPDATE_CURRENT;
                if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
                PendingIntent contentIntent = PendingIntent.getActivity(app, 4104, open, flags);
                Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                        ? new Notification.Builder(app, channelId) : new Notification.Builder(app);
                builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                        .setContentTitle(title)
                        .setContentText(weatherText)
                        .setStyle(new Notification.BigTextStyle().bigText(weatherText))
                        .setAutoCancel(false)
                        .setOngoing(true)
                        .setVisibility(Notification.VISIBILITY_PUBLIC)
                        .setShowWhen(true)
                        .setContentIntent(contentIntent)
                        .setCategory(Notification.CATEGORY_ALARM)
                        .setPriority(Notification.PRIORITY_MAX)
                        .setVibrate(new long[]{0, 700, 350, 700});
                if (Build.VERSION.SDK_INT < 26) {
                    Uri sound = "rooster".equals(soundChoice) ? Uri.parse("android.resource://" + app.getPackageName() + "/" + R.raw.rooster_crow) : "cuckoo".equals(soundChoice) ? Uri.parse("android.resource://" + app.getPackageName() + "/" + R.raw.cuckoo_call) : "samsung".equals(soundChoice) ? getSamsungMelodyUri(app) : RingtoneManager.getDefaultUri("ringtone".equals(soundChoice) ? RingtoneManager.TYPE_RINGTONE : "notification".equals(soundChoice) ? RingtoneManager.TYPE_NOTIFICATION : RingtoneManager.TYPE_ALARM);
                    if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                    builder.setSound(sound);
                }
                manager.notify(4103, builder.build());
            } catch (Exception ignored) {
            } finally {
                pendingResult.finish();
            }
        }).start();
    }
}
