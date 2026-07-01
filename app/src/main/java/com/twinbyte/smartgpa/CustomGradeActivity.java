package com.twinbyte.smartgpa;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Activity to manage Custom Grading Scale.
 * Logic implementation only, assuming UI IDs: minInput, maxInput, gpInput, saveBtn.
 */
public class CustomGradeActivity extends AppCompatActivity {

    // Input fields from UI
    private EditText minInput, maxInput, gpInput;
    private Button saveBtn;

    // ArrayList to store multiple grading ranges
    private ArrayList<GradeScale> gradingScaleList;

    // SharedPreferences name
    private static final String PREFS_NAME = "GPA_Prefs";
    private static final String SCALE_KEY = "GradingScale";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // User stated UI is finished, assuming the layout name is activity_custom_grade or similar
        // Since I don't have the exact layout name for the activity, I'll use placeholders.
        // setContentView(R.layout.activity_custom_grade); 

        // Initializing UI components
        minInput = findViewById(R.id.minInput);
        maxInput = findViewById(R.id.maxInput);
        gpInput = findViewById(R.id.gpInput);
        saveBtn = findViewById(R.id.addCourseBtn); // Assuming this is the "Save/Add" button
        
        gradingScaleList = new ArrayList<>();

        // 5. Load saved grading scale list from SharedPreferences on start
        loadScale();

        if (saveBtn != null) {
            saveBtn.setOnClickListener(v -> addGradeRange());
        }
    }

    /**
     * 3. Logic to add a new grade range after validation.
     */
    private void addGradeRange() {
        String minStr = minInput.getText().toString().trim();
        String maxStr = maxInput.getText().toString().trim();
        String gpStr = gpInput.getText().toString().trim();

        // Ensure fields are not empty
        if (minStr.isEmpty() || maxStr.isEmpty() || gpStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int min = Integer.parseInt(minStr);
        int max = Integer.parseInt(maxStr);
        double gp = Double.parseDouble(gpStr);

        // Validation: min must be less than max
        if (min >= max) {
            Toast.makeText(this, "Min must be less than Max", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation: gradePoints must be between 0.0 and 4.0
        if (gp < 0.0 || gp > 4.0) {
            Toast.makeText(this, "Grade points must be between 0.0 and 4.0", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation: the new range must not overlap with existing ranges
        for (GradeScale scale : gradingScaleList) {
            if ((min >= scale.min && min <= scale.max) || (max >= scale.min && max <= scale.max)) {
                Toast.makeText(this, "Range overlaps with an existing range", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // If valid: Create a GradeScale object and Add it to the ArrayList
        gradingScaleList.add(new GradeScale(min, max, gp));
        
        // 4. Save updated list to SharedPreferences
        saveScale();
        
        Toast.makeText(this, "Range added successfully", Toast.LENGTH_SHORT).show();
        
        // Clear the input fields
        minInput.setText("");
        maxInput.setText("");
        gpInput.setText("");
    }

    /**
     * 6. Function to return corresponding grade points for a given percentage.
     */
    public double getGradePoints(double percentage) {
        // Loop through the grading scale list
        for (GradeScale scale : gradingScaleList) {
            // Find the range where: percentage >= min AND percentage <= max
            if (percentage >= scale.min && percentage <= scale.max) {
                return scale.gradePoints;
            }
        }
        // Return 0.0 if no range is found
        return 0.0;
    }

    /**
     * 4. Save the grading scale list using SharedPreferences as a JSON string.
     */
    private void saveScale() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        JSONArray jsonArray = new JSONArray();
        try {
            for (GradeScale scale : gradingScaleList) {
                JSONObject obj = new JSONObject();
                obj.put("min", scale.min);
                obj.put("max", scale.max);
                obj.put("gp", scale.gradePoints);
                jsonArray.put(obj);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        
        editor.putString(SCALE_KEY, jsonArray.toString());
        editor.apply();
    }

    /**
     * 5. Load the saved grading scale list from SharedPreferences.
     */
    private void loadScale() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String json = prefs.getString(SCALE_KEY, "[]");
        
        try {
            JSONArray jsonArray = new JSONArray(json);
            gradingScaleList.clear();
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                gradingScaleList.add(new GradeScale(
                    obj.getInt("min"),
                    obj.getInt("max"),
                    obj.getDouble("gp")
                ));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}