package com.example.servicerecapexercise;

import android.os.AsyncTask;
import android.util.Log;

public class MyAsyncTask extends AsyncTask<Void, Integer, String> {

    // Interface để gửi kết quả về cho Activity cập nhật UI
    public interface OnProgressListener {
        void onProgressUpdate(int progress);
    }

    private OnProgressListener listener;

    public MyAsyncTask(OnProgressListener listener) {
        this.listener = listener;
    }

    @Override
    protected String doInBackground(Void... voids) {
        for (int i = 1; i <= 5; i++) {
            try {
                Thread.sleep(1000); // Giả lập tác vụ nặng
                publishProgress(i);
                Log.d("AsyncTask", "Counting: " + i);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        return "AsyncTask Finished!";
    }

    @Override
    protected void onProgressUpdate(Integer... values) {
        super.onProgressUpdate(values);
        if (listener != null) {
            listener.onProgressUpdate(values[0]);
        }
    }
}