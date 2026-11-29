package com.avernet.setsapi.gym;

import com.avernet.setsapi.config.GenericMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GymMapper extends GenericMapper<Gym, GymEntity> {
}
