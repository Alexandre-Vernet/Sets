package com.avernet.setsapi.exercisemuscle;

import com.avernet.setsapi.exercise.Exercise;
import com.avernet.setsapi.muscle.Muscle;
import jakarta.validation.Valid;

import java.util.List;

public record ExerciseMuscle(@Valid Exercise exercise, List<Muscle> muscles) {
}
