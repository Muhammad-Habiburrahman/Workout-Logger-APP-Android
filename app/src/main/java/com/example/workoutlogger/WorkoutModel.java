package com.example.workoutlogger;

public class WorkoutModel {
    private int id;
    private String category;
    private String exerciseName;
    private double weight;
    private int reps;

    public WorkoutModel(int id, String category, String exerciseName, double weight, int reps) {
        this.id = id;
        this.category = category;
        this.exerciseName = exerciseName;
        this.weight = weight;
        this.reps = reps;
    }

    public int getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public int getReps() {
        return reps;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }
}