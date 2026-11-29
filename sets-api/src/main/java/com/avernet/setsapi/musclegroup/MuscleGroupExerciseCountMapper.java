package com.avernet.setsapi.musclegroup;

import com.avernet.setsapi.config.GenericMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MuscleGroupExerciseCountMapper extends GenericMapper<MuscleGroupExerciseCount, MuscleGroupExerciseCountEntity> {
}
