package com.avernet.setsapi.userexercise;

import com.avernet.setsapi.exercise.Exercise;
import com.avernet.setsapi.user.User;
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
public class UserExercise {
    Long id;
    Integer order;
    User user;
    Exercise exercise;
}
