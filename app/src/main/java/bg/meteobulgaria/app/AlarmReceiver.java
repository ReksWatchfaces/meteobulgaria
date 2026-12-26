package bg.meteobulgaria.app;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import java.net.HttpURLConnection;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.json.JSONObject;
import android.os.Build;
import android.location.Location;
import android.location.LocationManager;
import android.Manifest;

public class AlarmReceiver extends BroadcastReceiver {
    private static String safeSound(String sound) {
        return "notification".equals(sound) || "ringtone".equals(sound) ? sound : "alarm";
    }

    @Override public void onReceive(Context context, Intent intent) {
        final PendingResult pendingResult = goAsync();
        final Context app = context.getApplicationContext();
        final Intent alarmIntent = intent;
        new Thread(() -> {
            try {
                String label = alarmIntent.getStringExtra("alarm_label");
                if (label == null || label.trim().isEmpty()) label = "МЕТЕО БЪЛГАРИЯ";
                Locale userLocale = Locale.getDefault();
                boolean english = "en".equalsIgnoreCase(userLocale.getLanguage());
                String dateTimeText = new SimpleDateFormat("EEEE, d MMMM · HH:mm", userLocale).format(new Date());
                String weatherText = dateTimeText + "\nВиж прогнозата в МЕТЕО БЪЛГАРИЯ.";
                String title = "⏰ " + label;
                double lat = alarmIntent.getDoubleExtra("weather_lat", 999);
                double lon = alarmIntent.getDoubleExtra("weather_lon", 999);
                try {
                    if (app.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || app.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        LocationManager lm = (LocationManager) app.getSystemService(Context.LOCATION_SERVICE);
                        Location best = null;
                        for (String provider : lm.getProviders(true)) {
                            try { Location candidate = lm.getLastKnownLocation(provider); if (candidate != null && (best == null || candidate.getTime() > best.getTime())) best = candidate; } catch (SecurityException ignored) { }
                        }
                        if (best != null) { lat = best.getLatitude(); lon = best.getLongitude(); }
                    }
                } catch (Exception ignored) { }
                if (lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180) {
                    try {
                        String endpoint = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
                                + "&current=temperature_2m,apparent_temperature,precipitation,wind_speed_10m&timezone=auto";
                        HttpURLConnection connection = (HttpURLConnection) new URL(endpoint).openConnection();
                        connection.setConnectTimeout(5000);
                        connection.setReadTimeout(5000);
                        connection.setRequestMethod("GET");
                        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) response.append(line);
                        reader.close();
                        connection.disconnect();
                        JSONObject current = new JSONObject(response.toString()).getJSONObject("current");
                        double temp = current.optDouble("temperature_2m", Double.NaN);
                        double feels = current.optDouble("apparent_temperature", temp);
                        double rain = current.optDouble("precipitation", 0);
                        double wind = current.optDouble("wind_speed_10m", 0);
                        if (!Double.isNaN(temp)) {
                            title = "⏰ " + label + " · " + Math.round(temp) + "°C";
                            String advice;
                            if (english) {
                                if (feels <= 0) advice = "Wear a heavy winter coat, hat, scarf and gloves.";
                                else if (feels <= 8) advice = "Wear a warm coat, sweater and closed shoes.";
                                else if (feels <= 15) advice = "A jacket or sweatshirt and long trousers are suitable.";
                                else if (feels <= 22) advice = "A light jacket or cardigan may be enough.";
                                else advice = "Choose light, breathable clothing.";
                                if (rain >= 0.2) advice += " Take an umbrella or raincoat.";
                                if (wind >= 30) advice += " Strong wind: choose a windproof jacket.";
                            } else {
                                if (feels <= 0) advice = "Облечи дебело зимно яке, шапка, шал и ръкавици.";
                                else if (feels <= 8) advice = "Облечи топло яке, пуловер и затворени обувки.";
                                else if (feels <= 15) advice = "Подходящи са яке или суитшърт и дълъг панталон.";
                                else if (feels <= 22) advice = "Леко яке или жилетка може да са достатъчни.";
                                else advice = "Избери леки, дишащи дрехи.";
                                if (rain >= 0.2) advice += " Вземи чадър или дъждобран.";
                                if (wind >= 30) advice += " Има силен вятър – предпочети ветроустойчиво яке.";
                            }
                            weatherText = dateTimeText + "\nУсеща се като " + Math.round(feels) + "°C. " + advice;
                        }
                    } catch (Exception ignored) { }
                }
                NotificationManager manager = (NotificationManager) app.getSystemService(Context.NOTIFICATION_SERVICE);
                String soundChoice = safeSound(alarmIntent.getStringExtra("alarm_sound"));
                String channelId = alarmIntent.getStringExtra("alarm_channel");
                if (channelId == null || channelId.isEmpty()) channelId = "meteobulgaria_alarm_" + soundChoice;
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
                        .setAutoCancel(true)
                        .setContentIntent(contentIntent)
                        .setCategory(Notification.CATEGORY_ALARM)
                        .setPriority(Notification.PRIORITY_MAX)
                        .setVibrate(new long[]{0, 700, 350, 700});
                if (Build.VERSION.SDK_INT < 26) {
                    Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                    if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                    builder.setSound(sound);
                }
                manager.notify(4103, builder.build());
            } catch (Exception ignored) {
            } finally {
                pendingResult.finish();
            }
        }).start();
    }}