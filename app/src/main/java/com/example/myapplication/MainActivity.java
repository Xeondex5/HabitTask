package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.imageview.ShapeableImageView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final int IMAGE_PICK_CODE = 1000;
    private SharedPreferences sharedPreferences;

    private ShapeableImageView profileImage;
    private EditText etAllowance, etGoalNotes, etNewItemName, etNewItemPrice;
    private TextView tvSavings;
    private LinearLayout llExpensesContainer;
    private GridLayout calendarGrid;

    private int displayYear, displayMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences("DashboardPrefs", Context.MODE_PRIVATE);

        profileImage      = findViewById(R.id.profileImage);
        etAllowance       = findViewById(R.id.etAllowance);
        tvSavings         = findViewById(R.id.tvSavings);
        etGoalNotes       = findViewById(R.id.etGoalNotes);
        llExpensesContainer = findViewById(R.id.llExpensesContainer);
        etNewItemName     = findViewById(R.id.etNewItemName);
        etNewItemPrice    = findViewById(R.id.etNewItemPrice);
        calendarGrid      = findViewById(R.id.calendarGrid);

        TextView tvPrevMonth = findViewById(R.id.tvPrevMonth);
        TextView tvNextMonth = findViewById(R.id.tvNextMonth);
        TextView tvMonthLabel = findViewById(R.id.tvMonthLabel);

        Calendar today = Calendar.getInstance();
        displayYear  = today.get(Calendar.YEAR);
        displayMonth = today.get(Calendar.MONTH);

        if (tvPrevMonth != null) {
            tvPrevMonth.setOnClickListener(v -> {
                displayMonth--;
                if (displayMonth < 0) { displayMonth = 11; displayYear--; }
                buildCalendar(tvMonthLabel);
            });
        }
        if (tvNextMonth != null) {
            tvNextMonth.setOnClickListener(v -> {
                displayMonth++;
                if (displayMonth > 11) { displayMonth = 0; displayYear++; }
                buildCalendar(tvMonthLabel);
            });
        }

        etNewItemPrice.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                String name  = etNewItemName.getText().toString().trim();
                String price = etNewItemPrice.getText().toString().trim();
                if (!name.isEmpty() && !price.isEmpty()) {
                    addExpenseRow(name, price);
                    etNewItemName.setText("");
                    etNewItemPrice.setText("");
                    saveExpenses();
                }
                return true;
            }
            return false;
        });

        etAllowance.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                sharedPreferences.edit().putString("allowance", s.toString()).apply();
                updateSavings();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        profileImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            startActivityForResult(intent, IMAGE_PICK_CODE);
        });

        etGoalNotes.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                sharedPreferences.edit().putString("goal_text", s.toString()).apply();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        setupNavigationListeners();
    }

    private String todayString() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private void resetBudgetIfNewDay() {
        String lastDate = sharedPreferences.getString("last_reset_date", "");
        String today    = todayString();
        if (!today.equals(lastDate)) {
            sharedPreferences.edit()
                    .putString("last_reset_date", today)
                    .putString("allowance", "")
                    .putString("saved_expenses", "")
                    .apply();
        }
    }

    private Set<String> getDeadlineDates() {
        Set<String> result = new HashSet<>();
        Set<String> raw = sharedPreferences.getStringSet("deadlines_set", new HashSet<>());
        for (String entry : raw) {
            // entry format: "yyyy-MM-dd|Some title"
            String[] parts = entry.split("\\|", 2);
            if (parts.length >= 1) result.add(parts[0]);
        }
        return result;
    }

    private void buildCalendar(TextView tvMonthLabel) {
        if (calendarGrid == null) return;
        calendarGrid.removeAllViews();
        calendarGrid.setColumnCount(7);

        String[] monthNames = {"January","February","March","April","May","June",
                "July","August","September","October","November","December"};
        if (tvMonthLabel != null) {
            tvMonthLabel.setText(monthNames[displayMonth] + " " + displayYear);
        }

        String[] dayNames = {"Su","Mo","Tu","We","Th","Fr","Sa"};
        for (String d : dayNames) {
            TextView header = makeCalCell(d, false, false, false);
            header.setTypeface(null, Typeface.BOLD);
            header.setTextColor(Color.parseColor("#8A56F2"));
            calendarGrid.addView(header);
        }

        Calendar cal = Calendar.getInstance();
        cal.set(displayYear, displayMonth, 1);
        int firstDow  = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0 = Sunday
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        Calendar now = Calendar.getInstance();
        int todayDay   = (now.get(Calendar.YEAR)  == displayYear &&
                now.get(Calendar.MONTH) == displayMonth)
                ? now.get(Calendar.DAY_OF_MONTH) : -1;

        Set<String> deadlineDates = getDeadlineDates();

        for (int i = 0; i < firstDow; i++) {
            calendarGrid.addView(makeCalCell("", false, false, false));
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        for (int day = 1; day <= daysInMonth; day++) {
            cal.set(displayYear, displayMonth, day);
            String dateKey = sdf.format(cal.getTime());
            boolean isToday    = (day == todayDay);
            boolean hasDeadline = deadlineDates.contains(dateKey);
            calendarGrid.addView(makeCalCell(String.valueOf(day), isToday, hasDeadline, true));
        }
    }

    private TextView makeCalCell(String text, boolean isToday, boolean hasDeadline, boolean clickable) {
        TextView tv = new TextView(this);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width  = 0;
        lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        tv.setLayoutParams(lp);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(4, 10, 4, 10);
        tv.setText(text);
        tv.setTextSize(13f);

        if (isToday) {
            tv.setBackgroundColor(Color.parseColor("#8A56F2"));
            tv.setTextColor(Color.WHITE);
            tv.setTypeface(null, Typeface.BOLD);
        } else {
            tv.setTextColor(Color.WHITE);
        }

        if (hasDeadline) {
            tv.setText(text + "\n●");
            tv.setTextColor(isToday ? Color.WHITE : Color.parseColor("#FF6B6B"));
        }

        if (clickable) {
            tv.setOnClickListener(v ->
                    startActivity(new Intent(this, DeadlinesActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)));
        }
        return tv;
    }

    private void addExpenseRow(String name, String price) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 4, 0, 4);

        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextColor(Color.WHITE);
        tvName.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView tvPrice = new TextView(this);
        tvPrice.setText(price);
        tvPrice.setTextColor(Color.WHITE);

        row.setOnLongClickListener(v -> {
            llExpensesContainer.removeView(row);
            updateSavings();
            saveExpenses();
            return true;
        });

        row.addView(tvName);
        row.addView(tvPrice);
        llExpensesContainer.addView(row);
        updateSavings();
    }

    private void saveExpenses() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < llExpensesContainer.getChildCount(); i++) {
            LinearLayout row   = (LinearLayout) llExpensesContainer.getChildAt(i);
            TextView nameView  = (TextView) row.getChildAt(0);
            TextView priceView = (TextView) row.getChildAt(1);
            sb.append(nameView.getText()).append(":").append(priceView.getText()).append(",");
        }
        sharedPreferences.edit().putString("saved_expenses", sb.toString()).apply();
    }

    private void updateSavings() {
        int allowance = 0;
        try { allowance = Integer.parseInt(etAllowance.getText().toString()); } catch (Exception ignored) {}
        int totalExpenses = 0;
        for (int i = 0; i < llExpensesContainer.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) llExpensesContainer.getChildAt(i);
            try {
                totalExpenses += Integer.parseInt(
                        ((TextView) row.getChildAt(1)).getText().toString());
            } catch (Exception ignored) {}
        }
        tvSavings.setText("Savings: " + (allowance - totalExpenses));
    }


    private void setupNavigationListeners() {
        findViewById(R.id.navPieChart).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity2.class)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)));
        findViewById(R.id.navDeadlines).setOnClickListener(v ->
                startActivity(new Intent(this, DeadlinesActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)));
        ImageView navTimer = findViewById(R.id.navTimer);
        if (navTimer != null) navTimer.setOnClickListener(v ->
                startActivity(new Intent(this, TimerActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        resetBudgetIfNewDay();
        loadSavedData();

        TextView tvMonthLabel = findViewById(R.id.tvMonthLabel);
        buildCalendar(tvMonthLabel);
    }

    private void loadSavedData() {
        String imageUriStr = sharedPreferences.getString("profile_uri", null);
        if (imageUriStr != null) profileImage.setImageURI(Uri.parse(imageUriStr));

        etGoalNotes.setText(sharedPreferences.getString("goal_text", ""));

        String savedAllowance = sharedPreferences.getString("allowance", "");
        etAllowance.setText(savedAllowance);

        llExpensesContainer.removeAllViews();
        String savedExpenses = sharedPreferences.getString("saved_expenses", "");
        if (!savedExpenses.isEmpty()) {
            for (String item : savedExpenses.split(",")) {
                String[] parts = item.split(":");
                if (parts.length == 2) addExpenseRow(parts[0], parts[1]);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == IMAGE_PICK_CODE
                && data != null && data.getData() != null) {
            Uri uri = data.getData();
            getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            profileImage.setImageURI(uri);
            sharedPreferences.edit().putString("profile_uri", uri.toString()).apply();
        }
    }
}