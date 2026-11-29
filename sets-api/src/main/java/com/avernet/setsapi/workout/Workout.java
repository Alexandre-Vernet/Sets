package com.avernet.setsapi.workout;

import com.avernet.setsapi.gym.Gym;
import com.avernet.setsapi.history.History;
import com.avernet.setsapi.musclegroup.MuscleGroup;
import com.avernet.setsapi.user.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Workout {
    Long id;
    LocalDateTime date;
    User user;
    MuscleGroup muscleGroup;
    Gym gym;
    List<History> histories = new ArrayList<>();
}
