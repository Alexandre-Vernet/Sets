package com.avernet.setsapi.muscle;

import com.avernet.setsapi.config.GenericMapper;
import com.avernet.setsapi.exercisemuscle.ExerciseMuscleEntity;
import com.avernet.setsapi.musclegroup.MuscleGroupMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = MuscleGroupMapper.class)
public interface MuscleMapper extends GenericMapper<Muscle, MuscleEntity> {

    @Override
    @Mapping(target = "muscleGroup", source = "muscleGroup")
    Muscle toDto(MuscleEntity muscleEntity);

    default Muscle map(ExerciseMuscleEntity exerciseMuscleEntity) {
        return toDto(exerciseMuscleEntity.getMuscle());
    }
}
