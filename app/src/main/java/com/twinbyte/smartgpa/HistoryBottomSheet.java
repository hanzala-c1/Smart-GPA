package com.twinbyte.smartgpa;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HistoryBottomSheet extends BottomSheetDialogFragment {

    private static final String PREFS_NAME = "SmartGPA_Prefs";
    private static final String SAVED_RESULTS_KEY = "saved_results";

    private RecyclerView recyclerView;
    private LinearLayout emptyState;
    private List<SavedResult> resultList = new ArrayList<>();
    private HistoryAdapter historyAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history_bottom_sheet, container, false);

        recyclerView = view.findViewById(R.id.historyRecyclerView);
        emptyState = view.findViewById(R.id.emptyState);
        MaterialButton clearAllBtn = view.findViewById(R.id.clearAllBtn);

        historyAdapter = new HistoryAdapter(resultList, this::deleteResult);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(historyAdapter);

        loadResults();

        clearAllBtn.setOnClickListener(v -> clearAllResults());

        return view;
    }

    private void loadResults() {
        SharedPreferences prefs = requireContext()
                .getSharedPreferences(PREFS_NAME, 0);
        String json = prefs.getString(SAVED_RESULTS_KEY, "[]");

        resultList.clear();

        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                resultList.add(new SavedResult(
                        obj.getString("semester"),
                        obj.getString("university"),
                        obj.getString("gpa"),
                        obj.getString("courses"),
                        obj.optInt("credits", 0)
                ));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        updateUI();
    }

    private void updateUI() {
        if (resultList.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
        historyAdapter.notifyDataSetChanged();
    }

    private void deleteResult(int position) {
        resultList.remove(position);
        saveResults();
        updateUI();
        Toast.makeText(getContext(), "Result deleted", Toast.LENGTH_SHORT).show();
    }

    private void clearAllResults() {
        resultList.clear();
        saveResults();
        updateUI();
        Toast.makeText(getContext(), "All results cleared", Toast.LENGTH_SHORT).show();
    }

    private void saveResults() {
        JSONArray array = new JSONArray();
        try {
            for (SavedResult result : resultList) {
                JSONObject obj = new JSONObject();
                obj.put("semester", result.semester);
                obj.put("university", result.university);
                obj.put("gpa", result.gpa);
                obj.put("courses", result.courses);
                obj.put("credits", result.credits);
                array.put(obj);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        requireContext()
                .getSharedPreferences(PREFS_NAME, 0)
                .edit()
                .putString(SAVED_RESULTS_KEY, array.toString())
                .apply();
    }

    // ── SavedResult Model ─────────────────────────────────────────
    public static class SavedResult {
        String semester;
        String university;
        String gpa;
        String courses;
        int credits;

        public SavedResult(String semester, String university,
                           String gpa, String courses, int credits) {
            this.semester = semester;
            this.university = university;
            this.gpa = gpa;
            this.courses = courses;
            this.credits = credits;
        }
    }

    // ── HistoryAdapter ────────────────────────────────────────────
    public static class HistoryAdapter
            extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

        private final List<SavedResult> results;
        private final OnDeleteListener deleteListener;

        public interface OnDeleteListener {
            void onDelete(int position);
        }

        public HistoryAdapter(List<SavedResult> results,
                              OnDeleteListener deleteListener) {
            this.results = results;
            this.deleteListener = deleteListener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_saved_result, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            SavedResult result = results.get(position);
            holder.gpa.setText(result.gpa);
            holder.semester.setText(result.semester);
            holder.university.setText(result.university);
            if (result.credits > 0) {
                holder.courses.setText(result.courses + " courses  •  " + result.credits + " CH");
            } else {
                holder.courses.setText(result.courses + " courses");
            }
            holder.deleteBtn.setOnClickListener(v ->
                    deleteListener.onDelete(holder.getAdapterPosition()));
        }

        @Override
        public int getItemCount() {
            return results.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView gpa, semester, university, courses;
            MaterialButton deleteBtn;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                gpa = itemView.findViewById(R.id.resultGpa);
                semester = itemView.findViewById(R.id.resultSemester);
                university = itemView.findViewById(R.id.resultUniversity);
                courses = itemView.findViewById(R.id.resultCourses);
                deleteBtn = itemView.findViewById(R.id.deleteBtn);
            }
        }
    }
}
