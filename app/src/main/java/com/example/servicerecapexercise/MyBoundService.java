package com.example.servicerecapexercise;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyBoundService extends Service {
    private final IBinder binder = new LocalBinder();
    private int currentCount = 0;
    private ExecutorService executorService;
    private boolean isRunning = true;

    public class LocalBinder extends Binder {
        public MyBoundService getService() {
            return MyBoundService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        executorService = Executors.newSingleThreadExecutor();

        // Luồng chạy ngầm tăng biến đếm liên tục mỗi giây
        executorService.execute(() -> {
            while (isRunning) {
                try {
                    Thread.sleep(1000);
                    currentCount++;
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
    }

    public int getCurrentCount() {
        return currentCount;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isRunning = false;
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }
}