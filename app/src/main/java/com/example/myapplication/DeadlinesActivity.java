package com.example.myapplication;

import android.Manifest;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

public class DeadlinesActivity extends AppCompatActivity {

    private static final int REQUEST_NOTIFICATION_PERMISSION = 101;

    private SharedPreferences prefs;
    private LinearLayout dailyDosContainer;
    private TableLayout tableDeadlines;
    private FloatingActionButton btnAddDailyDo, btnAddDeadline;

    private ArrayList<String> dailyDoKeysList;
    private ArrayList<String> deadlineKeysList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deadlines);

        prefs = getSharedPreferences("DashboardPrefs", Context.MODE_PRIVATE);

        dailyDosContainer = findViewById(R.id.dailyDosContainer);
        tableDeadlines = findViewById(R.id.tableDeadlines);
        btnAddDailyDo = findViewById(R.id.btnAddDailyDo);
        btnAddDeadline = findViewById(R.id.btnAddDeadline);

        checkNotificationPermission();

        loadTrackingStructures();
        renderDailyDosElements();
        renderDeadlineGridMatrix();

        btnAddDailyDo.setOnClickListener(v -> addDailyDoElement());
        btnAddDeadline.setOnClickListener(v -> addDeadlineRowItem());

        setupNavigationListeners();
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATION_PERMISSION);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notifications Allowed!", Toast.LENGTH_SHORT).show();
            } else {
                showPermissionSettingsDialog();
            }
        }
    }

    private void showPermissionSettingsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Notifications Required")
                .setMessage("To receive deadline alerts on your home screen, please toggle Notifications on within App Settings.")
                .setPositiveButton("Open Settings", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                })
                .setNegativeButton("Keep Off", null)
                .show();
    }

    private void cancelNotificationAlarm(String dataPrefKey, String currentIdKey) {
        Intent alarmIntent = new Intent(this, notification.class);
        int uniqueId = (dataPrefKey + currentIdKey).hashCode();

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, uniqueId, alarmIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_NO_CREATE);

        if (pendingIntent != null) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
            }
            pendingIntent.cancel();
        }
    }

    private void loadTrackingStructures() {
        Set<String> savedDailyDos = prefs.getStringSet("daily_do_keys_set", null);
        dailyDoKeysList = new ArrayList<>();
        if (savedDailyDos != null && !savedDailyDos.isEmpty()) {
            dailyDoKeysList.addAll(savedDailyDos);
            dailyDoKeysList.sort(String::compareTo);
        } else {
            for (int i = 1; i <= 4; i++) dailyDoKeysList.add("daily_do_" + i);
            saveKeysToPrefs("daily_do_keys_set", dailyDoKeysList);
        }

        Set<String> savedDeadlines = prefs.getStringSet("deadline_keys_set", null);
        deadlineKeysList = new ArrayList<>();
        if (savedDeadlines != null && !savedDeadlines.isEmpty()) {
            deadlineKeysList.addAll(savedDeadlines);
            deadlineKeysList.sort(String::compareTo);
        } else {
            for (int i = 1; i <= 5; i++) deadlineKeysList.add("row_" + i);
            saveKeysToPrefs("deadline_keys_set", deadlineKeysList);
        }
    }

    private void saveKeysToPrefs(String storageKey, ArrayList<String> list) {
        Set<String> set = new HashSet<>(list);
        prefs.edit().putStringSet(storageKey, set).apply();
    }
    private void renderDailyDosElements() {

        dailyDosContainer.removeAllViews();

        for (int i = 0; i < dailyDoKeysList.size(); i++) {

            final int index = i;
            String primaryKey = dailyDoKeysList.get(i);

            // MAIN HORIZONTAL CONTAINER
            LinearLayout mainLayout = new LinearLayout(this);
            mainLayout.setOrientation(LinearLayout.HORIZONTAL);

            LinearLayout.LayoutParams mainParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            mainParams.setMargins(0, 0, 0, 16);
            mainLayout.setLayoutParams(mainParams);

            // TASK TEXTVIEW
            TextView tv = new TextView(this);

            LinearLayout.LayoutParams tvParams =
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1f
                    );

            tv.setLayoutParams(tvParams);
            tv.setMinimumHeight(150);
            tv.setBackgroundColor(android.graphics.Color.parseColor("#8A56F2"));
            tv.setPadding(30, 30, 30, 30);
            tv.setTextColor(android.graphics.Color.WHITE);
            tv.setTextSize(16);
            tv.setGravity(android.view.Gravity.CENTER_VERTICAL);

            String savedText = prefs.getString(primaryKey, "");

            tv.setText(savedText.trim().isEmpty()
                    ? "Tap & Hold to configure task..."
                    : savedText);

            createSkillIfNotExists(primaryKey, savedText);

            TextView btnPlus = new TextView(this);

            LinearLayout.LayoutParams plusParams =
                    new LinearLayout.LayoutParams(120, 150);

            plusParams.setMargins(8, 0, 8, 0);

            btnPlus.setLayoutParams(plusParams);
            btnPlus.setText("+");
            btnPlus.setTextSize(28);
            btnPlus.setGravity(android.view.Gravity.CENTER);
            btnPlus.setBackgroundColor(
                    android.graphics.Color.parseColor("#4CAF50")
            );
            btnPlus.setTextColor(android.graphics.Color.WHITE);

            TextView btnMinus = new TextView(this);

            LinearLayout.LayoutParams minusParams =
                    new LinearLayout.LayoutParams(120, 150);

            btnMinus.setLayoutParams(minusParams);
            btnMinus.setText("-");
            btnMinus.setTextSize(28);
            btnMinus.setGravity(android.view.Gravity.CENTER);
            btnMinus.setBackgroundColor(
                    android.graphics.Color.parseColor("#F44336")
            );
            btnMinus.setTextColor(android.graphics.Color.WHITE);

            btnPlus.setOnClickListener(v -> {
                updateSkillProgress(primaryKey, 1);
            });

            btnMinus.setOnClickListener(v -> {
                updateSkillProgress(primaryKey, -1);
            });

            tv.setOnLongClickListener(v -> {
                showActionDialog(true, primaryKey, index, tv, null);
                return true;
            });

            mainLayout.addView(tv);
            mainLayout.addView(btnPlus);
            mainLayout.addView(btnMinus);

            dailyDosContainer.addView(mainLayout);
        }
    }
    private void addDailyDoElement() {
        String uniqueKey = "daily_do_" + System.currentTimeMillis();
        dailyDoKeysList.add(uniqueKey);
        saveKeysToPrefs("daily_do_keys_set", dailyDoKeysList);

        prefs.edit()
                .putInt("skill_progress_" + uniqueKey, 0)
                .putString("skill_name_" + uniqueKey, "New Task")
                .apply();

        renderDailyDosElements();
    }

    private void createSkillIfNotExists(String key, String skillName) {

        String finalName =
                skillName.trim().isEmpty()
                        ? "Daily Do's"
                        : skillName;

        if (!prefs.contains("skill_name_" + key)) {

            prefs.edit()
                    .putString("skill_name_" + key, finalName)
                    .putInt("skill_progress_" + key, 0)
                    .apply();
        }
    }

    private void updateSkillProgress(String key, int changeAmount) {

        int currentProgress =
                prefs.getInt("skill_progress_" + key, 0);

        currentProgress += changeAmount;

        if (currentProgress < 0) {
            currentProgress = 0;
        }

        prefs.edit()
                .putInt("skill_progress_" + key, currentProgress)
                .apply();
        }

    private void renderDeadlineGridMatrix() {
        int childCount = tableDeadlines.getChildCount();
        if (childCount > 1) {
            tableDeadlines.removeViews(1, childCount - 1);
        }

        for (int i = 0; i < deadlineKeysList.size(); i++) {
            final int index = i;
            String currentIdKey = deadlineKeysList.get(i);

            TableRow row = new TableRow(this);
            TableRow.LayoutParams lp = new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, TableRow.LayoutParams.WRAP_CONTENT);
            row.setLayoutParams(lp);
            row.setBackgroundColor(android.graphics.Color.parseColor("#E0E0E0"));
            row.setPadding(1, 1, 1, 1);

            TextView tvTask = new TextView(this);
            TableRow.LayoutParams paramsTask = new TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.2f);
            paramsTask.setMargins(1, 1, 1, 1);
            tvTask.setLayoutParams(paramsTask);
            tvTask.setBackgroundColor(android.graphics.Color.WHITE);
            tvTask.setPadding(12, 36, 12, 36);
            tvTask.setTextSize(14);
            tvTask.setTextColor(android.graphics.Color.BLACK);
            tvTask.setGravity(android.view.Gravity.CENTER);

            String savedTask = prefs.getString("task_" + currentIdKey, "");
            tvTask.setText(savedTask.trim().isEmpty() ? "Hold to Edit" : savedTask);

            TextView tvStart = createCalendarTextViewField("start_" + currentIdKey, "—", currentIdKey);
            TextView tvEnd = createCalendarTextViewField("end_" + currentIdKey, "—", currentIdKey);

            View.OnLongClickListener rowLongClick = v -> {
                showActionDialog(false, currentIdKey, index, tvTask, row);
                return true;
            };

            tvTask.setOnLongClickListener(rowLongClick);
            tvStart.setOnLongClickListener(rowLongClick);
            tvEnd.setOnLongClickListener(rowLongClick);

            row.addView(tvTask);
            row.addView(tvStart);
            row.addView(tvEnd);

            tableDeadlines.addView(row);
        }
    }

    private TextView createCalendarTextViewField(String dataPrefKey, String fallBackHint, String currentIdKey) {
        TextView tv = new TextView(this);
        TableRow.LayoutParams params = new TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.9f);
        params.setMargins(1, 1, 1, 1);
        tv.setLayoutParams(params);
        tv.setBackgroundColor(android.graphics.Color.WHITE);
        tv.setPadding(12, 36, 12, 36);
        tv.setTextSize(14);
        tv.setTextColor(android.graphics.Color.BLACK);
        tv.setGravity(android.view.Gravity.CENTER);

        String savedDateTime = prefs.getString(dataPrefKey, "");
        tv.setText(savedDateTime.isEmpty() ? fallBackHint : savedDateTime);

        tv.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePicker = new DatePickerDialog(this, (view, pickedYear, pickedMonth, pickedDay) -> {

                android.app.TimePickerDialog timePicker = new android.app.TimePickerDialog(this, (timeView, pickedHour, pickedMinute) -> {

                    String amPm = (pickedHour >= 12) ? "PM" : "AM";
                    int displayHour = (pickedHour > 12) ? (pickedHour - 12) : (pickedHour == 0 ? 12 : pickedHour);
                    String minuteString = (pickedMinute < 10) ? "0" + pickedMinute : String.valueOf(pickedMinute);

                    String finalizedDateTimeString = (pickedMonth + 1) + "/" + pickedDay + "/" + pickedYear
                            + " " + displayHour + ":" + minuteString + " " + amPm;

                    tv.setText(finalizedDateTimeString);

                    prefs.edit().putString(dataPrefKey, finalizedDateTimeString).apply();

                    prefs.edit()
                            .putInt(dataPrefKey + "_year", pickedYear)
                            .putInt(dataPrefKey + "_month", pickedMonth)
                            .putInt(dataPrefKey + "_day", pickedDay)
                            .putInt(dataPrefKey + "_hour", pickedHour)
                            .putInt(dataPrefKey + "_minute", pickedMinute)
                            .apply();

                    scheduleNotificationAlarm(dataPrefKey, currentIdKey);

                }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false);

                timePicker.show();

            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

            datePicker.show();
        });

        return tv;
    }

    private void addDeadlineRowItem() {
        String generatedRowId = "row_" + System.currentTimeMillis();
        deadlineKeysList.add(generatedRowId);
        saveKeysToPrefs("deadline_keys_set", deadlineKeysList);
        renderDeadlineGridMatrix();
    }

    private void showActionDialog(boolean isDailyDo, String dataKey, int position, TextView targetDisplayView, TableRow rowLayout) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Action");

        CharSequence[] options = {"Edit Text Label", "Delete Item"};

        builder.setItems(options, (dialog, choice) -> {
            if (choice == 0) {
                // EDIT ACTION
                showTextEditPopup(isDailyDo, dataKey, targetDisplayView);
            } else if (choice == 1) {
                // DELETE ACTION
                if (isDailyDo) {
                    // 1. Burahin ang data para sa Daily Do at Pie Chart
                    prefs.edit()
                            .remove(dataKey)
                            .remove("skill_name_" + dataKey)
                            .remove("skill_progress_" + dataKey)
                            .apply();

                    dailyDoKeysList.remove(position);
                    saveKeysToPrefs("daily_do_keys_set", dailyDoKeysList);
                    renderDailyDosElements();
                } else {
                    cancelNotificationAlarm("start_" + dataKey, dataKey);
                    cancelNotificationAlarm("end_" + dataKey, dataKey);
                    prefs.edit()
                            .remove("task_" + dataKey)
                            .remove("start_" + dataKey)
                            .remove("end_" + dataKey)
                            .remove("start_" + dataKey + "_year")
                            .remove("start_" + dataKey + "_month")
                            .remove("start_" + dataKey + "_day")
                            .remove("start_" + dataKey + "_hour")
                            .remove("start_" + dataKey + "_minute")
                            .remove("end_" + dataKey + "_year")
                            .remove("end_" + dataKey + "_month")
                            .remove("end_" + dataKey + "_day")
                            .remove("end_" + dataKey + "_hour")
                            .remove("end_" + dataKey + "_minute")
                            .apply();

                    // 3. I-update ang listahan at i-re-render
                    deadlineKeysList.remove(position);
                    saveKeysToPrefs("deadline_keys_set", deadlineKeysList);
                    renderDeadlineGridMatrix();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    private void showTextEditPopup(
            boolean isDailyDo,
            String dataKey,
            TextView displayTarget
    ) {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        builder.setTitle("Edit Task Content Description");

        final EditText input = new EditText(this);

        input.setPadding(40, 40, 40, 40);

        String existingText =
                prefs.getString(
                        isDailyDo
                                ? dataKey
                                : "task_" + dataKey,
                        ""
                );

        input.setText(existingText);

        input.setSelection(input.getText().length());

        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {

            String updatedText =
                    input.getText()
                            .toString()
                            .trim();

            prefs.edit()
                    .putString(
                            isDailyDo
                                    ? dataKey
                                    : "task_" + dataKey,
                            updatedText
                    )
                    .apply();

            if (isDailyDo) {

                prefs.edit()
                        .putString(
                                "skill_name_" + dataKey,
                                updatedText
                        )
                        .apply();

                displayTarget.setText(
                        updatedText.isEmpty()
                                ? "Tap & Hold to configure task..."
                                : updatedText
                );

            } else {

                displayTarget.setText(
                        updatedText.isEmpty()
                                ? "Hold to Edit"
                                : updatedText
                );

                scheduleNotificationAlarm(
                        "start_" + dataKey,
                        dataKey
                );

                scheduleNotificationAlarm(
                        "end_" + dataKey,
                        dataKey
                );
            }
        });

        builder.setNegativeButton("Cancel", null);

        builder.show();
    }

    private void setupNavigationListeners() {
        ImageView navDashboard = findViewById(R.id.navDashboard);
        ImageView navPieChart = findViewById(R.id.navPieChart);
        ImageView navDeadlines = findViewById(R.id.navDeadlines);
        ImageView navTimer = findViewById(R.id.navTimer); // FIXED: Initialized the 4th navigation element

        navDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(DeadlinesActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });

        navPieChart.setOnClickListener(v -> {
            Intent intent = new Intent(DeadlinesActivity.this, MainActivity2.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });

        navDeadlines.setOnClickListener(v -> {});

        if (navTimer != null) {
            navTimer.setOnClickListener(v -> {
                Intent intent = new Intent(DeadlinesActivity.this, TimerActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            });
        }
    }

    private void scheduleNotificationAlarm(String dataPrefKey, String currentIdKey) {
        String targetDeadlineKey = dataPrefKey;
        if (dataPrefKey.startsWith("start_")) {
            targetDeadlineKey = "end_" + currentIdKey;
        }

        if (!prefs.contains(targetDeadlineKey + "_year")) return;

        try {
            int year = prefs.getInt(targetDeadlineKey + "_year", 0);
            int month = prefs.getInt(targetDeadlineKey + "_month", 0);
            int day = prefs.getInt(targetDeadlineKey + "_day", 0);
            int hour = prefs.getInt(targetDeadlineKey + "_hour", 0);
            int minute = prefs.getInt(targetDeadlineKey + "_minute", 0);

            Calendar targetCalendar = Calendar.getInstance();
            targetCalendar.set(Calendar.YEAR, year);
            targetCalendar.set(Calendar.MONTH, month);
            targetCalendar.set(Calendar.DAY_OF_MONTH, day);
            targetCalendar.set(Calendar.HOUR_OF_DAY, hour);
            targetCalendar.set(Calendar.MINUTE, minute);
            targetCalendar.set(Calendar.SECOND, 0);
            targetCalendar.set(Calendar.MILLISECOND, 0);

            long triggerTime = targetCalendar.getTimeInMillis();
            long currentTime = System.currentTimeMillis();

            String associatedTaskText = prefs.getString("task_" + currentIdKey, "Your task due date is here!");
            String displayTimeLabel = prefs.getString(targetDeadlineKey, "");

            Intent alarmIntent = new Intent(this, notification.class);
            alarmIntent.putExtra("task_title", "Due @ " + displayTimeLabel + ": " + associatedTaskText);

            int uniqueId = (targetDeadlineKey + currentIdKey).hashCode();

            alarmIntent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this, uniqueId, alarmIntent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

            Calendar currentCalendar = Calendar.getInstance();
            if (year == currentCalendar.get(Calendar.YEAR) &&
                    month == currentCalendar.get(Calendar.MONTH) &&
                    day == currentCalendar.get(Calendar.DAY_OF_MONTH) &&
                    hour == currentCalendar.get(Calendar.HOUR_OF_DAY) &&
                    minute == currentCalendar.get(Calendar.MINUTE)) {

                sendBroadcast(alarmIntent);
                return;
            }

            if (triggerTime < currentTime) {
                return;
            }

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (!alarmManager.canScheduleExactAlarms()) {
                        Intent settingsIntent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                        settingsIntent.setData(Uri.fromParts("package", getPackageName(), null));
                        startActivity(settingsIntent);
                        return;
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    AlarmManager.AlarmClockInfo clockInfo = new AlarmManager.AlarmClockInfo(triggerTime, pendingIntent);
                    alarmManager.setAlarmClock(clockInfo, pendingIntent);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                }
            }
        } catch (SecurityException se) {
        } catch (Exception e) {
        }
    }
}