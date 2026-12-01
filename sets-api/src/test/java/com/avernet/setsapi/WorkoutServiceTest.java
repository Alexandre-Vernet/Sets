package com.avernet.setsapi;

import com.avernet.setsapi.error.ErrorCodeEnum;
import com.avernet.setsapi.exception.ApiException;
import com.avernet.setsapi.exercise.ExerciseNotFoundException;
import com.avernet.setsapi.gym.Gym;
import com.avernet.setsapi.gym.GymEntity;
import com.avernet.setsapi.gym.GymRepository;
import com.avernet.setsapi.musclegroup.MuscleGroupNotFoundException;
import com.avernet.setsapi.user.UserNotFoundException;
import com.avernet.setsapi.exercise.ExerciseEntity;
import com.avernet.setsapi.exercise.ExerciseRepository;
import com.avernet.setsapi.history.History;
import com.avernet.setsapi.history.HistoryEntity;
import com.avernet.setsapi.history.HistoryMapper;
import com.avernet.setsapi.musclegroup.MuscleGroupEntity;
import com.avernet.setsapi.musclegroup.MuscleGroupRepository;
import com.avernet.setsapi.user.UserEntity;
import com.avernet.setsapi.user.UserRepository;
import com.avernet.setsapi.workout.Workout;
import com.avernet.setsapi.workout.WorkoutEntity;
import com.avernet.setsapi.workout.WorkoutGroupedHistories;
import com.avernet.setsapi.workout.WorkoutMapper;
import com.avernet.setsapi.workout.WorkoutRepository;
import com.avernet.setsapi.workout.WorkoutRequest;
import com.avernet.setsapi.workout.WorkoutService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Sql(scripts = "/data.sql")
public class WorkoutServiceTest {

    @Resource
    private WorkoutService service;

    @Resource
    private WorkoutRepository workoutRepository;

    @Resource
    private ExerciseRepository exerciseRepository;

    @Resource
    private MuscleGroupRepository muscleGroupRepository;

    @Resource
    private UserRepository userRepository;

    @Resource
    private WorkoutMapper workoutMapper;

    @Resource
    private HistoryMapper historyMapper;

    @Resource
    private GymRepository gymRepository;


    UserEntity userEntity;
    MuscleGroupEntity muscleGroupEntity;
    GymEntity gymEntity;

    @BeforeEach
    void setup() {
        userEntity = userRepository.findById(1L).orElseThrow(UserNotFoundException::new);
        muscleGroupEntity = muscleGroupRepository.findById(1L).orElseThrow(MuscleGroupNotFoundException::new);
        // gym_id is NOT NULL on workout: every test needs one to attach, by default.
        gymEntity = gymRepository.save(GymEntity.builder().name("Salle par défaut").active(true).user(userEntity).build());
    }


    @Test
    @Transactional
    void createWorkout_shouldCreateWorkout() {
        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(userEntity)
            .muscleGroup(muscleGroupEntity)
            .gym(gymEntity)
            .date(LocalDateTime.now())
            .histories(List.of())
            .build();

        ExerciseEntity exerciseEntity = exerciseRepository.findById(1L).orElseThrow(ExerciseNotFoundException::new);

        HistoryEntity historyEntity = HistoryEntity.builder()
            .exercise(exerciseEntity)
            .weight(50F)
            .reps((short) 10)
            .unilateral(true)
            .workout(workoutEntity)
            .build();


        Workout workout = workoutMapper.toDto(workoutEntity);
        History history = historyMapper.toDto(historyEntity);


        WorkoutRequest workoutRequest = new WorkoutRequest(workout, history);

        Workout workoutCreated = service.createWorkout(userEntity, workoutRequest);
        WorkoutEntity workoutEntityCreated = workoutRepository.findById(workoutCreated.getId()).orElse(null);
        assertNotNull(workoutCreated);
        assertNotNull(workoutEntityCreated);
        assertEquals(50F, workoutEntityCreated.getHistories().getFirst().getWeight());
        assertEquals((short) 10, workoutEntityCreated.getHistories().getFirst().getReps());
        assertTrue(workoutEntityCreated.getHistories().getFirst().getUnilateral());
        assertEquals(workoutEntityCreated.getId(), workoutCreated.getId());
    }

    @Test
    @Transactional
    void createWorkout_shouldLinkGymToWorkout() {
        GymEntity gymEntity = gymRepository.save(GymEntity.builder().name("Salle test").active(true).user(userEntity).build());

        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(userEntity)
            .muscleGroup(muscleGroupEntity)
            .date(LocalDateTime.now())
            .histories(List.of())
            .build();

        ExerciseEntity exerciseEntity = exerciseRepository.findById(1L).orElseThrow(ExerciseNotFoundException::new);

        HistoryEntity historyEntity = HistoryEntity.builder()
            .exercise(exerciseEntity)
            .weight(50F)
            .reps((short) 10)
            .unilateral(true)
            .workout(workoutEntity)
            .build();

        Workout workout = workoutMapper.toDto(workoutEntity);
        workout.setGym(new Gym(gymEntity.getId(), null, null, null));
        History history = historyMapper.toDto(historyEntity);

        WorkoutRequest workoutRequest = new WorkoutRequest(workout, history);

        Workout workoutCreated = service.createWorkout(userEntity, workoutRequest);
        WorkoutEntity workoutEntityCreated = workoutRepository.findById(workoutCreated.getId()).orElse(null);

        assertNotNull(workoutEntityCreated);
        assertNotNull(workoutEntityCreated.getGym());
        assertEquals(gymEntity.getId(), workoutEntityCreated.getGym().getId());
    }

    @Test
    @Transactional
    void createWorkout_shouldRejectAnotherUsersGym() {
        UserEntity otherUser = userRepository.findById(2L).orElseThrow(UserNotFoundException::new);
        GymEntity otherUserGym = gymRepository.save(GymEntity.builder().name("Salle d'un autre").active(true).user(otherUser).build());

        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(userEntity)
            .muscleGroup(muscleGroupEntity)
            .date(LocalDateTime.now())
            .histories(List.of())
            .build();

        ExerciseEntity exerciseEntity = exerciseRepository.findById(1L).orElseThrow(ExerciseNotFoundException::new);

        HistoryEntity historyEntity = HistoryEntity.builder()
            .exercise(exerciseEntity)
            .weight(50F)
            .reps((short) 10)
            .unilateral(true)
            .workout(workoutEntity)
            .build();

        Workout workout = workoutMapper.toDto(workoutEntity);
        workout.setGym(new Gym(otherUserGym.getId(), null, null, null));
        History history = historyMapper.toDto(historyEntity);

        WorkoutRequest workoutRequest = new WorkoutRequest(workout, history);

        ApiException exception = assertThrows(ApiException.class, () -> service.createWorkout(userEntity, workoutRequest));
        assertEquals(ErrorCodeEnum.GYM_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void shouldFindExistingWorkoutIfAlreadyExist() {
        LocalDate localDate = LocalDate.now();
        LocalDateTime startDay = localDate.atStartOfDay();
        LocalDateTime endDay = localDate.plusDays(1).atStartOfDay();
        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(userEntity)
            .muscleGroup(muscleGroupEntity)
            .gym(gymEntity)
            .date(startDay)
            .histories(List.of())
            .build();
        workoutRepository.save(workoutEntity);

        Optional<WorkoutEntity> existingWorkout = workoutRepository.findByUserIdAndMuscleGroupIdAndDateGreaterThanEqualAndDateLessThan(userEntity.getId(),
            workoutEntity.getMuscleGroup().getId(),
            startDay,
            endDay
        );
        assertTrue(existingWorkout.isPresent());
        assertNotNull(existingWorkout.get());
    }

    @Test
    void shouldNotFindExistingWorkoutIfAlreadyExist() {
        LocalDate localDate = LocalDate.now();
        LocalDateTime startDay = localDate.atStartOfDay();
        LocalDateTime endDay = localDate.plusDays(1).atStartOfDay();

        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(userEntity)
            .muscleGroup(muscleGroupEntity)
            .date(LocalDateTime.now())
            .histories(List.of())
            .build();

        Optional<WorkoutEntity> existingWorkout = workoutRepository.findByUserIdAndMuscleGroupIdAndDateGreaterThanEqualAndDateLessThan(userEntity.getId(),
            workoutEntity.getMuscleGroup().getId(),
            startDay,
            endDay);
        assertFalse(existingWorkout.isPresent());
    }

    @Test
    void shouldFindWorkoutByDate() {
        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(userEntity)
            .muscleGroup(muscleGroupEntity)
            .gym(gymEntity)
            .date(LocalDateTime.now())
            .build();
        workoutRepository.save(workoutEntity);

        LocalDate start = LocalDate.now();
        LocalDate end = LocalDate.now().plusMonths(1);
        List<Workout> workoutList = service.findByDate(userEntity, start, end);
        assertNotNull(workoutList);
        assertFalse(workoutList.isEmpty());
        assertEquals(1, workoutList.size());
    }

    @Test
    void shouldFindWorkoutLoggedLateOnLastDayOfRange() {
        LocalDate end = LocalDate.now().plusMonths(1);

        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(userEntity)
            .muscleGroup(muscleGroupEntity)
            .gym(gymEntity)
            .date(end.atTime(23, 59, 0))
            .build();
        workoutRepository.save(workoutEntity);

        LocalDate start = LocalDate.now();
        List<Workout> workoutList = service.findByDate(userEntity, start, end);
        assertNotNull(workoutList);
        assertEquals(1, workoutList.size());
    }

    @Test
    void shouldNotFindOthersWorkoutUserByDate() {
        UserEntity otherUser = userRepository.findById(2L).orElseThrow(UserNotFoundException::new);
        GymEntity otherUserGym = gymRepository.save(GymEntity.builder().name("Salle par défaut").active(true).user(otherUser).build());

        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(otherUser)
            .muscleGroup(muscleGroupEntity)
            .gym(otherUserGym)
            .date(LocalDateTime.now())
            .build();
        workoutRepository.save(workoutEntity);

        LocalDate start = LocalDate.now();
        LocalDate end = LocalDate.now().plusMonths(1);
        List<Workout> workoutList = service.findByDate(userEntity, start, end);
        assertEquals(0, workoutList.size());
        assertTrue(workoutList.isEmpty());
    }

    @Test
    void shouldFindWorkout() {
        ExerciseEntity exerciseEntity1 = exerciseRepository.findById(1L).orElseThrow(ExerciseNotFoundException::new);
        ExerciseEntity exerciseEntity2 = exerciseRepository.findById(2L).orElseThrow(ExerciseNotFoundException::new);
        ExerciseEntity exerciseEntity3 = exerciseRepository.findById(3L).orElseThrow(ExerciseNotFoundException::new);


        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(userEntity)
            .muscleGroup(muscleGroupEntity)
            .gym(gymEntity)
            .date(LocalDateTime.now())
            .build();

        HistoryEntity historyEntity1Exercise1 = HistoryEntity.builder().workout(workoutEntity).reps((short) 10).unilateral(true).exercise(exerciseEntity1).build();
        HistoryEntity historyEntity2Exercise1 = HistoryEntity.builder().workout(workoutEntity).reps((short) 10).unilateral(true).exercise(exerciseEntity1).build();
        HistoryEntity historyEntity3Exercise1 = HistoryEntity.builder().workout(workoutEntity).reps((short) 10).unilateral(true).exercise(exerciseEntity1).build();

        HistoryEntity historyEntity1Exercise2 = HistoryEntity.builder().workout(workoutEntity).reps((short) 10).unilateral(true).exercise(exerciseEntity2).build();
        HistoryEntity historyEntity2Exercise2 = HistoryEntity.builder().workout(workoutEntity).reps((short) 10).unilateral(true).exercise(exerciseEntity2).build();
        HistoryEntity historyEntity3Exercise2 = HistoryEntity.builder().workout(workoutEntity).reps((short) 10).unilateral(true).exercise(exerciseEntity2).build();


        HistoryEntity historyEntity1Exercise3 = HistoryEntity.builder().workout(workoutEntity).reps((short) 10).unilateral(true).exercise(exerciseEntity3).build();
        HistoryEntity historyEntity2Exercise3 = HistoryEntity.builder().workout(workoutEntity).reps((short) 10).unilateral(true).exercise(exerciseEntity3).build();
        HistoryEntity historyEntity3Exercise3 = HistoryEntity.builder().workout(workoutEntity).reps((short) 10).unilateral(true).exercise(exerciseEntity3).build();


        List<HistoryEntity> historyEntityList = List.of(
            historyEntity1Exercise1, historyEntity2Exercise1, historyEntity3Exercise1,
            historyEntity1Exercise2, historyEntity2Exercise2, historyEntity3Exercise2,
            historyEntity1Exercise3, historyEntity2Exercise3, historyEntity3Exercise3
        );
        workoutEntity.setHistories(historyEntityList);

        workoutRepository.save(workoutEntity);

        WorkoutGroupedHistories workoutGroupedHistories = service.find(userEntity, workoutEntity.getId());
        assertNotNull(workoutGroupedHistories);
        assertEquals(muscleGroupEntity.getName(), workoutGroupedHistories.getMuscleGroup().name());
        assertEquals(3, workoutGroupedHistories.getHistoryGroups().size());
        assertFalse(workoutGroupedHistories.getHistoryGroups().isEmpty());
    }

    @Test
    void shouldDeleteWorkout() {
        Long workoutId = 1L;

        WorkoutEntity workoutEntity = WorkoutEntity.builder()
            .user(userEntity)
            .muscleGroup(muscleGroupEntity)
            .gym(gymEntity)
            .date(LocalDateTime.now())
            .build();
        workoutRepository.save(workoutEntity);

        service.delete(userEntity, workoutId);

        Optional<WorkoutEntity> workoutDeleted = workoutRepository.findById(1L);
        assertFalse(workoutDeleted.isPresent());
    }
}
