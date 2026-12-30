package com.warmup.tiktokwarmup;

import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {

    private TextView timerText, sessionsText, statusText;
    private Button startButton, stopButton;
    private long startTime = 0;
    private boolean running = false;
    private int sessions = 0;
    private int totalMinutes = 0;
    private SharedPreferences prefs;
    private android.os.Handler handler = new android.os.Handler();

    private int bg = Color.rgb(16,16,20);
    private int panel = Color.rgb(29,29,36);
    private int pink = Color.rgb(254,44,85);

    private Runnable ticker = new Runnable() {
        @Override public void run() {
            if (running) {
                long seconds = (SystemClock.elapsedRealtime() - startTime) / 1000;
                timerText.setText(format(seconds));
                handler.postDelayed(this, 1000);
            }
        }
    };

    private String format(long seconds) {
        return String.format(java.util.Locale.US, "%02d:%02d:%02d",
                seconds / 3600, (seconds / 60) % 60, seconds % 60);
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(28);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void updateStats() {
        sessionsText.setText("Сессий завершено: " + sessions +
                "\nВсего минут: " + totalMinutes);
        prefs.edit().putInt("sessions", sessions)
                .putInt("minutes", totalMinutes).apply();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("warmup", MODE_PRIVATE);
        sessions = prefs.getInt("sessions", 0);
        totalMinutes = prefs.getInt("minutes", 0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 35, 24, 24);
        root.setBackgroundColor(bg);

        TextView title = text("TikTok WarmUp", 28, Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = text("Твой помощник по активности", 14,
                Color.LTGRAY);
        subtitle.setPadding(0, 8, 0, 30);
        root.addView(subtitle);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(20, 30, 20, 30);
        card.setBackground(rounded(panel));

        TextView label = text("ТЕКУЩАЯ СЕССИЯ", 13, Color.LTGRAY);
        card.addView(label);

        timerText = text("00:00:00", 42, Color.WHITE);
        timerText.setTypeface(null, Typeface.BOLD);
        timerText.setPadding(0, 20, 0, 20);
        card.addView(timerText);

        statusText = text("Сессия не начата", 14, Color.LTGRAY);
        card.addView(statusText);

        root.addView(card);

        startButton = new Button(this);
        startButton.setText("НАЧАТЬ СЕССИЮ");
        startButton.setTextColor(Color.WHITE);
        startButton.setBackground(rounded(pink));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                -1, 60);
        bp.setMargins(0, 25, 0, 12);
        root.addView(startButton, bp);

        stopButton = new Button(this);
        stopButton.setText("ЗАВЕРШИТЬ СЕССИЮ");
        stopButton.setEnabled(false);
        root.addView(stopButton, new LinearLayout.LayoutParams(-1, 55));

        TextView statsTitle = text("ТВОЯ СТАТИСТИКА", 18, Color.WHITE);
        statsTitle.setTypeface(null, Typeface.BOLD);
        statsTitle.setPadding(0, 35, 0, 15);
        root.addView(statsTitle);

        sessionsText = text("", 16, Color.LTGRAY);
        sessionsText.setPadding(18, 20, 18, 20);
        sessionsText.setBackground(rounded(panel));
        root.addView(sessionsText);
        updateStats();

        TextView note = text(
                "Прогресс сохраняется на устройстве. " +
                "Приложение не выполняет автоматические действия в TikTok.",
                12, Color.GRAY);
        note.setPadding(4, 25, 4, 0);
        root.addView(note);

        startButton.setOnClickListener(v -> {
            if (!running) {
                running = true;
                startTime = SystemClock.elapsedRealtime();
                statusText.setText("Сессия идёт");
                startButton.setEnabled(false);
                stopButton.setEnabled(true);
                handler.post(ticker);
            }
        });

        stopButton.setOnClickListener(v -> {
            if (running) {
                long seconds = (SystemClock.elapsedRealtime() - startTime) / 1000;
                totalMinutes += (int)(seconds / 60);
                sessions++;
                running = false;
                handler.removeCallbacks(ticker);
                timerText.setText(format(seconds));
                statusText.setText("Сессия завершена!");
                startButton.setEnabled(true);
                stopButton.setEnabled(false);
                updateStats();
            }
        });

        setContentView(root);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(ticker);
        super.onDestroy();
    }
}
