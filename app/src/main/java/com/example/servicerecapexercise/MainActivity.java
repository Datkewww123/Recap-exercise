package com.example.servicerecapexercise;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {

    private MyBoundService myBoundService;
    private boolean isBound = false;
    private TextView tvStatus;

    // Định nghĩa kết nối tới Bound Service
    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            MyBoundService.LocalBinder binder = (MyBoundService.LocalBinder) service;
            myBoundService = binder.getService();
            isBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
            isBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Xin quyền thông báo cho thiết bị Android 13 trở lên
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
        }

        Button btnBackground = findViewById(R.id.btnBackground);
        Button btnForeground = findViewById(R.id.btnForeground);
        Button btnBind = findViewById(R.id.btnBind);
        tvStatus = findViewById(R.id.tvStatus);

        // 1. Chạy AsyncTask
        btnBackground.setOnClickListener(v -> {
            new MyAsyncTask(progress -> {
                tvStatus.setText("AsyncTask Progress: " + progress);
            }).execute();
        });

        // 2. Chạy Foreground Service
        btnForeground.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MyForegroundService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
            tvStatus.setText("Status: Foreground Service Started");
        });

        // 3. Kết nối / Lấy dữ liệu từ Bound Service
        btnBind.setOnClickListener(v -> {
            if (isBound) {
                int count = myBoundService.getCurrentCount();
                tvStatus.setText("Dữ liệu từ Bound Service: " + count);
            } else {
                Intent intent = new Intent(MainActivity.this, MyBoundService.class);
                bindService(intent, connection, Context.BIND_AUTO_CREATE);
                tvStatus.setText("Status: Connected! Click again to get Count.");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
    }
}