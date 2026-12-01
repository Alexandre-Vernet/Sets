package com.avernet.setsapi.musclegroup;

import java.time.LocalDateTime;

public record MuscleGroupExerciseCountEntity(
    MuscleGroupEntity muscleGroup,
    Long exerciseCount,
    LocalDateTime lastWorkout
) {
}
