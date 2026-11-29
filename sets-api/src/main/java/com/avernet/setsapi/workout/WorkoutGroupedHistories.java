package com.avernet.setsapi.workout;

import com.avernet.setsapi.gym.Gym;
import com.avernet.setsapi.history.HistoryGroup;
import com.avernet.setsapi.musclegroup.MuscleGroup;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class WorkoutGroupedHistories {
    WorkoutSummary workoutSummary;
    List<HistoryGroup> historyGroups;
    MuscleGroup muscleGroup;
    Gym gym;
}
