package com.avernet.setsapi.exercisemuscle;

import com.avernet.setsapi.exercise.Exercise;
import com.avernet.setsapi.muscle.Muscle;

import java.util.List;

public record ExerciseMuscleAddedToWorkout(Exercise exercise, List<Muscle> muscles, Boolean addedToWorkout) {
}
