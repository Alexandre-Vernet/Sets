package com.avernet.setsapi.user;

import com.avernet.setsapi.config.GenericMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper extends GenericMapper<User, UserEntity> {
}
