package com.avernet.setsapi.muscle;

import com.avernet.setsapi.musclegroup.MuscleGroup;

public record Muscle(
    Long id,
    String name,
    MuscleGroup muscleGroup
) {
}
