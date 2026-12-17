package com.example.workoutlogger;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    public interface OnItemActionListener {
        void onEditClick(WorkoutModel workout);
        void onDeleteClick(WorkoutModel workout);
    }

    private List<WorkoutModel> workoutList;
    private final OnItemActionListener listener;

    public WorkoutAdapter(List<WorkoutModel> workoutList, OnItemActionListener listener) {
        this.workoutList = workoutList;
        this.listener = listener;
    }

    public void updateData(List<WorkoutModel> newList) {
        this.workoutList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        WorkoutModel item = workoutList.get(position);
        String category = item.getCategory();
        holder.tvCategory.setText(category.toUpperCase(Locale.ROOT));
        applyCategoryVisuals(holder, category);

        holder.tvExercise.setText(item.getExerciseName());

        double weight = item.getWeight();
        String weightStr = (weight == Math.floor(weight))
                ? String.format(Locale.US, "%.0f", weight)
                : String.format(Locale.US, "%.1f", weight);
        holder.tvDetail.setText(String.format(Locale.US, "%s kg × %d reps", weightStr, item.getReps()));

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(item));
    }

    private void applyCategoryVisuals(WorkoutViewHolder holder, String category) {
        Context context = holder.itemView.getContext();
        int bgColorRes;
        int textColorRes;
        int silhouetteRes;

        switch (category.toLowerCase(Locale.ROOT)) {
            case "pull":
                bgColorRes = R.color.cat_pull_bg;
                textColorRes = R.color.cat_pull_text;
                silhouetteRes = R.drawable.ic_silhouette_pull;
                break;
            case "legs":
                bgColorRes = R.color.cat_legs_bg;
                textColorRes = R.color.cat_legs_text;
                silhouetteRes = R.drawable.ic_silhouette_legs;
                break;
            case "cardio":
                bgColorRes = R.color.cat_cardio_bg;
                textColorRes = R.color.cat_cardio_text;
                silhouetteRes = R.drawable.ic_silhouette_cardio;
                break;
            default:
                bgColorRes = R.color.cat_push_bg;
                textColorRes = R.color.cat_push_text;
                silhouetteRes = R.drawable.ic_silhouette_push;
                break;
        }

        ColorStateList bgTint = ColorStateList.valueOf(ContextCompat.getColor(context, bgColorRes));
        int accentColor = ContextCompat.getColor(context, textColorRes);

        holder.tvCategory.setBackgroundTintList(bgTint);
        holder.tvCategory.setTextColor(accentColor);

        holder.boxSilhouette.setBackgroundTintList(bgTint);
        holder.ivSilhouette.setImageResource(silhouetteRes);
        holder.ivSilhouette.setImageTintList(ColorStateList.valueOf(accentColor));
    }

    @Override
    public int getItemCount() {
        return workoutList.size();
    }

    static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        View boxSilhouette;
        ImageView ivSilhouette;
        TextView tvCategory, tvExercise, tvDetail;
        ImageButton btnEdit, btnDelete;

        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            boxSilhouette = itemView.findViewById(R.id.boxItemSilhouette);
            ivSilhouette = itemView.findViewById(R.id.ivItemSilhouette);
            tvCategory = itemView.findViewById(R.id.tvItemCategory);
            tvExercise = itemView.findViewById(R.id.tvItemExercise);
            tvDetail = itemView.findViewById(R.id.tvItemDetail);
            btnEdit = itemView.findViewById(R.id.btnItemEdit);
            btnDelete = itemView.findViewById(R.id.btnItemDelete);
        }
    }
}
