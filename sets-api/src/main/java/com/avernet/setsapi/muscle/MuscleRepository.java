package com.avernet.setsapi.muscle;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MuscleRepository extends JpaRepository<MuscleEntity, Long> {

    List<MuscleEntity> findAllByOrderByMuscleGroupNameAsc();
}
