package com.twinbyte.smartgpa;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Locale;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    public interface CourseActionListener {
        void onEditCourse(int position);
        void onDeleteCourse(int position);
    }

    private final ArrayList<Course> courses;
    private final CourseActionListener actionListener;
    private int lastAnimatedPosition = -1;

    public CourseAdapter(ArrayList<Course> courses, CourseActionListener actionListener) {
        this.courses = courses;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course course = courses.get(position);
        holder.courseName.setText(course.name);
        if (course.usesGradePoints) {
            holder.courseGrade.setText(String.format(Locale.getDefault(), "GP %.2f", course.gradeValue));
        } else {
            holder.courseGrade.setText(String.format(Locale.getDefault(), "Marks %.2f", course.gradeValue));
        }
        holder.courseCredit.setText(String.format(Locale.getDefault(), "%d CH", course.creditHours));
        holder.editButton.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onEditCourse(holder.getBindingAdapterPosition());
            }
        });
        holder.deleteButton.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onDeleteCourse(holder.getBindingAdapterPosition());
            }
        });
        animateItem(holder.itemView, position);
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    private void animateItem(View itemView, int position) {
        if (position <= lastAnimatedPosition) {
            itemView.setAlpha(1f);
            itemView.setTranslationY(0f);
            return;
        }

        lastAnimatedPosition = position;
        itemView.setAlpha(0f);
        itemView.setTranslationY(24f);
        itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .start();
    }

    public static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView courseName, courseGrade, courseCredit;
        MaterialButton editButton, deleteButton;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            courseName = itemView.findViewById(R.id.itemCourseName);
            courseGrade = itemView.findViewById(R.id.itemCourseGrade);
            courseCredit = itemView.findViewById(R.id.itemCourseCredit);
            editButton = itemView.findViewById(R.id.editCourseBtn);
            deleteButton = itemView.findViewById(R.id.deleteCourseBtn);
        }
    }
}
