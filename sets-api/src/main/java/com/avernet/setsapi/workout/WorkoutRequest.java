package com.avernet.setsapi.workout;

import com.avernet.setsapi.history.History;

public record WorkoutRequest(
    Workout workout,
    History history
) {
}
