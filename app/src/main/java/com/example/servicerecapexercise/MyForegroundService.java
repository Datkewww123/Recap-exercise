package com.example.servicerecapexercise;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyForegroundService extends Service {
    private static final String CHANNEL_ID = "ForegroundServiceChannel";
    private ExecutorService executorService;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        executorService = Executors.newSingleThreadExecutor();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Tạo Notification ban đầu để kích hoạt Foreground
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Foreground Service")
                .setContentText("Service đang chuẩn bị...")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build();

        startForeground(1, notification);

        // Chạy tác vụ đếm số bất đồng bộ bằng Executor thay cho Coroutines
        executorService.execute(() -> {
            NotificationManager manager = getSystemService(NotificationManager.class);
            for (int i = 1; i <= 10; i++) {
                try {
                    Thread.sleep(1000);

                    // Cập nhật nội dung Notification liên tục
                    Notification updatedNotification = new NotificationCompat.Builder(this, CHANNEL_ID)
                            .setContentTitle("Foreground Service")
                            .setContentText("Đang đếm: " + i)
                            .setSmallIcon(android.R.drawable.ic_dialog_info)
                            .build();

                    if (manager != null) {
                        manager.notify(1, updatedNotification);
                    }
                } catch (InterruptedException e) {
                    break;
                }
            }
            stopSelf(); // Tự động dừng service khi đếm xong
        });

        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Foreground Service Channel",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }
}