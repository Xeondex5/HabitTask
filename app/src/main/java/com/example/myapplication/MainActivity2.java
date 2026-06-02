package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.Map;

public class MainActivity2 extends AppCompatActivity {

    private PieChart pieChart;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        prefs = getSharedPreferences(
                "DashboardPrefs",
                Context.MODE_PRIVATE
        );

        pieChart = findViewById(R.id.pieChart);

        setupNavigationListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();

        updatePieChart();
    }

    private void setupNavigationListeners() {

        ImageView navDashboard =
                findViewById(R.id.navDashboard);

        ImageView navPieChart =
                findViewById(R.id.navPieChart);

        ImageView navDeadlines =
                findViewById(R.id.navDeadlines);

        ImageView navTimer =
                findViewById(R.id.navTimer);

        navDashboard.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity2.this,
                            MainActivity.class
                    );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            );

            startActivity(intent);
        });

        navPieChart.setOnClickListener(v -> {});

        navDeadlines.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity2.this,
                            DeadlinesActivity.class
                    );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            );

            startActivity(intent);
        });

        if (navTimer != null) {

            navTimer.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                MainActivity2.this,
                                TimerActivity.class
                        );

                intent.addFlags(
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                );

                startActivity(intent);
            });
        }
    }

    private void updatePieChart() {

        ArrayList<PieEntry> entries =
                new ArrayList<>();

        Map<String, ?> allPrefs = prefs.getAll();

        for (Map.Entry<String, ?> entry : allPrefs.entrySet()) {

            String key = entry.getKey();

            if (key.startsWith("skill_progress_")) {

                String uniqueKey =
                        key.replace("skill_progress_", "");

                int progress =
                        prefs.getInt(key, 0);

                String skillName =
                        prefs.getString(
                                "skill_name_" + uniqueKey,
                                "Skill"
                        );

                if (skillName.trim().isEmpty()) {
                    skillName = "Unnamed Skill";
                }

                if (progress > 0) {

                    entries.add(
                            new PieEntry(
                                    progress,
                                    skillName
                            )
                    );
                }
            }
        }

        PieDataSet dataSet =
                new PieDataSet(
                        entries,
                        "Daily Do Progress"
                );

        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);

        dataSet.setValueTextSize(16f);
        dataSet.setValueTextColor(Color.BLACK);

        PieData data = new PieData(dataSet);

        pieChart.setData(data);

        pieChart.getDescription().setEnabled(false);

        pieChart.setCenterText("Skill Progress");
        pieChart.setCenterTextSize(18f);

        pieChart.setEntryLabelColor(Color.BLACK);
        pieChart.setEntryLabelTextSize(12f);

        pieChart.animateY(1000);

        pieChart.invalidate();
    }
}