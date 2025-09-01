
package com.mbyn.chamedoon;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class AlarmReceiver extends BroadcastReceiver {

    public static final String EXTRA_TRIP_NAME = "TRIP_NAME";
    public static final String EXTRA_TRIP_ID = "TRIP_ID";
    private static final String CHANNEL_ID = "TRIP_ALARM_CHANNEL";

    @Override
    public void onReceive(Context context, Intent intent) {
        String tripName = intent.getStringExtra(EXTRA_TRIP_NAME);
        String tripId = intent.getStringExtra(EXTRA_TRIP_ID);

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Trip Alarm Channel";
            String description = "Channel for trip reminder alarms";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("یادآور سفر: " + tripName)
                .setContentText("فردا سفر شما به " + tripName + " شروع می‌شود!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);


        notificationManager.notify(tripId.hashCode(), builder.build());
    }
}