package com.avernet.setsapi.workout;

import com.avernet.setsapi.config.GenericMapper;
import com.avernet.setsapi.history.HistoryMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {HistoryMapper.class})
public interface WorkoutMapper extends GenericMapper<Workout, WorkoutEntity> {
}
