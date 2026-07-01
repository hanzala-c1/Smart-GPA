package com.twinbyte.smartgpa;

import android.animation.ArgbEvaluator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements CourseAdapter.CourseActionListener {

    private static final double CUSTOM_SCALE_STEP = 0.01;
    private static final double CUSTOM_SCALE_EPSILON = 0.001;

    EditText gradeInput;
    EditText creditInput;
    AutoCompleteTextView courseNameInput;
    TextInputLayout gradeInputLayout;

    MaterialButton addCourseBtn;
    MaterialButton calculateBtn;
    MaterialButton resetBtn;
    MaterialButton saveBtn;
    MaterialButton shareBtn;
    MaterialButton historyBtn;
    MaterialButton cgpaBtn;
    MaterialButton nightModeBtn;
    MaterialButton infoBtn;

    TextView gpaResult;
    TextView headerTitle;
    TextView headerSubtitle;
    TextView resultLabel;
    TextView resultSubtitle;
    TextView calculatorTitle;
    TextView calculatorSubtitle;
    TextView addedCoursesLabel;
    TextView disclaimerText;
    TextView disclaimerLink;
    TextView breakdownLabel;
    TextView breakdownSubtitle;

    AutoCompleteTextView universitySpinner;

    RecyclerView recyclerView;
    RecyclerView breakdownRecyclerView;
    NestedScrollView mainScrollView;

    ConstraintLayout rootLayout;
    MaterialCardView resultCard;
    MaterialCardView calculatorCard;

    ArrayList<Course> courseList;
    ArrayList<BreakdownItem> breakdownItems;
    CourseAdapter adapter;
    BreakdownAdapter breakdownAdapter;

    University selectedUniversity;

    List<Graderule> customRules = new ArrayList<>();

    private static final String CUSTOM_SCALES_KEY = "custom_scales";
    private List<String> customScaleNames = new ArrayList<>();

    double currentGPA = 0;

    private static final String PREFS_NAME = "SmartGPA_Prefs";
    private static final String SAVED_RESULTS_KEY = "saved_results";
    private static final String NIGHT_MODE_KEY = "night_mode";

    private boolean isNightMode = false;
    private String activeUniversityName;
    private final Map<String, CourseSuggestion> suggestedCourses = new LinkedHashMap<>();

    private final List<String> relativeUniversities = Arrays.asList(
            "NUST", "FAST", "LUMS", "GIKI", "PIEAS", "IBA", "UET", "Air University"
    );

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gradeInput = findViewById(R.id.gradeInput);
        creditInput = findViewById(R.id.creditInput);
        courseNameInput = findViewById(R.id.courseNameInput);
        gradeInputLayout = findViewById(R.id.gradeInputLayout);

        addCourseBtn = findViewById(R.id.addCourseBtn);
        calculateBtn = findViewById(R.id.calculateBtn);
        resetBtn = findViewById(R.id.resetBtn);
        saveBtn = findViewById(R.id.saveBtn);
        shareBtn = findViewById(R.id.shareBtn);
        historyBtn = findViewById(R.id.historyBtn);
        cgpaBtn = findViewById(R.id.cgpaBtn);
        nightModeBtn = findViewById(R.id.nightModeBtn);
        infoBtn = findViewById(R.id.infoBtn);

        gpaResult = findViewById(R.id.gpaResult);
        headerTitle = findViewById(R.id.headerTitle);
        headerSubtitle = findViewById(R.id.headerSubtitle);
        resultLabel = findViewById(R.id.resultLabel);
        resultSubtitle = findViewById(R.id.resultSubtitle);
        calculatorTitle = findViewById(R.id.calculatorTitle);
        calculatorSubtitle = findViewById(R.id.calculatorSubtitle);
        addedCoursesLabel = findViewById(R.id.addedCoursesLabel);
        disclaimerText = findViewById(R.id.disclaimerText);
        disclaimerLink = findViewById(R.id.disclaimerLink);
        breakdownLabel = findViewById(R.id.breakdownLabel);
        breakdownSubtitle = findViewById(R.id.breakdownSubtitle);
        universitySpinner = findViewById(R.id.universitySpinner);
        recyclerView = findViewById(R.id.recyclerView);
        breakdownRecyclerView = findViewById(R.id.breakdownRecyclerView);
        mainScrollView = findViewById(R.id.mainScrollView);
        rootLayout = findViewById(R.id.rootLayout);
        resultCard = findViewById(R.id.resultCard);
        calculatorCard = findViewById(R.id.calculatorCard);

        courseList = new ArrayList<>();
        breakdownItems = new ArrayList<>();
        adapter = new CourseAdapter(courseList, this);
        breakdownAdapter = new BreakdownAdapter(breakdownItems);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        breakdownRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        breakdownRecyclerView.setAdapter(breakdownAdapter);

        loadCustomScales();
        setupCourseSuggestions();

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isNightMode = prefs.getBoolean(NIGHT_MODE_KEY, false);
        applyTheme(isNightMode);

        addCourseBtn.setOnClickListener(v -> addCourse());
        calculateBtn.setOnClickListener(v -> calculateGPA());
        resetBtn.setOnClickListener(v -> resetAll());
        saveBtn.setOnClickListener(v -> showSaveDialog());
        shareBtn.setOnClickListener(v -> shareGPA());

        historyBtn.setOnClickListener(v -> {
            HistoryBottomSheet bottomSheet = new HistoryBottomSheet();
            bottomSheet.show(getSupportFragmentManager(), "HistoryBottomSheet");
        });
        cgpaBtn.setOnClickListener(v -> startActivity(new Intent(this, CgpaActivity.class)));
        disclaimerLink.setOnClickListener(v -> showDisclaimerDialog());
        infoBtn.setOnClickListener(v -> showAboutDialog());

        nightModeBtn.setOnClickListener(v -> {
            isNightMode = !isNightMode;
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .edit()
                    .putBoolean(NIGHT_MODE_KEY, isNightMode)
                    .apply();
            applyTheme(isNightMode);
        });

        universitySpinner.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            updateGradeInputMode(selected);
            if ("Custom".equals(selected)) {
                showCustomGradeScaleDialog();
            } else if (isSavedCustomScale(selected)) {
                University customUniversity = loadCustomScaleByName(selected);
                if (customUniversity != null && customUniversity.getGradePolicy() instanceof Percentagepolicy) {
                    customRules = new ArrayList<>(Arrays.asList(((Percentagepolicy) customUniversity.getGradePolicy()).getRules()));
                }
            } else if (relativeUniversities.contains(selected)) {
                showRelativeInfoDialog(selected);
            }
        });

        gradeInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                creditInput.requestFocus();
                return true;
            }
            return false;
        });

        creditInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean isDoneAction = actionId == EditorInfo.IME_ACTION_DONE ||
                    actionId == EditorInfo.IME_ACTION_GO ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER);
            if (isDoneAction) {
                hideKeyboard(v);
                addCourse();
                return true;
            }
            return false;
        });
    }

    private void setupCourseSuggestions() {
        suggestedCourses.clear();
        // General education subjects aligned with current HEC-style schemes.
        addSuggestedCourse("Functional English", 3, "English I", "English 1");
        addSuggestedCourse("Expository Writing", 3, "English Composition");
        addSuggestedCourse("Quantitative Reasoning I", 3, "Quantitative Reasoning - I");
        addSuggestedCourse("Quantitative Reasoning II", 3, "Quantitative Reasoning - II");
        addSuggestedCourse("Islamic Studies", 2, "Islamiat");
        addSuggestedCourse("Pakistan Studies", 2, "Pak Studies");
        addSuggestedCourse("Ideology and Constitution of Pakistan", 2, "Ideology of Pakistan");
        addSuggestedCourse("Entrepreneurship", 2);
        addSuggestedCourse("Civics and Community Engagement", 2, "Community Engagement");
        addSuggestedCourse("Understanding of Holy Quran - I", 1, "Understanding of Quran I", "Fehm-e-Quran I");
        addSuggestedCourse("Understanding of Holy Quran - II", 1, "Understanding of Quran II", "Fehm-e-Quran II");

        // Computing disciplines courses verified against HEC computing curricula.
        addSuggestedCourse("Programming Fundamentals Theory", 3, "PF Theory");
        addSuggestedCourse("Programming Fundamentals Lab", 1, "PF Lab");
        addSuggestedCourse("Object Oriented Programming Theory", 3, "OOP Theory");
        addSuggestedCourse("Object Oriented Programming Lab", 1, "OOP Lab");
        addSuggestedCourse("Database Systems Theory", 3, "DB Theory", "DBMS Theory");
        addSuggestedCourse("Database Systems Lab", 1, "DB Lab", "DBMS Lab");
        addSuggestedCourse("Data Structures Theory", 3, "DS Theory", "DSA Theory");
        addSuggestedCourse("Data Structures Lab", 1, "DS Lab", "DSA Lab");
        addSuggestedCourse("Digital Logic Design Theory", 2, "DLD Theory");
        addSuggestedCourse("Digital Logic Design Lab", 1, "DLD Lab");
        addSuggestedCourse("Computer Networks Theory", 2, "CN Theory");
        addSuggestedCourse("Computer Networks Lab", 1, "CN Lab");
        addSuggestedCourse("Software Engineering", 3, "SE");
        addSuggestedCourse("Operating Systems Theory", 2, "OS Theory");
        addSuggestedCourse("Operating Systems Lab", 1, "OS Lab");
        addSuggestedCourse("Computer Organization and Assembly Language Theory", 2, "COAL Theory");
        addSuggestedCourse("Computer Organization and Assembly Language Lab", 1, "COAL Lab");
        addSuggestedCourse("Linear Algebra", 3);
        addSuggestedCourse("Discrete Structures", 3);
        addSuggestedCourse("Calculus and Analytical Geometry", 3, "Calculus");
        addSuggestedCourse("Probability and Statistics", 3);
        addSuggestedCourse("Applied Physics Theory", 2, "Physics Theory");
        addSuggestedCourse("Applied Physics Lab", 1, "Physics Lab");
        addSuggestedCourse("Applications of Information and Communication Technologies Theory", 2, "AICT Theory", "ICT Theory");
        addSuggestedCourse("Applications of Information and Communication Technologies Lab", 1, "AICT Lab", "ICT Lab");
        addSuggestedCourse("Linear Circuit Analysis Theory", 2, "Circuit Analysis Theory");
        addSuggestedCourse("Linear Circuit Analysis Lab", 1, "Circuit Analysis Lab");

        // Business, management, and commerce subjects with standardized credit loads.
        addSuggestedCourse("Introduction to Commerce", 3);
        addSuggestedCourse("Fundamentals of Accounting", 3);
        addSuggestedCourse("Financial Accounting", 3);
        addSuggestedCourse("Principles of Accounting", 3);
        addSuggestedCourse("Business Economics", 3);
        addSuggestedCourse("Principles of Management", 3, "Introduction to Management");
        addSuggestedCourse("Organizational Behaviour", 3, "Organizational Behavior");
        addSuggestedCourse("Principles of Marketing", 3);
        addSuggestedCourse("Introduction to Business Finance", 3);
        addSuggestedCourse("Mercantile Law", 3);

        List<String> displaySuggestions = new ArrayList<>();
        for (CourseSuggestion suggestion : suggestedCourses.values()) {
            if (!displaySuggestions.contains(suggestion.canonicalName)) {
                displaySuggestions.add(suggestion.canonicalName);
            }
        }

        ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displaySuggestions
        );
        courseNameInput.setAdapter(courseAdapter);
        courseNameInput.setThreshold(1);
        courseNameInput.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCourse = (String) parent.getItemAtPosition(position);
            applySuggestedCourse(selectedCourse);
        });
        courseNameInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                applySuggestedCourse(courseNameInput.getText().toString().trim());
            }
        });
    }

    private void addSuggestedCourse(String canonicalName, int credits, String... aliases) {
        suggestedCourses.put(canonicalName, new CourseSuggestion(canonicalName, credits));
        for (String alias : aliases) {
            suggestedCourses.put(alias, new CourseSuggestion(canonicalName, credits));
        }
    }

    private void applySuggestedCourse(String rawInput) {
        if (rawInput.isEmpty()) {
            return;
        }

        CourseSuggestion suggestion = resolveSuggestedCourse(rawInput);
        if (suggestion == null) {
            return;
        }

        if (!courseNameInput.getText().toString().trim().equalsIgnoreCase(suggestion.canonicalName)) {
            courseNameInput.setText(suggestion.canonicalName);
            courseNameInput.setSelection(suggestion.canonicalName.length());
        }

        if (creditInput.getText() == null || creditInput.getText().toString().trim().isEmpty()) {
            creditInput.setText(String.valueOf(suggestion.credits));
        }
    }

    private CourseSuggestion resolveSuggestedCourse(String input) {
        for (Map.Entry<String, CourseSuggestion> entry : suggestedCourses.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(input)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private static class CourseSuggestion {
        final String canonicalName;
        final int credits;

        CourseSuggestion(String canonicalName, int credits) {
            this.canonicalName = canonicalName;
            this.credits = credits;
        }
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private void applyTheme(boolean nightMode) {
        int textColor = nightMode ? Color.WHITE : Color.parseColor("#1E293B");
        int hintColor = nightMode ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");
        int bgColor = nightMode ? Color.parseColor("#0F172A") : Color.parseColor("#F8FAFC");
        int cardColor = nightMode ? Color.parseColor("#1E293B") : Color.WHITE;
        int secondaryText = nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#64748B");

        rootLayout.setBackgroundColor(bgColor);
        mainScrollView.setBackgroundColor(bgColor);
        resultCard.setCardBackgroundColor(cardColor);
        calculatorCard.setCardBackgroundColor(cardColor);
        headerTitle.setTextColor(textColor);
        headerSubtitle.setTextColor(secondaryText);
        resultLabel.setTextColor(secondaryText);
        resultSubtitle.setTextColor(secondaryText);
        calculatorTitle.setTextColor(textColor);
        calculatorSubtitle.setTextColor(secondaryText);
        addedCoursesLabel.setTextColor(textColor);
        disclaimerText.setTextColor(secondaryText);
        disclaimerLink.setTextColor(nightMode ? Color.parseColor("#A5B4FC") : Color.parseColor("#4F46E5"));
        breakdownLabel.setTextColor(textColor);
        breakdownSubtitle.setTextColor(secondaryText);
        nightModeBtn.setTextColor(nightMode ? Color.parseColor("#A5B4FC") : Color.parseColor("#4F46E5"));
        infoBtn.setTextColor(nightMode ? Color.parseColor("#5EEAD4") : Color.parseColor("#0F766E"));
        cgpaBtn.setTextColor(nightMode ? Color.parseColor("#5EEAD4") : Color.parseColor("#0F766E"));
        historyBtn.setTextColor(nightMode ? Color.parseColor("#A5B4FC") : Color.parseColor("#4F46E5"));

        if (nightMode) {
            headerTitle.setTextColor(Color.WHITE);
            gpaResult.setTextColor(Color.parseColor("#818CF8"));
            nightModeBtn.setText("☀️");
        } else {
            headerTitle.setTextColor(Color.parseColor("#1E293B"));
            if (currentGPA == 0) {
                gpaResult.setTextColor(Color.parseColor("#4F46E5"));
            } else {
                setGPAColor(currentGPA);
            }
            nightModeBtn.setText("🌙");
        }

        gradeInput.setTextColor(textColor);
        gradeInput.setHintTextColor(hintColor);
        creditInput.setTextColor(textColor);
        creditInput.setHintTextColor(hintColor);
        courseNameInput.setTextColor(textColor);
        courseNameInput.setHintTextColor(hintColor);
        universitySpinner.setTextColor(textColor);
    }

    private void refreshUniversityDropdown() {
        List<String> allUniversities = new ArrayList<>(Arrays.asList(
                "NUST", "FAST", "LUMS", "GIKI", "PIEAS", "IBA",
                "COMSATS", "NUML", "BZU (IMS)", "SZABIST", "UOL", "UET",
                "PU", "QAU", "Bahria", "Air University",
                "IIUI", "UCP", "Riphah", "NED"
        ));

        allUniversities.addAll(customScaleNames);
        allUniversities.add("Custom");

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, allUniversities);
        universitySpinner.setAdapter(spinnerAdapter);
    }

    private void showDisclaimerDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Results Disclaimer")
                .setMessage("Smart GPA uses verified grading policies where available, but official SGPA and CGPA can still vary by department rules, theory/lab splits, relative grading practices, repeated courses, transcript rounding, and university policy updates. Please verify important results with your official portal, department handbook, or transcript.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showAboutDialog() {
        List<String> supportedUniversityList = new ArrayList<>(Arrays.asList(
                "NUST", "FAST", "LUMS", "GIKI", "PIEAS", "IBA",
                "COMSATS", "NUML", "BZU (IMS)", "SZABIST", "UOL", "UET",
                "PU", "QAU", "Bahria", "Air University",
                "IIUI", "UCP", "Riphah", "NED"
        ));
        StringBuilder supportedUniversitiesBuilder = new StringBuilder();
        for (int i = 0; i < supportedUniversityList.size(); i++) {
            if (i > 0) {
                supportedUniversitiesBuilder.append(", ");
            }
            supportedUniversitiesBuilder.append(supportedUniversityList.get(i));
        }

        String message = "How GPA is calculated:\n"
                + "SGPA is a weighted average of grade points by credit hours.\n\n"
                + "Absolute universities use marks-to-grade-point policies.\n"
                + "Relative universities use official awarded grade points.\n"
                + "Custom scales use the ranges you define.\n\n"
                + "Disclaimer:\n"
                + "Results can differ because of transcript rounding, theory/lab splits, repeats, exclusions, department-specific rules, and policy updates.\n\n"
                + "Supported universities:\n"
                + supportedUniversitiesBuilder;

        new AlertDialog.Builder(this)
                .setTitle("About Smart GPA")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showRelativeInfoDialog(String uniName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_relative_info, null);

        TextView dialogTitle = view.findViewById(R.id.dialogTitle);
        TextView dialogDescription = view.findViewById(R.id.dialogDescription);
        TextInputLayout meanInputLayout = view.findViewById(R.id.meanInputLayout);
        TextInputLayout sdInputLayout = view.findViewById(R.id.sdInputLayout);

        dialogTitle.setText(uniName + " / Relative Grading");
        dialogDescription.setText("For accurate GPA in relative grading, enter the official grade points shown for each course on your portal, LMS, or transcript. Relative curves vary by instructor and class, so marks plus mean/SD are only estimates.");
        meanInputLayout.setVisibility(View.GONE);
        sdInputLayout.setVisibility(View.GONE);

        builder.setView(view)
                .setPositiveButton("OK", null)
                .show();
    }

    private boolean isRelativeUniversity(String universityName) {
        return relativeUniversities.contains(universityName);
    }

    private boolean isSavedCustomScale(String universityName) {
        return customScaleNames.contains(universityName);
    }

    private boolean isCustomScaleSelection(String universityName) {
        return "Custom".equals(universityName) || isSavedCustomScale(universityName);
    }

    private boolean usesSingleDecimalGpa(String universityName) {
        return "FAST".equalsIgnoreCase(universityName);
    }

    private String formatGpaForUniversity(String universityName, double gpa) {
        String pattern = usesSingleDecimalGpa(universityName) ? "%.1f" : "%.2f";
        return String.format(Locale.getDefault(), pattern, gpa);
    }

    private void updateGradeInputMode(String universityName) {
        if (isRelativeUniversity(universityName)) {
            gradeInputLayout.setHint("Official Grade Points (0.00 - 4.00)");
            gradeInput.setText("");
        } else {
            gradeInputLayout.setHint("Marks");
            gradeInput.setText("");
        }
    }

    private void showCustomGradeScaleDialog() {
        customRules.clear();

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_custom_grade_scale, null);

        LinearLayout gradeRowsContainer = view.findViewById(R.id.gradeRowsContainer);
        Button addRowBtn = view.findViewById(R.id.addRowBtn);
        TextInputEditText scaleNameInput = view.findViewById(R.id.scaleNameInput);

        addGradeRow(gradeRowsContainer);
        addGradeRow(gradeRowsContainer);
        addGradeRow(gradeRowsContainer);

        addRowBtn.setOnClickListener(v -> addGradeRow(gradeRowsContainer));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setTitle("Custom Grade Scale")
                .setPositiveButton("Save Scale", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    List<Graderule> enteredRules = collectCustomRules(gradeRowsContainer);
                    if (enteredRules == null) {
                        return;
                    }

                    if (enteredRules.isEmpty()) {
                        Toast.makeText(this, "Please add at least one grade rule", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<Graderule> normalizedRules = normalizeCustomRules(enteredRules);
                    if (normalizedRules == null) {
                        return;
                    }

                    customRules.clear();
                    customRules.addAll(normalizedRules);

                    String scaleName = "Custom Scale";
                    if (scaleNameInput.getText() != null) {
                        String enteredName = scaleNameInput.getText().toString().trim();
                        if (!enteredName.isEmpty()) {
                            scaleName = enteredName;
                        }
                    }

                    saveCustomScale(scaleName, customRules);
                    universitySpinner.setText(scaleName, false);
                    updateGradeInputMode(scaleName);
                    Toast.makeText(this, "'" + scaleName + "' saved!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));

        dialog.show();
    }

    private List<Graderule> collectCustomRules(LinearLayout gradeRowsContainer) {
        List<Graderule> enteredRules = new ArrayList<>();

        for (int i = 0; i < gradeRowsContainer.getChildCount(); i++) {
            View row = gradeRowsContainer.getChildAt(i);

            EditText gradeMinInput = row.findViewById(R.id.gradeMinInput);
            EditText gradeMaxInput = row.findViewById(R.id.gradeMaxInput);
            EditText gradePointInput = row.findViewById(R.id.gradePointInput);

            String minS = gradeMinInput.getText().toString().trim();
            String maxS = gradeMaxInput.getText().toString().trim();
            String gpS = gradePointInput.getText().toString().trim();

            if (minS.isEmpty() && maxS.isEmpty() && gpS.isEmpty()) {
                continue;
            }

            if (minS.isEmpty() || maxS.isEmpty() || gpS.isEmpty()) {
                Toast.makeText(this, "Please fill all fields in row " + (i + 1), Toast.LENGTH_SHORT).show();
                return null;
            }

            double min;
            double max;
            double gp;
            try {
                min = Double.parseDouble(minS);
                max = Double.parseDouble(maxS);
                gp = Double.parseDouble(gpS);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid number in row " + (i + 1), Toast.LENGTH_SHORT).show();
                return null;
            }

            if (min >= max) {
                Toast.makeText(this, "Min must be less than Max in row " + (i + 1), Toast.LENGTH_SHORT).show();
                return null;
            }

            if (min < 0 || max > 100) {
                Toast.makeText(this, "Marks must stay between 0 and 100 in row " + (i + 1), Toast.LENGTH_SHORT).show();
                return null;
            }

            if (gp < 0.0 || gp > 4.0) {
                Toast.makeText(this, "Grade points must be 0.0 to 4.0 in row " + (i + 1), Toast.LENGTH_SHORT).show();
                return null;
            }

            enteredRules.add(new Graderule(min, max, gp));
        }

        return enteredRules;
    }

    private List<Graderule> normalizeCustomRules(List<Graderule> rules) {
        List<Graderule> sortedRules = new ArrayList<>(rules);
        Collections.sort(sortedRules, Comparator.comparingDouble(rule -> rule.min));

        Graderule firstRule = sortedRules.get(0);
        if (Math.abs(firstRule.min) > CUSTOM_SCALE_EPSILON) {
            Toast.makeText(this, "Custom scale must start at 0.00", Toast.LENGTH_SHORT).show();
            return null;
        }

        List<Graderule> normalizedRules = new ArrayList<>();
        for (int i = 0; i < sortedRules.size(); i++) {
            Graderule current = sortedRules.get(i);
            double normalizedMax = current.max;

            if (i < sortedRules.size() - 1) {
                Graderule next = sortedRules.get(i + 1);

                if (next.min <= current.max + CUSTOM_SCALE_EPSILON) {
                    Toast.makeText(this, "Custom grade ranges must not overlap", Toast.LENGTH_SHORT).show();
                    return null;
                }

                double expectedNextMin = roundToTwoDecimals(current.max + CUSTOM_SCALE_STEP);
                boolean alreadyContinuous = Math.abs(next.min - expectedNextMin) <= CUSTOM_SCALE_EPSILON;
                boolean integerStyleContinuous = isWholeNumber(current.max)
                        && isWholeNumber(next.min)
                        && Math.abs(next.min - (current.max + 1.0)) <= CUSTOM_SCALE_EPSILON;

                if (alreadyContinuous) {
                    normalizedMax = current.max;
                } else if (integerStyleContinuous) {
                    normalizedMax = roundToTwoDecimals(next.min - CUSTOM_SCALE_STEP);
                } else {
                    Toast.makeText(this, "Custom scale must cover every mark without gaps", Toast.LENGTH_LONG).show();
                    return null;
                }
            }

            normalizedRules.add(new Graderule(current.min, normalizedMax, current.gradePoint));
        }

        Graderule lastRule = normalizedRules.get(normalizedRules.size() - 1);
        if (Math.abs(lastRule.max - 100.0) > CUSTOM_SCALE_EPSILON) {
            Toast.makeText(this, "Custom scale must end at 100.00", Toast.LENGTH_SHORT).show();
            return null;
        }

        return normalizedRules;
    }

    private boolean isWholeNumber(double value) {
        return Math.abs(value - Math.rint(value)) <= CUSTOM_SCALE_EPSILON;
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private void saveCustomScale(String name, List<Graderule> rules) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String existing = prefs.getString(CUSTOM_SCALES_KEY, "{}");
        List<Graderule> sortedRules = new ArrayList<>(rules);
        Collections.sort(sortedRules, Comparator.comparingDouble(rule -> rule.min));

        try {
            JSONObject allScales = new JSONObject(existing);
            JSONArray rulesArray = new JSONArray();

            for (Graderule rule : sortedRules) {
                JSONObject ruleObj = new JSONObject();
                ruleObj.put("min", rule.min);
                ruleObj.put("max", rule.max);
                ruleObj.put("gp", rule.gradePoint);
                rulesArray.put(ruleObj);
            }

            allScales.put(name, rulesArray);
            prefs.edit().putString(CUSTOM_SCALES_KEY, allScales.toString()).apply();

            if (!customScaleNames.contains(name)) {
                customScaleNames.add(name);
            }
            Collections.sort(customScaleNames, String.CASE_INSENSITIVE_ORDER);
            refreshUniversityDropdown();

        } catch (JSONException e) {
            Toast.makeText(this, "Error saving scale", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadCustomScales() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String existing = prefs.getString(CUSTOM_SCALES_KEY, "{}");

        customScaleNames.clear();

        try {
            JSONObject allScales = new JSONObject(existing);
            java.util.Iterator<String> keys = allScales.keys();
            while (keys.hasNext()) {
                customScaleNames.add(keys.next());
            }
            Collections.sort(customScaleNames, String.CASE_INSENSITIVE_ORDER);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        refreshUniversityDropdown();
    }

    private University loadCustomScaleByName(String name) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String existing = prefs.getString(CUSTOM_SCALES_KEY, "{}");

        try {
            JSONObject allScales = new JSONObject(existing);
            if (allScales.has(name)) {
                JSONArray rulesArray = allScales.getJSONArray(name);
                Graderule[] rules = new Graderule[rulesArray.length()];
                for (int i = 0; i < rulesArray.length(); i++) {
                    JSONObject ruleObj = rulesArray.getJSONObject(i);
                    rules[i] = new Graderule(
                            ruleObj.getDouble("min"),
                            ruleObj.getDouble("max"),
                            ruleObj.getDouble("gp")
                    );
                }
                return new University(name, new Percentagepolicy(rules));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void addGradeRow(LinearLayout container) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_grade_row, container, false);
        container.addView(row);
    }

    private void addCourse() {
        String universityName = universitySpinner.getText().toString().trim();
        String name = courseNameInput.getText().toString().trim();
        String gradeText = gradeInput.getText().toString().trim();
        String creditText = creditInput.getText().toString().trim();
        boolean isRelative = isRelativeUniversity(universityName);

        if (universityName.isEmpty()) {
            Toast.makeText(this, "Please select a university first", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!"Custom".equals(universityName)
                && !isSavedCustomScale(universityName)
                && !isRelative
                && Universityfactory.getUniversity(universityName) == null) {
            Toast.makeText(this, "Please select a valid university policy from the list", Toast.LENGTH_SHORT).show();
            return;
        }

        if (activeUniversityName != null && !activeUniversityName.equalsIgnoreCase(universityName)) {
            Toast.makeText(this, "Reset the list before switching universities", Toast.LENGTH_SHORT).show();
            return;
        }

        if (gradeText.isEmpty() || creditText.isEmpty()) {
            Toast.makeText(this, isRelative
                    ? "Enter official grade points and credit hours"
                    : "Enter marks and credit hours", Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.isEmpty()) {
            name = "Course " + (courseList.size() + 1);
        }

        double gradeValue;
        int credit;
        try {
            gradeValue = Double.parseDouble(gradeText);
            credit = Integer.parseInt(creditText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isRelative) {
            if (gradeValue < 0 || gradeValue > 4.0) {
                Toast.makeText(this, "Grade points must be between 0.00 and 4.00", Toast.LENGTH_SHORT).show();
                return;
            }
        } else if (gradeValue < 0 || gradeValue > 100) {
            Toast.makeText(this, "Marks must be between 0 and 100", Toast.LENGTH_SHORT).show();
            return;
        }

        if (credit <= 0 || credit > 4) {
            Toast.makeText(this, "Credit hours must be between 1 and 4", Toast.LENGTH_SHORT).show();
            return;
        }

        courseList.add(new Course(name, gradeValue, credit, isRelative));
        adapter.notifyItemInserted(courseList.size() - 1);
        activeUniversityName = universityName;
        clearCalculatedResultState();

        courseNameInput.setText("");
        gradeInput.setText("");
        creditInput.setText("");
    }

    @Override
    public void onEditCourse(int position) {
        if (position == RecyclerView.NO_POSITION || position < 0 || position >= courseList.size()) {
            return;
        }

        Course course = courseList.get(position);
        boolean isRelativeCourse = course.usesGradePoints;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_relative_info, null);
        TextView dialogTitle = dialogView.findViewById(R.id.dialogTitle);
        TextView dialogDescription = dialogView.findViewById(R.id.dialogDescription);
        TextInputLayout nameLayout = dialogView.findViewById(R.id.meanInputLayout);
        TextInputLayout valueLayout = dialogView.findViewById(R.id.sdInputLayout);
        TextInputEditText nameInput = dialogView.findViewById(R.id.meanInput);
        TextInputEditText valueInput = dialogView.findViewById(R.id.sdInput);

        dialogTitle.setText("Edit Course");
        dialogDescription.setText("Update this course and save the corrected details.");
        nameLayout.setHint("Course Name");
        valueLayout.setVisibility(View.VISIBLE);
        valueLayout.setHint(isRelativeCourse ? "Official Grade Points (0.00 - 4.00)" : "Marks");

        LinearLayout container = (LinearLayout) valueLayout.getParent();
        TextInputLayout creditLayout = new TextInputLayout(this);
        creditLayout.setHint("Credit Hours");
        TextInputEditText creditEdit = new TextInputEditText(this);
        creditEdit.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        creditLayout.addView(creditEdit);
        container.addView(creditLayout);

        nameInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        valueInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        nameInput.setText(course.name);
        valueInput.setText(String.format(Locale.getDefault(), "%.2f", course.gradeValue));
        creditEdit.setText(String.valueOf(course.creditHours));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String updatedName = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
                    String updatedValueText = valueInput.getText() == null ? "" : valueInput.getText().toString().trim();
                    String updatedCreditText = creditEdit.getText() == null ? "" : creditEdit.getText().toString().trim();

                    if (updatedName.isEmpty() || updatedValueText.isEmpty() || updatedCreditText.isEmpty()) {
                        Toast.makeText(this, "Please fill all course fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double updatedValue;
                    int updatedCredits;
                    try {
                        updatedValue = Double.parseDouble(updatedValueText);
                        updatedCredits = Integer.parseInt(updatedCreditText);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (isRelativeCourse) {
                        if (updatedValue < 0 || updatedValue > 4.0) {
                            Toast.makeText(this, "Grade points must be between 0.00 and 4.00", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } else if (updatedValue < 0 || updatedValue > 100) {
                        Toast.makeText(this, "Marks must be between 0 and 100", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (updatedCredits <= 0 || updatedCredits > 4) {
                        Toast.makeText(this, "Credit hours must be between 1 and 4", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    course.name = updatedName;
                    course.gradeValue = updatedValue;
                    course.creditHours = updatedCredits;
                    adapter.notifyItemChanged(position);
                    clearCalculatedResultState();
                    dialog.dismiss();
                }));

        dialog.show();
    }

    @Override
    public void onDeleteCourse(int position) {
        if (position == RecyclerView.NO_POSITION || position < 0 || position >= courseList.size()) {
            return;
        }

        courseList.remove(position);
        adapter.notifyItemRemoved(position);
        adapter.notifyItemRangeChanged(position, courseList.size() - position);

        if (courseList.isEmpty()) {
            activeUniversityName = null;
            clearCalculatedResultState();
        } else {
            clearCalculatedResultState();
        }
    }

    private void calculateGPA() {
        if (courseList.isEmpty()) {
            Toast.makeText(this, "Add at least one course first", Toast.LENGTH_SHORT).show();
            return;
        }

        String universityName = universitySpinner.getText().toString().trim();

        if (universityName.isEmpty()) {
            Toast.makeText(this, "Please select a university", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isRelative = isRelativeUniversity(universityName);

        if (!"Custom".equals(universityName)
                && !isSavedCustomScale(universityName)
                && !isRelative
                && Universityfactory.getUniversity(universityName) == null) {
            Toast.makeText(this, "Selected policy is not valid. Please choose from the list.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (activeUniversityName != null && !activeUniversityName.equalsIgnoreCase(universityName)) {
            Toast.makeText(this, "Selected university does not match the added courses", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isCustomSelection = isCustomScaleSelection(universityName);

        if (isSavedCustomScale(universityName)) {
            selectedUniversity = loadCustomScaleByName(universityName);
        } else if ("Custom".equals(universityName)) {
            if (customRules.isEmpty()) {
                Toast.makeText(this, "Please add custom grade rules first", Toast.LENGTH_LONG).show();
                showCustomGradeScaleDialog();
                return;
            }
            selectedUniversity = new University("Custom",
                    new Percentagepolicy(customRules.toArray(new Graderule[0])));
        } else if (isRelative) {
            selectedUniversity = null;
        } else {
            selectedUniversity = Universityfactory.getUniversity(universityName);
        }

        if (!isRelative && selectedUniversity == null) {
            Toast.makeText(this, "University not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalPoints = 0;
        int totalCredits = 0;
        breakdownItems.clear();

        for (Course course : courseList) {
            double gradePoint;
            if (course.usesGradePoints) {
                gradePoint = course.gradeValue;
            } else {
                double courseValue = isCustomSelection
                        ? roundToTwoDecimals(course.gradeValue)
                        : course.gradeValue;
                gradePoint = selectedUniversity.getGradePolicy().getGradePoint(courseValue);
                if (isCustomSelection && gradePoint == 0.0 && course.gradeValue > 0) {
                    Toast.makeText(this, "Custom scale does not cover marks for " + course.name, Toast.LENGTH_LONG).show();
                    return;
                }
            }
            double finalPoints = gradePoint * course.creditHours;
            totalPoints += finalPoints;
            totalCredits += course.creditHours;
            String inputLabel = course.usesGradePoints
                    ? String.format(Locale.getDefault(), "Official GP: %.2f", course.gradeValue)
                    : String.format(Locale.getDefault(), "Marks: %.2f", course.gradeValue);
            breakdownItems.add(new BreakdownItem(course.name, inputLabel, course.creditHours, gradePoint, finalPoints));
        }

        if (totalCredits == 0) {
            gpaResult.setText("0.00");
            return;
        }

        currentGPA = totalPoints / totalCredits;
        gpaResult.setText(formatGpaForUniversity(universityName, currentGPA));
        setGPAColor(currentGPA);
        breakdownAdapter.notifyDataSetChanged();
        setBreakdownVisibility(true);
        animateResultCard();
        animateBreakdownSection();

        saveBtn.setVisibility(View.VISIBLE);
        shareBtn.setVisibility(View.VISIBLE);
    }

    private void animateResultCard() {
        resultCard.setScaleX(0.97f);
        resultCard.setScaleY(0.97f);
        resultCard.setAlpha(0.92f);
        resultCard.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(220)
                .start();

        gpaResult.setScaleX(0.94f);
        gpaResult.setScaleY(0.94f);
        gpaResult.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .start();
    }

    private void animateBreakdownSection() {
        breakdownLabel.setAlpha(0f);
        breakdownSubtitle.setAlpha(0f);
        breakdownRecyclerView.setAlpha(0f);
        breakdownLabel.animate().alpha(1f).setDuration(160).start();
        breakdownSubtitle.animate().alpha(1f).setDuration(180).setStartDelay(40).start();
        breakdownRecyclerView.animate().alpha(1f).setDuration(220).setStartDelay(80).start();
    }

    private void clearCalculatedResultState() {
        currentGPA = 0;
        gpaResult.setText("0.00");
        breakdownItems.clear();
        breakdownAdapter.notifyDataSetChanged();
        setBreakdownVisibility(false);
        applyTheme(isNightMode);
        saveBtn.setVisibility(View.GONE);
        shareBtn.setVisibility(View.GONE);
    }

    private void setBreakdownVisibility(boolean visible) {
        int visibility = visible ? View.VISIBLE : View.GONE;
        breakdownLabel.setVisibility(visibility);
        breakdownSubtitle.setVisibility(visibility);
        breakdownRecyclerView.setVisibility(visibility);
    }

    private void setGPAColor(double gpa) {
        ArgbEvaluator evaluator = new ArgbEvaluator();
        int color;

        int RED = Color.parseColor("#EF4444");
        int YELLOW = Color.parseColor("#F59E0B");
        int BLUE = Color.parseColor("#3B82F6");
        int GREEN = Color.parseColor("#10B981");

        if (gpa <= 2.0) {
            float fraction = (float) (gpa / 2.0);
            color = (int) evaluator.evaluate(fraction, RED, YELLOW);
        } else if (gpa <= 3.0) {
            float fraction = (float) ((gpa - 2.0) / 1.0);
            color = (int) evaluator.evaluate(fraction, YELLOW, BLUE);
        } else {
            float fraction = (float) ((gpa - 3.0) / 1.0);
            color = (int) evaluator.evaluate(Math.min(fraction, 1.0f), BLUE, GREEN);
        }

        gpaResult.setTextColor(color);
    }

    private void resetAll() {
        courseList.clear();
        adapter.notifyDataSetChanged();
        activeUniversityName = null;
        clearCalculatedResultState();
    }

    private void shareGPA() {
        String university = universitySpinner.getText().toString();
        String message = "Hey! I just calculated my GPA using SmartGPA.\n\n" +
                "University: " + university + "\n" +
                "GPA: " + formatGpaForUniversity(university, currentGPA) + "\n" +
                "Courses: " + courseList.size() + "\n\n" +
                "Download SmartGPA to track yours!";

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, message);
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, "Share GPA via");
        startActivity(shareIntent);
    }

    private void showSaveDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_relative_info, null);

        TextView dialogTitle = view.findViewById(R.id.dialogTitle);
        TextView dialogDescription = view.findViewById(R.id.dialogDescription);
        TextInputLayout meanInputLayout = view.findViewById(R.id.meanInputLayout);
        TextInputLayout sdInputLayout = view.findViewById(R.id.sdInputLayout);
        TextInputEditText meanInput = view.findViewById(R.id.meanInput);

        dialogTitle.setText("Save Result");
        dialogDescription.setText("Enter a name for this semester's result (e.g., 'Spring 2024') to save it to your history.");
        meanInputLayout.setHint("Semester Name");
        meanInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        sdInputLayout.setVisibility(View.GONE);

        builder.setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    if (meanInput.getText() != null) {
                        String semesterName = meanInput.getText().toString().trim();
                        if (semesterName.isEmpty()) semesterName = "Semester";
                        saveResult(semesterName);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveResult(String semesterName) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String existing = prefs.getString(SAVED_RESULTS_KEY, "[]");

        try {
            JSONArray jsonArray = new JSONArray(existing);
            JSONObject result = new JSONObject();
            String universityName = universitySpinner.getText().toString().trim();
            result.put("semester", semesterName);
            result.put("university", universityName);
            result.put("gpa", formatGpaForUniversity(universityName, currentGPA));
            result.put("courses", String.valueOf(courseList.size()));
            result.put("credits", getTotalCredits());
            jsonArray.put(result);

            prefs.edit().putString(SAVED_RESULTS_KEY, jsonArray.toString()).apply();
            Toast.makeText(this, "Result saved successfully!", Toast.LENGTH_SHORT).show();
        } catch (JSONException e) {
            Toast.makeText(this, "Error saving result", Toast.LENGTH_SHORT).show();
        }
    }

    private int getTotalCredits() {
        int totalCredits = 0;
        for (Course course : courseList) {
            totalCredits += course.creditHours;
        }
        return totalCredits;
    }
}
