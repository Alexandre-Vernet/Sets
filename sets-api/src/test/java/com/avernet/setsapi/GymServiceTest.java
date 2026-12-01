package com.avernet.setsapi;

import com.avernet.setsapi.error.ErrorCodeEnum;
import com.avernet.setsapi.exception.ApiException;
import com.avernet.setsapi.gym.Gym;
import com.avernet.setsapi.gym.GymEntity;
import com.avernet.setsapi.gym.GymRepository;
import com.avernet.setsapi.gym.GymService;
import com.avernet.setsapi.user.User;
import com.avernet.setsapi.user.UserEntity;
import com.avernet.setsapi.user.UserNotFoundException;
import com.avernet.setsapi.user.UserRepository;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Sql(scripts = "/data.sql")
class GymServiceTest {

    @Resource
    private GymService service;

    @Resource
    private GymRepository gymRepository;

    @Resource
    private UserRepository userRepository;

    private UserEntity userEntity;
    private UserEntity otherUserEntity;

    @BeforeEach
    void setUp() {
        userEntity = userRepository.findById(1L).orElseThrow(UserNotFoundException::new);
        otherUserEntity = userRepository.findById(2L).orElseThrow(UserNotFoundException::new);
    }

    @Test
    void findGyms_shouldReturnOnlyActiveGymsOfTheUserOrderedById() {
        GymEntity first = saveGym("Salle A", true, userEntity);
        saveGym("Salle fermée", false, userEntity);
        GymEntity second = saveGym("Salle B", true, userEntity);
        saveGym("Salle d'un autre", true, otherUserEntity);

        List<Gym> gyms = service.findGyms(userEntity);

        assertEquals(List.of(first.getId(), second.getId()), gyms.stream().map(Gym::id).toList());
    }

    @Test
    void findAllGyms_shouldReturnActiveAndInactiveGymsOfTheUserOrderedById() {
        GymEntity first = saveGym("Salle A", true, userEntity);
        GymEntity second = saveGym("Salle fermée", false, userEntity);
        saveGym("Salle d'un autre", true, otherUserEntity);

        List<Gym> gyms = service.findAllGyms(userEntity);

        assertEquals(List.of(first.getId(), second.getId()), gyms.stream().map(Gym::id).toList());
    }

    @Test
    void create_shouldCreateActiveGymForTheUser() {
        Gym created = service.create(userEntity, new Gym(null, "Basic Fit", null, null));

        assertNotNull(created.id());
        GymEntity gymEntity = gymRepository.findById(created.id()).orElseThrow();
        assertEquals("Basic Fit", gymEntity.getName());
        assertTrue(gymEntity.getActive());
        assertEquals(userEntity.getId(), gymEntity.getUser().getId());
    }

    @Test
    void create_shouldIgnoreUserSentInTheRequest() {
        User otherUser = User.builder().id(otherUserEntity.getId()).build();

        Gym created = service.create(userEntity, new Gym(null, "Salle", null, otherUser));

        GymEntity gymEntity = gymRepository.findById(created.id()).orElseThrow();
        assertEquals(userEntity.getId(), gymEntity.getUser().getId());
    }

    @Test
    void create_shouldThrowDuplicateGymWhenAnActiveGymAlreadyHasThisName() {
        saveGym("Salle A", true, userEntity);

        ApiException exception = assertThrows(ApiException.class,
            () -> service.create(userEntity, new Gym(null, "Salle A", null, null)));

        assertEquals(ErrorCodeEnum.DUPLICATE_GYM, exception.getErrorCode());
        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
    }

    @Test
    void create_shouldThrowDuplicateGymWhenAnInactiveGymAlreadyHasThisNameInsteadOfReactivatingIt() {
        GymEntity deactivatedGym = saveGym("Salle A", false, userEntity);

        ApiException exception = assertThrows(ApiException.class,
            () -> service.create(userEntity, new Gym(null, "Salle A", null, null)));

        assertEquals(ErrorCodeEnum.DUPLICATE_GYM, exception.getErrorCode());
        assertFalse(gymRepository.findById(deactivatedGym.getId()).orElseThrow().getActive());
    }

    @Test
    void update_shouldRenameGym() {
        GymEntity gymEntity = saveGym("Salle A", true, userEntity);

        Gym updated = service.update(userEntity, gymEntity.getId(), new Gym(null, "Salle renommée", null, null));

        assertEquals("Salle renommée", updated.name());
        assertEquals("Salle renommée", gymRepository.findById(gymEntity.getId()).orElseThrow().getName());
    }

    @Test
    void update_shouldRefuseGymOfAnotherUser() {
        GymEntity otherUserGym = saveGym("Salle d'un autre", true, otherUserEntity);

        assertGymNotFound(() -> service.update(userEntity, otherUserGym.getId(), new Gym(null, "Piratée", null, null)));
        assertEquals("Salle d'un autre", gymRepository.findById(otherUserGym.getId()).orElseThrow().getName());
    }

    @Test
    void deactivate_shouldSoftDeleteGym() {
        GymEntity gymEntity = saveGym("Salle A", true, userEntity);

        service.deactivate(userEntity, gymEntity.getId());

        GymEntity deactivatedGym = gymRepository.findById(gymEntity.getId()).orElseThrow();
        assertFalse(deactivatedGym.getActive());
        assertTrue(service.findGyms(userEntity).isEmpty());
    }

    @Test
    void deactivate_shouldRefuseGymOfAnotherUser() {
        GymEntity otherUserGym = saveGym("Salle d'un autre", true, otherUserEntity);

        assertGymNotFound(() -> service.deactivate(userEntity, otherUserGym.getId()));
        assertTrue(gymRepository.findById(otherUserGym.getId()).orElseThrow().getActive());
    }

    @Test
    void deactivate_shouldThrowWhenGymDoesNotExist() {
        assertGymNotFound(() -> service.deactivate(userEntity, 999_999L));
    }

    @Test
    void activate_shouldReactivateGym() {
        GymEntity gymEntity = saveGym("Salle A", false, userEntity);

        Gym activated = service.activate(userEntity, gymEntity.getId());

        assertTrue(activated.active());
        assertTrue(gymRepository.findById(gymEntity.getId()).orElseThrow().getActive());
    }

    @Test
    void activate_shouldRefuseGymOfAnotherUser() {
        GymEntity otherUserGym = saveGym("Salle d'un autre", false, otherUserEntity);

        assertGymNotFound(() -> service.activate(userEntity, otherUserGym.getId()));
        assertFalse(gymRepository.findById(otherUserGym.getId()).orElseThrow().getActive());
    }

    @Test
    void activate_shouldThrowWhenGymDoesNotExist() {
        assertGymNotFound(() -> service.activate(userEntity, 999_999L));
    }

    private GymEntity saveGym(String name, boolean active, UserEntity owner) {
        return gymRepository.save(GymEntity.builder().name(name).active(active).user(owner).build());
    }

    private static void assertGymNotFound(Executable executable) {
        ApiException exception = assertThrows(ApiException.class, executable);
        assertEquals(ErrorCodeEnum.GYM_NOT_FOUND, exception.getErrorCode());
        assertEquals(HttpStatus.NOT_FOUND, exception.getHttpStatus());
    }
}
