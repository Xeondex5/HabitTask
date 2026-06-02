package com.example.myapplication;

import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;
import android.widget.EditText;

public class TimerActivity extends AppCompatActivity {

    EditText editHour, editMinute, editSecond;

    Button btnPlay, btnStop, btnReset;

    Handler handler = new Handler();

    int hours, minutes, seconds;

    boolean isRunning = false;

    Runnable runnable = new Runnable() {
        @Override
        public void run() {

            if (isRunning) {

                if (seconds > 0) {
                    seconds--;
                } else {

                    if (minutes > 0) {
                        minutes--;
                        seconds = 59;

                    } else if (hours > 0) {
                        hours--;
                        minutes = 59;
                        seconds = 59;

                    } else {
                        isRunning = false;
                    }
                }

                updateTimer();

                handler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        editHour = findViewById(R.id.editHour);
        editMinute = findViewById(R.id.editMinute);
        editSecond = findViewById(R.id.editSecond);

        btnPlay = findViewById(R.id.btnPlay);
        btnStop = findViewById(R.id.btnStop);
        btnReset = findViewById(R.id.btnReset);

        btnPlay.setOnClickListener(v -> {

            hours = getValue(editHour);
            minutes = getValue(editMinute);
            seconds = getValue(editSecond);

            isRunning = true;

            handler.post(runnable);
        });

        btnStop.setOnClickListener(v -> {
            isRunning = false;
        });

        btnReset.setOnClickListener(v -> {

            isRunning = false;

            hours = 0;
            minutes = 0;
            seconds = 0;

            updateTimer();
        });
    }

    private int getValue(EditText editText) {

        String text = editText.getText().toString();

        if (text.isEmpty()) {
            return 0;
        }

        return Integer.parseInt(text);
    }

    private void updateTimer() {

        editHour.setText(String.format("%02d", hours));
        editMinute.setText(String.format("%02d", minutes));
        editSecond.setText(String.format("%02d", seconds));
    }
}