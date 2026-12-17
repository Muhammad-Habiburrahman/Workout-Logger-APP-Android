package com.example.workoutlogger;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvTimer, tvSetCount, tvHeroCategory;
    private TextView tvPlanPosition, tvNextCategory, tvNextExercise, tvNextDetail;
    private View layoutAppHeader, layoutFocusHeader, layoutPlanSection, layoutEmptyState;
    private View cardNextPlan, boxNextSilhouette;
    private ImageView ivHeroSilhouette, ivNextSilhouette;
    private CircularProgressIndicator progressTimer;
    private EditText etExerciseName, etWeight, etReps;
    private RecyclerView rvWorkouts;
    private Button btn30s, btn60s, btn90s, btnStartTimer, btnNextPlan;

    private MaterialCardView cardCatPush, cardCatPull, cardCatLegs, cardCatCardio;
    private ImageView ivCatPush, ivCatPull, ivCatLegs, ivCatCardio;
    private TextView tvCatPush, tvCatPull, tvCatLegs, tvCatCardio;

    private DatabaseHelper dbHelper;
    private WorkoutAdapter adapter;
    private List<WorkoutModel> planWorkouts = new ArrayList<>();

    private String selectedCategory = "Push";
    private int currentPlanIndex = 0;
    private boolean isFocusMode = false;

    private CountDownTimer countDownTimer;
    private long selectedTimeMillis = 60000;
    private long timeLeftMillis = 60000;
    private boolean isTimerRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        layoutAppHeader = findViewById(R.id.layoutAppHeader);
        layoutFocusHeader = findViewById(R.id.layoutFocusHeader);
        layoutPlanSection = findViewById(R.id.layoutPlanSection);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        cardNextPlan = findViewById(R.id.cardNextPlan);
        boxNextSilhouette = findViewById(R.id.boxNextSilhouette);

        tvTimer = findViewById(R.id.tvTimer);
        tvSetCount = findViewById(R.id.tvSetCount);
        tvHeroCategory = findViewById(R.id.tvHeroCategory);
        tvPlanPosition = findViewById(R.id.tvPlanPosition);
        tvNextCategory = findViewById(R.id.tvNextCategory);
        tvNextExercise = findViewById(R.id.tvNextExercise);
        tvNextDetail = findViewById(R.id.tvNextDetail);

        ivHeroSilhouette = findViewById(R.id.ivHeroSilhouette);
        ivNextSilhouette = findViewById(R.id.ivNextSilhouette);
        progressTimer = findViewById(R.id.progressTimer);

        etExerciseName = findViewById(R.id.etExerciseName);
        etWeight = findViewById(R.id.etWeight);
        etReps = findViewById(R.id.etReps);
        rvWorkouts = findViewById(R.id.rvWorkouts);

        btn30s = findViewById(R.id.btn30s);
        btn60s = findViewById(R.id.btn60s);
        btn90s = findViewById(R.id.btn90s);
        btnStartTimer = findViewById(R.id.btnStartTimer);
        Button btnResetTimer = findViewById(R.id.btnResetTimer);
        Button btnSaveSet = findViewById(R.id.btnSaveSet);
        Button btnExitFocus = findViewById(R.id.btnExitFocus);
        btnNextPlan = findViewById(R.id.btnNextPlan);

        cardCatPush = findViewById(R.id.cardCatPush);
        cardCatPull = findViewById(R.id.cardCatPull);
        cardCatLegs = findViewById(R.id.cardCatLegs);
        cardCatCardio = findViewById(R.id.cardCatCardio);
        ivCatPush = findViewById(R.id.ivCatPush);
        ivCatPull = findViewById(R.id.ivCatPull);
        ivCatLegs = findViewById(R.id.ivCatLegs);
        ivCatCardio = findViewById(R.id.ivCatCardio);
        tvCatPush = findViewById(R.id.tvCatPush);
        tvCatPull = findViewById(R.id.tvCatPull);
        tvCatLegs = findViewById(R.id.tvCatLegs);
        tvCatCardio = findViewById(R.id.tvCatCardio);

        setupCategorySelector();
        setupRecyclerView();
        updateTimerText();
        updateTimerProgress();
        updatePresetHighlight();

        btn30s.setOnClickListener(v -> setTimerPreset(30000));
        btn60s.setOnClickListener(v -> setTimerPreset(60000));
        btn90s.setOnClickListener(v -> setTimerPreset(90000));

        btnStartTimer.setOnClickListener(v -> startTimer());
        btnResetTimer.setOnClickListener(v -> resetTimer());
        btnSaveSet.setOnClickListener(v -> saveWorkoutSet());
        btnExitFocus.setOnClickListener(v -> exitFocusMode());
        btnNextPlan.setOnClickListener(v -> advanceNextPlan());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isFocusMode) {
                    exitFocusMode();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void setupCategorySelector() {
        cardCatPush.setOnClickListener(v -> selectCategory("Push"));
        cardCatPull.setOnClickListener(v -> selectCategory("Pull"));
        cardCatLegs.setOnClickListener(v -> selectCategory("Legs"));
        cardCatCardio.setOnClickListener(v -> selectCategory("Cardio"));
        selectCategory("Push");
    }

    private void selectCategory(String category) {
        selectedCategory = category;

        applyCategoryCardStyle(cardCatPush, ivCatPush, tvCatPush,
                "Push".equals(category), R.color.cat_push_bg, R.color.cat_push_text);
        applyCategoryCardStyle(cardCatPull, ivCatPull, tvCatPull,
                "Pull".equals(category), R.color.cat_pull_bg, R.color.cat_pull_text);
        applyCategoryCardStyle(cardCatLegs, ivCatLegs, tvCatLegs,
                "Legs".equals(category), R.color.cat_legs_bg, R.color.cat_legs_text);
        applyCategoryCardStyle(cardCatCardio, ivCatCardio, tvCatCardio,
                "Cardio".equals(category), R.color.cat_cardio_bg, R.color.cat_cardio_text);

        if (!isFocusMode) {
            updateHeroCategoryVisual(category);
        }
    }

    private void updateHeroCategoryVisual(String category) {
        tvHeroCategory.setText(category.toUpperCase(Locale.ROOT));
        ivHeroSilhouette.setAlpha(0f);
        ivHeroSilhouette.setImageResource(getSilhouetteRes(category));
        ivHeroSilhouette.animate().alpha(0.95f).setDuration(200).start();
    }

    private int getSilhouetteRes(String category) {
        switch (category.toLowerCase(Locale.ROOT)) {
            case "pull":
                return R.drawable.ic_silhouette_pull;
            case "legs":
                return R.drawable.ic_silhouette_legs;
            case "cardio":
                return R.drawable.ic_silhouette_cardio;
            default:
                return R.drawable.ic_silhouette_push;
        }
    }

    private int getCategoryBgRes(String category) {
        switch (category.toLowerCase(Locale.ROOT)) {
            case "pull":
                return R.color.cat_pull_bg;
            case "legs":
                return R.color.cat_legs_bg;
            case "cardio":
                return R.color.cat_cardio_bg;
            default:
                return R.color.cat_push_bg;
        }
    }

    private int getCategoryAccentRes(String category) {
        switch (category.toLowerCase(Locale.ROOT)) {
            case "pull":
                return R.color.cat_pull_text;
            case "legs":
                return R.color.cat_legs_text;
            case "cardio":
                return R.color.cat_cardio_text;
            default:
                return R.color.cat_push_text;
        }
    }

    private void applyCategoryCardStyle(MaterialCardView card, ImageView icon, TextView label,
                                        boolean isSelected, int bgColorRes, int accentColorRes) {
        int bgColor = ContextCompat.getColor(this, isSelected ? bgColorRes : R.color.bg_input);
        int strokeColor = ContextCompat.getColor(this, isSelected ? accentColorRes : R.color.border_card);
        int contentColor = ContextCompat.getColor(this, isSelected ? accentColorRes : R.color.text_secondary);

        float strokeWidthDp = isSelected ? 1.5f : 1f;
        int strokeWidthPx = Math.round(strokeWidthDp * getResources().getDisplayMetrics().density);

        card.setCardBackgroundColor(bgColor);
        card.setStrokeColor(strokeColor);
        card.setStrokeWidth(strokeWidthPx);
        icon.setImageTintList(ColorStateList.valueOf(contentColor));
        label.setTextColor(contentColor);
    }

    private void setupRecyclerView() {
        planWorkouts = dbHelper.getAllWorkouts();
        adapter = new WorkoutAdapter(planWorkouts, new WorkoutAdapter.OnItemActionListener() {
            @Override
            public void onEditClick(WorkoutModel workout) {
                showEditDialog(workout);
            }

            @Override
            public void onDeleteClick(WorkoutModel workout) {
                showDeleteConfirmation(workout);
            }
        });
        rvWorkouts.setLayoutManager(new LinearLayoutManager(this));
        rvWorkouts.setAdapter(adapter);
        updateListState(planWorkouts);
    }

    private void refreshWorkoutList() {
        planWorkouts = dbHelper.getAllWorkouts();
        if (currentPlanIndex >= planWorkouts.size()) {
            currentPlanIndex = 0;
        }
        adapter.updateData(planWorkouts);
        updateListState(planWorkouts);
    }

    private void updateListState(List<WorkoutModel> data) {
        int count = data.size();
        tvSetCount.setText(String.format(Locale.US, "%d set", count));
        boolean isEmpty = count == 0;
        layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvWorkouts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void enterFocusMode() {
        if (planWorkouts.isEmpty()) return;
        isFocusMode = true;
        layoutAppHeader.setVisibility(View.GONE);
        layoutPlanSection.setVisibility(View.GONE);
        layoutFocusHeader.setVisibility(View.VISIBLE);
        cardNextPlan.setVisibility(View.VISIBLE);
        bindNextPlanWorkout();
    }

    private void exitFocusMode() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        isFocusMode = false;
        timeLeftMillis = selectedTimeMillis;
        updateTimerText();
        updateTimerProgress();
        updateTimerButtonState();

        layoutFocusHeader.setVisibility(View.GONE);
        cardNextPlan.setVisibility(View.GONE);
        layoutAppHeader.setVisibility(View.VISIBLE);
        layoutPlanSection.setVisibility(View.VISIBLE);
        updateHeroCategoryVisual(selectedCategory);
    }

    private void advanceNextPlan() {
        if (planWorkouts.isEmpty()) {
            exitFocusMode();
            return;
        }
        if (currentPlanIndex + 1 >= planWorkouts.size()) {
            finishWorkoutPlan();
            return;
        }
        currentPlanIndex++;
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        timeLeftMillis = selectedTimeMillis;
        updateTimerText();
        updateTimerProgress();
        updateTimerButtonState();
        bindNextPlanWorkout();
    }

    private void finishWorkoutPlan() {
        currentPlanIndex = 0;
        exitFocusMode();
        Toast.makeText(this, "Semua workout plan selesai! Kembali ke menu awal.", Toast.LENGTH_LONG).show();
    }

    private void bindNextPlanWorkout() {
        if (planWorkouts.isEmpty()) return;
        if (currentPlanIndex >= planWorkouts.size()) {
            currentPlanIndex = 0;
        }

        WorkoutModel next = planWorkouts.get(currentPlanIndex);
        String category = next.getCategory();

        tvPlanPosition.setText(String.format(Locale.US, "Plan %d / %d",
                currentPlanIndex + 1, planWorkouts.size()));
        tvNextCategory.setText(category.toUpperCase(Locale.ROOT));
        tvNextExercise.setText(next.getExerciseName());

        double weight = next.getWeight();
        String weightStr = (weight == Math.floor(weight))
                ? String.format(Locale.US, "%.0f", weight)
                : String.format(Locale.US, "%.1f", weight);
        tvNextDetail.setText(String.format(Locale.US, "%s kg × %d reps", weightStr, next.getReps()));

        ColorStateList bgTint = ColorStateList.valueOf(
                ContextCompat.getColor(this, getCategoryBgRes(category)));
        int accentColor = ContextCompat.getColor(this, getCategoryAccentRes(category));

        tvNextCategory.setBackgroundTintList(bgTint);
        tvNextCategory.setTextColor(accentColor);
        boxNextSilhouette.setBackgroundTintList(bgTint);
        ivNextSilhouette.setImageResource(getSilhouetteRes(category));
        ivNextSilhouette.setImageTintList(ColorStateList.valueOf(accentColor));

        boolean isLastPlan = currentPlanIndex >= planWorkouts.size() - 1;
        btnNextPlan.setText(isLastPlan ? R.string.action_finish_plan : R.string.action_next_plan);

        updateHeroCategoryVisual(category);
    }

    private void setTimerPreset(long millis) {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        selectedTimeMillis = millis;
        timeLeftMillis = millis;
        updateTimerText();
        updateTimerProgress();
        updateTimerButtonState();
        updatePresetHighlight();
    }

    private void updatePresetHighlight() {
        int activeColor = ContextCompat.getColor(this, R.color.timer_preset_active_bg);
        int defaultColor = ContextCompat.getColor(this, R.color.timer_preset_bg);

        btn30s.setBackgroundTintList(ColorStateList.valueOf(selectedTimeMillis == 30000 ? activeColor : defaultColor));
        btn60s.setBackgroundTintList(ColorStateList.valueOf(selectedTimeMillis == 60000 ? activeColor : defaultColor));
        btn90s.setBackgroundTintList(ColorStateList.valueOf(selectedTimeMillis == 90000 ? activeColor : defaultColor));
    }

    private void startTimer() {
        if (isTimerRunning) return;

        if (planWorkouts.isEmpty()) {
            Toast.makeText(this,
                    "Simpan minimal 1 set workout dulu sesuai plan sebelum mulai!",
                    Toast.LENGTH_SHORT).show();
            etExerciseName.requestFocus();
            return;
        }

        if (!isFocusMode) {
            if (timeLeftMillis <= 0) {
                timeLeftMillis = selectedTimeMillis;
                updateTimerText();
                updateTimerProgress();
            }
            enterFocusMode();
            return;
        }

        if (timeLeftMillis <= 0) {
            if (currentPlanIndex + 1 >= planWorkouts.size()) {
                finishWorkoutPlan();
                return;
            }
            currentPlanIndex++;
            timeLeftMillis = selectedTimeMillis;
            updateTimerText();
            updateTimerProgress();
        }
        bindNextPlanWorkout();

        countDownTimer = new CountDownTimer(timeLeftMillis, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                updateTimerText();
                updateTimerProgress();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                timeLeftMillis = 0;
                updateTimerText();
                updateTimerProgress();
                updateTimerButtonState();
                vibratePhone();

                String nextExercise = planWorkouts.isEmpty()
                        ? "set berikutnya"
                        : planWorkouts.get(currentPlanIndex).getExerciseName();
                Toast.makeText(MainActivity.this,
                        "Waktu istirahat habis! Lanjut: " + nextExercise,
                        Toast.LENGTH_SHORT).show();
            }
        }.start();

        isTimerRunning = true;
        updateTimerButtonState();
    }

    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        timeLeftMillis = selectedTimeMillis;
        updateTimerText();
        updateTimerProgress();
        updateTimerButtonState();
    }

    private void updateTimerButtonState() {
        btnStartTimer.setEnabled(!isTimerRunning);
        btnStartTimer.setText(isTimerRunning ? R.string.action_running : R.string.action_start);
    }

    private void updateTimerText() {
        int totalSeconds = (int) Math.ceil(timeLeftMillis / 1000.0);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        tvTimer.setText(String.format(Locale.US, "%02d:%02d", minutes, seconds));
    }

    private void updateTimerProgress() {
        if (selectedTimeMillis <= 0) return;
        int progress = (int) Math.max(0, Math.min(1000, (timeLeftMillis * 1000L) / selectedTimeMillis));
        progressTimer.setProgress(progress, true);
    }

    private void vibratePhone() {
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(600, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(600);
            }
        }
    }

    private void saveWorkoutSet() {
        String exerciseName = etExerciseName.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        String repsStr = etReps.getText().toString().trim();

        if (exerciseName.isEmpty() || weightStr.isEmpty() || repsStr.isEmpty()) {
            Toast.makeText(this, "Lengkapi semua kolom input terlebih dahulu.", Toast.LENGTH_SHORT).show();
            return;
        }

        double weight;
        int reps;
        try {
            weight = Double.parseDouble(weightStr);
            reps = Integer.parseInt(repsStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Masukkan angka beban dan repetisi yang valid.", Toast.LENGTH_SHORT).show();
            return;
        }

        dbHelper.insertWorkout(selectedCategory, exerciseName, weight, reps);
        refreshWorkoutList();

        etExerciseName.setText("");
        etWeight.setText("");
        etReps.setText("");
        Toast.makeText(this, "Set berhasil disimpan ke plan.", Toast.LENGTH_SHORT).show();
    }

    private void showEditDialog(WorkoutModel workout) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        EditText inputWeight = new EditText(this);
        inputWeight.setHint("Beban baru (kg)");
        inputWeight.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        inputWeight.setText(String.valueOf(workout.getWeight()));
        layout.addView(inputWeight);

        EditText inputReps = new EditText(this);
        inputReps.setHint("Repetisi baru");
        inputReps.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputReps.setText(String.valueOf(workout.getReps()));
        layout.addView(inputReps);

        new AlertDialog.Builder(this)
                .setTitle("Edit " + workout.getExerciseName())
                .setView(layout)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String newWeightStr = inputWeight.getText().toString().trim();
                    String newRepsStr = inputReps.getText().toString().trim();
                    if (!newWeightStr.isEmpty() && !newRepsStr.isEmpty()) {
                        try {
                            double newWeight = Double.parseDouble(newWeightStr);
                            int newReps = Integer.parseInt(newRepsStr);
                            dbHelper.updateWorkout(workout.getId(), newWeight, newReps);
                            refreshWorkoutList();
                            Toast.makeText(this, "Data diperbarui.", Toast.LENGTH_SHORT).show();
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Masukkan angka yang valid.", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showDeleteConfirmation(WorkoutModel workout) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Set")
                .setMessage("Hapus catatan " + workout.getExerciseName() + "?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    dbHelper.deleteWorkout(workout.getId());
                    refreshWorkoutList();
                    Toast.makeText(this, "Catatan dihapus.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
