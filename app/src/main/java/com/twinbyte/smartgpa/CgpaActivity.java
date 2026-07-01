package com.twinbyte.smartgpa;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CgpaActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "SmartGPA_Prefs";
    private static final String SAVED_RESULTS_KEY = "saved_results";
    private static final String CGPA_SEMESTERS_KEY = "cgpa_semesters";
    private static final String NIGHT_MODE_KEY = "night_mode";

    private EditText semesterNameInput;
    private EditText sgpaInput;
    private EditText creditsInput;
    private TextView cgpaResult;
    private TextView emptyStateText;
    private TextView headerTitle;
    private TextView headerSubtitle;
    private TextView resultLabel;
    private TextView inputTitle;
    private TextView listLabel;
    private TextView disclaimerText;
    private TextView disclaimerLink;
    private RecyclerView semesterRecyclerView;
    private NestedScrollView rootView;
    private MaterialCardView resultCard;
    private MaterialCardView inputCard;
    private SemesterAdapter adapter;
    private final List<SemesterEntry> semesterEntries = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cgpa);

        semesterNameInput = findViewById(R.id.cgpaSemesterNameInput);
        sgpaInput = findViewById(R.id.cgpaSgpaInput);
        creditsInput = findViewById(R.id.cgpaCreditsInput);
        cgpaResult = findViewById(R.id.cgpaResult);
        emptyStateText = findViewById(R.id.cgpaEmptyState);
        headerTitle = findViewById(R.id.cgpaHeaderTitle);
        headerSubtitle = findViewById(R.id.cgpaHeaderSubtitle);
        resultLabel = findViewById(R.id.cgpaResultLabel);
        inputTitle = findViewById(R.id.cgpaInputTitle);
        listLabel = findViewById(R.id.cgpaListLabel);
        disclaimerText = findViewById(R.id.cgpaDisclaimerText);
        disclaimerLink = findViewById(R.id.cgpaDisclaimerLink);
        semesterRecyclerView = findViewById(R.id.cgpaRecyclerView);
        rootView = findViewById(R.id.cgpaRootView);
        resultCard = findViewById(R.id.cgpaResultCard);
        inputCard = findViewById(R.id.cgpaInputCard);

        MaterialButton addSemesterBtn = findViewById(R.id.addSemesterBtn);
        MaterialButton importHistoryBtn = findViewById(R.id.importHistoryBtn);
        MaterialButton resetBtn = findViewById(R.id.cgpaResetBtn);

        adapter = new SemesterAdapter(semesterEntries, this::removeSemester);
        semesterRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        semesterRecyclerView.setAdapter(adapter);

        loadCgpaEntries();
        boolean isNightMode = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getBoolean(NIGHT_MODE_KEY, false);
        applyTheme(isNightMode, addSemesterBtn, importHistoryBtn, resetBtn);
        refreshUi();

        addSemesterBtn.setOnClickListener(v -> addSemesterFromInputs());
        importHistoryBtn.setOnClickListener(v -> importFromHistory());
        resetBtn.setOnClickListener(v -> resetCgpaEntries());
        disclaimerLink.setOnClickListener(v -> showCgpaDisclaimerDialog());
    }

    private void applyTheme(boolean nightMode, MaterialButton addSemesterBtn,
                            MaterialButton importHistoryBtn, MaterialButton resetBtn) {
        int bgColor = nightMode ? Color.parseColor("#0F172A") : Color.parseColor("#F8FAFC");
        int cardColor = nightMode ? Color.parseColor("#1E293B") : Color.WHITE;
        int textColor = nightMode ? Color.WHITE : Color.parseColor("#1E293B");
        int secondaryText = nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#64748B");

        rootView.setBackgroundColor(bgColor);
        resultCard.setCardBackgroundColor(cardColor);
        inputCard.setCardBackgroundColor(cardColor);
        headerTitle.setTextColor(textColor);
        headerSubtitle.setTextColor(secondaryText);
        resultLabel.setTextColor(secondaryText);
        inputTitle.setTextColor(textColor);
        listLabel.setTextColor(textColor);
        disclaimerText.setTextColor(secondaryText);
        disclaimerLink.setTextColor(nightMode ? Color.parseColor("#A5B4FC") : Color.parseColor("#4F46E5"));
        emptyStateText.setTextColor(nightMode ? Color.parseColor("#94A3B8") : Color.parseColor("#94A3B8"));
        semesterNameInput.setTextColor(textColor);
        sgpaInput.setTextColor(textColor);
        creditsInput.setTextColor(textColor);
        cgpaResult.setTextColor(nightMode ? Color.parseColor("#818CF8") : Color.parseColor("#4F46E5"));
        importHistoryBtn.setTextColor(nightMode ? Color.parseColor("#A5B4FC") : Color.parseColor("#4F46E5"));
        resetBtn.setTextColor(Color.parseColor("#EF4444"));
    }

    private void addSemesterFromInputs() {
        String semesterName = semesterNameInput.getText().toString().trim();
        String sgpaText = sgpaInput.getText().toString().trim();
        String creditsText = creditsInput.getText().toString().trim();

        if (TextUtils.isEmpty(semesterName) || TextUtils.isEmpty(sgpaText) || TextUtils.isEmpty(creditsText)) {
            Toast.makeText(this, "Enter semester name, SGPA, and credits", Toast.LENGTH_SHORT).show();
            return;
        }

        double sgpa;
        int credits;
        try {
            sgpa = Double.parseDouble(sgpaText);
            credits = Integer.parseInt(creditsText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sgpa < 0 || sgpa > 4.0) {
            Toast.makeText(this, "SGPA must be between 0.00 and 4.00", Toast.LENGTH_SHORT).show();
            return;
        }

        if (credits <= 0 || credits > 30) {
            Toast.makeText(this, "Credits must be between 1 and 30", Toast.LENGTH_SHORT).show();
            return;
        }

        semesterEntries.add(new SemesterEntry(semesterName, sgpa, credits, "Manual"));
        saveCgpaEntries();
        refreshUi();

        semesterNameInput.setText("");
        sgpaInput.setText("");
        creditsInput.setText("");
    }

    private void importFromHistory() {
        List<SemesterEntry> historyEntries = loadHistoryEntries();
        List<SemesterEntry> importable = new ArrayList<>();
        for (SemesterEntry entry : historyEntries) {
            if (entry.credits > 0) {
                importable.add(entry);
            }
        }

        if (importable.isEmpty()) {
            Toast.makeText(this, "No saved SGPA history with credits found yet", Toast.LENGTH_SHORT).show();
            return;
        }

        CharSequence[] labels = new CharSequence[importable.size()];
        boolean[] checked = new boolean[importable.size()];
        for (int i = 0; i < importable.size(); i++) {
            SemesterEntry entry = importable.get(i);
            labels[i] = entry.semesterName + "  -  SGPA " +
                    String.format(Locale.getDefault(), "%.2f", entry.sgpa) +
                    "  -  " + entry.credits + " CH";
        }

        new AlertDialog.Builder(this)
                .setTitle("Import From Saved History")
                .setMultiChoiceItems(labels, checked, (dialog, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("Import", (dialog, which) -> {
                    int added = 0;
                    for (int i = 0; i < importable.size(); i++) {
                        if (checked[i] && !containsSemester(importable.get(i))) {
                            semesterEntries.add(importable.get(i));
                            added++;
                        }
                    }

                    if (added == 0) {
                        Toast.makeText(this, "Nothing new to import", Toast.LENGTH_SHORT).show();
                    } else {
                        saveCgpaEntries();
                        refreshUi();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private boolean containsSemester(SemesterEntry candidate) {
        for (SemesterEntry entry : semesterEntries) {
            if (entry.semesterName.equalsIgnoreCase(candidate.semesterName)
                    && Math.abs(entry.sgpa - candidate.sgpa) < 0.0001
                    && entry.credits == candidate.credits) {
                return true;
            }
        }
        return false;
    }

    private void removeSemester(int position) {
        semesterEntries.remove(position);
        saveCgpaEntries();
        refreshUi();
    }

    private void resetCgpaEntries() {
        semesterEntries.clear();
        saveCgpaEntries();
        refreshUi();
    }

    private void refreshUi() {
        adapter.notifyDataSetChanged();
        emptyStateText.setVisibility(semesterEntries.isEmpty() ? View.VISIBLE : View.GONE);
        cgpaResult.setText(String.format(Locale.getDefault(), "%.2f", calculateCgpa()));
    }

    private void showCgpaDisclaimerDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Results Disclaimer")
                .setMessage("CGPA in Smart GPA is calculated from the semester SGPA and credit data you enter or import. Official CGPA can differ because of transcript rounding, repeated or excluded courses, policy changes, warnings/probation rules, or program-specific treatment of certain subjects. Please confirm important results with your official transcript or portal.")
                .setPositiveButton("OK", null)
                .show();
    }

    private double calculateCgpa() {
        double totalWeighted = 0.0;
        int totalCredits = 0;

        for (SemesterEntry entry : semesterEntries) {
            totalWeighted += entry.sgpa * entry.credits;
            totalCredits += entry.credits;
        }

        if (totalCredits == 0) {
            return 0.0;
        }

        return totalWeighted / totalCredits;
    }

    private void saveCgpaEntries() {
        JSONArray array = new JSONArray();
        for (SemesterEntry entry : semesterEntries) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("semester", entry.semesterName);
                obj.put("gpa", entry.sgpa);
                obj.put("credits", entry.credits);
                obj.put("source", entry.source);
            } catch (JSONException ignored) {
            }
            array.put(obj);
        }

        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(CGPA_SEMESTERS_KEY, array.toString())
                .apply();
    }

    private void loadCgpaEntries() {
        String json = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getString(CGPA_SEMESTERS_KEY, "[]");
        semesterEntries.clear();

        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                semesterEntries.add(new SemesterEntry(
                        obj.optString("semester", "Semester"),
                        obj.optDouble("gpa", 0.0),
                        obj.optInt("credits", 0),
                        obj.optString("source", "Manual")
                ));
            }
        } catch (JSONException ignored) {
        }
    }

    private List<SemesterEntry> loadHistoryEntries() {
        List<SemesterEntry> results = new ArrayList<>();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String json = prefs.getString(SAVED_RESULTS_KEY, "[]");

        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                results.add(new SemesterEntry(
                        obj.optString("semester", "Semester"),
                        obj.optDouble("gpa", 0.0),
                        obj.optInt("credits", 0),
                        "History"
                ));
            }
        } catch (JSONException ignored) {
        }

        return results;
    }

    static class SemesterEntry {
        final String semesterName;
        final double sgpa;
        final int credits;
        final String source;

        SemesterEntry(String semesterName, double sgpa, int credits, String source) {
            this.semesterName = semesterName;
            this.sgpa = sgpa;
            this.credits = credits;
            this.source = source;
        }
    }

    static class SemesterAdapter extends RecyclerView.Adapter<SemesterAdapter.ViewHolder> {

        interface OnDeleteListener {
            void onDelete(int position);
        }

        private final List<SemesterEntry> entries;
        private final OnDeleteListener onDeleteListener;

        SemesterAdapter(List<SemesterEntry> entries, OnDeleteListener onDeleteListener) {
            this.entries = entries;
            this.onDeleteListener = onDeleteListener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_cgpa_semester, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            SemesterEntry entry = entries.get(position);
            holder.semesterName.setText(entry.semesterName);
            holder.sgpa.setText(String.format(Locale.getDefault(), "%.2f", entry.sgpa));
            holder.meta.setText(entry.credits + " credits  -  " + entry.source);
            holder.deleteBtn.setOnClickListener(v -> onDeleteListener.onDelete(holder.getAdapterPosition()));
        }

        @Override
        public int getItemCount() {
            return entries.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            final TextView semesterName;
            final TextView sgpa;
            final TextView meta;
            final MaterialButton deleteBtn;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                semesterName = itemView.findViewById(R.id.cgpaSemesterTitle);
                sgpa = itemView.findViewById(R.id.cgpaSemesterValue);
                meta = itemView.findViewById(R.id.cgpaSemesterMeta);
                deleteBtn = itemView.findViewById(R.id.cgpaDeleteBtn);
            }
        }
    }
}
