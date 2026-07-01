package com.twinbyte.smartgpa;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class BreakdownAdapter extends RecyclerView.Adapter<BreakdownAdapter.BreakdownViewHolder> {

    private final List<BreakdownItem> items;
    private int lastAnimatedPosition = -1;

    public BreakdownAdapter(List<BreakdownItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public BreakdownViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_breakdown, parent, false);
        return new BreakdownViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BreakdownViewHolder holder, int position) {
        BreakdownItem item = items.get(position);
        holder.courseName.setText(item.courseName);
        holder.inputValue.setText(item.inputLabel);
        holder.credits.setText(String.format(Locale.getDefault(), "Credits: %d", item.credits));
        holder.gradePoint.setText(String.format(Locale.getDefault(), "GP: %.2f", item.gradePoint));
        holder.finalPoints.setText(String.format(Locale.getDefault(), "Final Points: %.2f", item.finalPoints));
        animateItem(holder.itemView, position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private void animateItem(View itemView, int position) {
        if (position <= lastAnimatedPosition) {
            itemView.setAlpha(1f);
            itemView.setTranslationY(0f);
            return;
        }

        lastAnimatedPosition = position;
        itemView.setAlpha(0f);
        itemView.setTranslationY(20f);
        itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .setStartDelay(position * 35L)
                .start();
    }

    static class BreakdownViewHolder extends RecyclerView.ViewHolder {
        TextView courseName;
        TextView inputValue;
        TextView credits;
        TextView gradePoint;
        TextView finalPoints;

        BreakdownViewHolder(@NonNull View itemView) {
            super(itemView);
            courseName = itemView.findViewById(R.id.breakdownCourseName);
            inputValue = itemView.findViewById(R.id.breakdownInputValue);
            credits = itemView.findViewById(R.id.breakdownCredits);
            gradePoint = itemView.findViewById(R.id.breakdownGradePoint);
            finalPoints = itemView.findViewById(R.id.breakdownFinalPoints);
        }
    }
}
