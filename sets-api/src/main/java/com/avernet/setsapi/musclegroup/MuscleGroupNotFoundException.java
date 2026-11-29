package com.avernet.setsapi.musclegroup;

import com.avernet.setsapi.exception.ApiException;
import com.avernet.setsapi.error.ErrorCodeEnum;
import org.springframework.http.HttpStatus;

public class MuscleGroupNotFoundException extends ApiException {
    public MuscleGroupNotFoundException() {
        super(ErrorCodeEnum.MUSCLE_GROUP_NOT_FOUND, "Ce groupe musculaire n'existe pas", HttpStatus.NOT_FOUND);
    }
}
