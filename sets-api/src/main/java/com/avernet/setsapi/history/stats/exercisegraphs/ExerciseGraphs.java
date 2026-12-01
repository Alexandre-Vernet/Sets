package com.avernet.setsapi.history.stats.exercisegraphs;

import com.avernet.setsapi.exercise.Exercise;
import com.avernet.setsapi.history.stats.HistoryPoint;

import java.util.List;

public record ExerciseGraphs(
    Exercise exercise,
    List<HistoryPoint> historyPoints,
    Double totalWeight,
    Float maxWeight,
    Long totalReps
) {
}
