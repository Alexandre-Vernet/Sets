package com.avernet.setsapi.user;

import com.avernet.setsapi.exception.ApiException;
import com.avernet.setsapi.error.ErrorCodeEnum;
import org.springframework.http.HttpStatus;

public class UserNotFoundException extends ApiException {
    public UserNotFoundException() {
        super(ErrorCodeEnum.USER_NOT_FOUND, "Cet utilisateur n'existe pas", HttpStatus.NOT_FOUND);
    }
}
