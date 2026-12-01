package com.avernet.setsapi.gym;

import com.avernet.setsapi.error.ErrorCodeEnum;
import com.avernet.setsapi.exception.ApiException;
import com.avernet.setsapi.user.UserEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class GymService {

    @Resource
    private GymRepository gymRepository;

    @Resource
    private GymMapper gymMapper;

    @Transactional(readOnly = true)
    public List<Gym> findGyms(UserEntity userEntity) {
        return gymRepository.findByUserAndActiveTrueOrderByIdAsc(userEntity).stream().map(gymMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<Gym> findAllGyms(UserEntity userEntity) {
        return gymRepository.findByUserOrderByIdAsc(userEntity).stream().map(gymMapper::toDto).toList();
    }

    @Transactional
    public Gym create(UserEntity userEntity, Gym gym) {
        Optional<GymEntity> gymEntityExist = gymRepository.findByNameAndUser(gym.name(), userEntity);
        if (gymEntityExist.isPresent()) {
            throw new ApiException(ErrorCodeEnum.DUPLICATE_GYM, "Ce nom de salle existe déjà", HttpStatus.CONFLICT);
        }

        GymEntity gymEntity = gymMapper.toEntity(gym);
        gymEntity.setUser(userEntity);
        gymEntity.setActive(true);

        GymEntity gymCreated = gymRepository.save(gymEntity);

        return gymMapper.toDto(gymCreated);
    }

    @Transactional
    public Gym update(UserEntity userEntity, Long gymId, Gym gym) {
        GymEntity gymEntity = gymRepository.findByIdAndUser(gymId, userEntity)
            .orElseThrow(() -> new ApiException(ErrorCodeEnum.GYM_NOT_FOUND, "Cette salle n'existe pas", HttpStatus.NOT_FOUND));

        gymEntity.setName(gym.name());

        return gymMapper.toDto(gymEntity);
    }

    // Soft delete on purpose: past workouts keep pointing to this gym (workout.gym_id is
    // NOT NULL), so the row must stay for the history and the per-gym stats to remain valid.
    @Transactional
    public void deactivate(UserEntity userEntity, Long gymId) {
        GymEntity gymEntity = gymRepository.findByIdAndUser(gymId, userEntity)
            .orElseThrow(() -> new ApiException(ErrorCodeEnum.GYM_NOT_FOUND, "Cette salle n'existe pas", HttpStatus.NOT_FOUND));

        gymEntity.setActive(false);
    }

    @Transactional
    public Gym activate(UserEntity userEntity, Long gymId) {
        GymEntity gymEntity = gymRepository.findByIdAndUser(gymId, userEntity)
            .orElseThrow(() -> new ApiException(ErrorCodeEnum.GYM_NOT_FOUND, "Cette salle n'existe pas", HttpStatus.NOT_FOUND));

        gymEntity.setActive(true);

        return gymMapper.toDto(gymEntity);
    }
}
