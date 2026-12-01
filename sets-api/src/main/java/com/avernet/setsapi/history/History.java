package com.avernet.setsapi.history;

import com.avernet.setsapi.exercise.Exercise;
import com.avernet.setsapi.workout.Workout;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class History {
    Long id;
    Float weight;
    Short reps;
    Boolean unilateral;
    Integer duration;
    Workout workout;
    Exercise exercise;
}
