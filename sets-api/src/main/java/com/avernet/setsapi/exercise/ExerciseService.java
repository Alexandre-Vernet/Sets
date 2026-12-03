package com.avernet.setsapi.exercise;

import com.avernet.setsapi.auth.AuthService;
import com.avernet.setsapi.error.ErrorCodeEnum;
import com.avernet.setsapi.exception.ApiException;
import com.avernet.setsapi.exercisemuscle.ExerciseMuscle;
import com.avernet.setsapi.exercisemuscle.ExerciseMuscleAddedToWorkout;
import com.avernet.setsapi.exercisemuscle.ExerciseMuscleEntity;
import com.avernet.setsapi.gemini.GeminiService;
import com.avernet.setsapi.muscle.Muscle;
import com.avernet.setsapi.muscle.MuscleEntity;
import com.avernet.setsapi.muscle.MuscleMapper;
import com.avernet.setsapi.muscle.MuscleRepository;
import com.avernet.setsapi.musclegroup.MuscleGroup;
import com.avernet.setsapi.musclegroup.MuscleGroupEntity;
import com.avernet.setsapi.musclegroup.MuscleGroupEnum;
import com.avernet.setsapi.musclegroup.MuscleGroupRepository;
import com.avernet.setsapi.user.UserEntity;
import com.avernet.setsapi.userexercise.UserExerciseEntity;
import com.avernet.setsapi.userexercise.UserExerciseRepository;
import com.google.genai.errors.ClientException;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ExerciseService {

    @Resource
    private GeminiService geminiService;

    @Resource
    private AuthService authService;

    @Resource
    private ExerciseRepository exerciseRepository;

    @Resource
    private UserExerciseRepository userExerciseRepository;

    @Resource
    private ExerciseMapper exerciseMapper;

    @Resource
    private MuscleMapper muscleMapper;

    @Resource
    private MuscleRepository muscleRepository;

    @Resource
    private MuscleGroupRepository muscleGroupRepository;

    @Transactional(readOnly = true)
    public List<Exercise> findAll() {
        return exerciseMapper.toDtoList(exerciseRepository.findAllExerciseMuscle());
    }

    @Transactional(readOnly = true)
    public List<Exercise> search(String search) {
        return exerciseMapper.toDtoList(exerciseRepository.searchExercises("%" + search + "%"));
    }

    @Transactional(readOnly = true)
    public List<Exercise> findExercisesByMuscleGroup(Long muscleGroupId) {
        return exerciseMapper.toDtoList(exerciseRepository.findExercisesByMuscleGroup(muscleGroupId));
    }

    @Transactional(readOnly = true)
    public List<Exercise> findCardioExercises(UserEntity userEntity) {
        List<ExerciseEntity> exerciseEntityList = exerciseRepository.findCardioExercises(userEntity.getId(), MuscleGroupEnum.CARDIO);
        return exerciseMapper.toDtoList(exerciseEntityList);
    }

    @Transactional(readOnly = true)
    public ExerciseMuscleAddedToWorkout findExercisesMuscle(Long exerciseId) {
        ExerciseEntity exerciseEntity = exerciseRepository.findExercise(exerciseId);
        if (exerciseEntity == null) {
            throw new ExerciseNotFoundException();
        }

        List<MuscleEntity> muscleEntityList = exerciseEntity.exerciseMuscles.stream()
            .map(ExerciseMuscleEntity::getMuscle)
            .sorted(Comparator.comparing(MuscleEntity::getName))
            .toList();

        Boolean addedToWorkout = Boolean.FALSE;
        Optional<UserEntity> userEntity = authService.optionalUser();
        if (userEntity.isPresent()) {
            addedToWorkout = userExerciseRepository.existsByExerciseAndUser(exerciseEntity, userEntity.get());
        }

        return new ExerciseMuscleAddedToWorkout(
            exerciseMapper.toDto(exerciseEntity),
            muscleMapper.toDtoList(muscleEntityList),
            addedToWorkout
        );
    }

    public ExerciseDescriptionResponse generateExerciseDescription(String exerciseName) {
        String prompt = getExerciseDescriptionTemplate(exerciseName);
        String response;
        try {
            response = geminiService.generatePrompt(prompt);
            if (ErrorCodeEnum.EXERCISE_NOT_FOUND.toString().equals(response)) {
                throw new ExerciseNotFoundException();
            }
        } catch (ClientException e) {
            throw new ApiException(ErrorCodeEnum.QUOTA_EXCEEDED, "Limite de requêtes atteinte", HttpStatus.TOO_MANY_REQUESTS);
        }
        return new ExerciseDescriptionResponse(response);
    }

    @Transactional
    public Exercise createOrUpdateExercise(ExerciseMuscle exerciseMuscleRequest) {
        if (exerciseMuscleRequest.exercise().getId() == null) {
            boolean exerciseNameExist = exerciseRepository.existsByName(exerciseMuscleRequest.exercise().getName());
            if (exerciseNameExist) {
                throw new ApiException(ErrorCodeEnum.EXERCISE_NAME_ALREADY_EXIST, "Cet exercice existe déjà", HttpStatus.CONFLICT);
            }
        }

        List<Long> muscleIds = exerciseMuscleRequest.muscles().stream()
            .map(Muscle::id)
            .toList();

        List<Muscle> muscleList = muscleMapper.toDtoList(muscleRepository.findAllById(muscleIds));

        ExerciseMuscle exerciseMuscle = new ExerciseMuscle(exerciseMuscleRequest.exercise(), muscleList);

        // Prevent double muscle group
        List<MuscleGroupEnum> muscleGroupList = exerciseMuscle.muscles().stream()
            .map(Muscle::muscleGroup)
            .map(MuscleGroup::name)
            .distinct()
            .toList();

        if (muscleGroupList.size() > 1) {
            throw new ApiException(ErrorCodeEnum.DOUBLE_MUSCLE_GROUP, "Impossible de sélectionner 2 groupes musculaires", HttpStatus.BAD_REQUEST);
        }

        ExerciseEntity exerciseEntity = exerciseMapper.toEntity(exerciseMuscle.exercise());

        List<ExerciseMuscleEntity> exerciseMuscleEntityList = exerciseMuscle.muscles().stream()
            .map(muscle -> {
                ExerciseMuscleEntity exerciseMuscleEntity = new ExerciseMuscleEntity();
                exerciseMuscleEntity.setExercise(exerciseEntity);
                exerciseMuscleEntity.setMuscle(muscleMapper.toEntity(muscle));
                return exerciseMuscleEntity;
            })
            .toList();

        exerciseEntity.setExerciseMuscles(exerciseMuscleEntityList);
        exerciseRepository.save(exerciseEntity);

        return exerciseMapper.toDto(exerciseEntity);
    }

    @Transactional(readOnly = true)
    public List<Exercise> findAddedExercisesByMuscleGroupId(UserEntity userEntity, Long muscleGroupId) {
        List<UserExerciseEntity> exerciseEntityList = exerciseRepository.findAddedExercisesByMuscleGroupId(userEntity.getId(), muscleGroupId);
        return exerciseMapper.toDtoUserExercise(exerciseEntityList);
    }

    @Transactional
    public Exercise toggleExercise(UserEntity userEntity, Exercise exercise) {
        UserExerciseEntity userExerciseEntity = userExerciseRepository.findByUserIdAndExerciseId(userEntity.getId(), exercise.getId());
        if (userExerciseEntity != null) {
            userExerciseRepository.delete(userExerciseEntity);
            return null;
        } else {
            MuscleGroupEntity muscleGroupEntity = muscleGroupRepository.findByExercise(exercise.getId());
            int order = userExerciseRepository.getOrder(userEntity.getId(), muscleGroupEntity.getId());
            UserExerciseEntity userExerciseEntityToSave = UserExerciseEntity.builder()
                .user(userEntity)
                .exercise(exerciseMapper.toEntity(exercise))
                .order(order)
                .build();

            UserExerciseEntity userExerciseEntitySaved = userExerciseRepository.save(userExerciseEntityToSave);
            return exerciseMapper.toDtoUserExercise(userExerciseEntitySaved);
        }
    }

    @Transactional
    public List<Exercise> reorderExercises(UserEntity userEntity, Long muscleGroupId, List<Long> exerciseIds) {
        List<UserExerciseEntity> userExerciseEntityList = exerciseRepository.findAddedExercisesByMuscleGroupId(userEntity.getId(), muscleGroupId);

        Map<Long, UserExerciseEntity> userExerciseEntityByExerciseId = userExerciseEntityList.stream()
            .collect(Collectors.toMap(userExerciseEntity -> userExerciseEntity.getExercise().getId(), userExerciseEntity -> userExerciseEntity));

        if (exerciseIds.size() != userExerciseEntityByExerciseId.size() || !userExerciseEntityByExerciseId.keySet().equals(new HashSet<>(exerciseIds))) {
            throw new ApiException(ErrorCodeEnum.INVALID_REQUEST, "Liste d'exercices invalide", HttpStatus.BAD_REQUEST);
        }

        for (int i = 0; i < exerciseIds.size(); i++) {
            userExerciseEntityByExerciseId.get(exerciseIds.get(i)).setOrder(i + 1);
        }

        userExerciseRepository.saveAll(userExerciseEntityList);

        return exerciseMapper.toDtoUserExercise(exerciseIds.stream().map(userExerciseEntityByExerciseId::get).toList());
    }

    private String getExerciseDescriptionTemplate(String exerciseName) {
        String prompt = """
            Tu es un expert fitness.

            Génère une description concise pour l'exercice suivant :
            "%s"

            Si cet exercice n'existe pas dans le domaine du fitness/musculation,
            réponds UNIQUEMENT :
            EXERCISE_NOT_FOUND

            Inspire-toi du style des descriptions suivantes :
            """
            .formatted(exerciseName)
            .replace("\n", " ");

        String endPrompt = """
            Le nombre d'étape n'est pas "fixe", ajuste au besoin pour réduire les étapes ou en ajouter si nécessaire tout en étant le plus clair et pédagogue possible.
            """;

        List<String> descriptionList = exerciseRepository.findAllById(List.of(1L, 6L, 19L))
            .stream()
            .map(ExerciseEntity::getDescription)
            .toList();

        StringBuilder stringBuilder = new StringBuilder(prompt);
        descriptionList.forEach(stringBuilder::append);
        stringBuilder.append(endPrompt);

        return stringBuilder.toString();
    }
}
