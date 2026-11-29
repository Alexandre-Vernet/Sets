package com.avernet.setsapi.exercise;

import com.avernet.setsapi.exception.ApiException;
import com.avernet.setsapi.error.ErrorCodeEnum;
import org.springframework.http.HttpStatus;

public class ExerciseNotFoundException extends ApiException {
    public ExerciseNotFoundException() {
        super(ErrorCodeEnum.EXERCISE_NOT_FOUND, "Cet exercice n'existe pas", HttpStatus.NOT_FOUND);
    }
}
