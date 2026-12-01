package com.avernet.setsapi.history.stats;

import com.avernet.setsapi.exercise.Exercise;

import java.util.List;

public record UserExercisesCountTotalWorkout(
    Long countTotalDaysWorkout,
    List<Exercise> exercises
){}
