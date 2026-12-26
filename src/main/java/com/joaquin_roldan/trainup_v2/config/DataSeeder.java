package com.joaquin_roldan.trainup_v2.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.CreateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Role;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import com.joaquin_roldan.trainup_v2.service.ExerciseService;
import com.joaquin_roldan.trainup_v2.service.ExerciseTrackingService;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import com.joaquin_roldan.trainup_v2.service.RoutineTrackingService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataSeeder.class);
    private static final String SEED_DATA_PATH = "seed/seed-data.json";

    private final ObjectMapper objectMapper;
    private final UserService userService;
    private final ExerciseService exerciseService;
    private final RoutineService routineService;
    private final RoutineTrackingService routineTrackingService;
    private final ExerciseTrackingService exerciseTrackingService;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(
            ObjectMapper objectMapper,
            UserService userService,
            ExerciseService exerciseService,
            RoutineService routineService,
            RoutineTrackingService routineTrackingService,
            ExerciseTrackingService exerciseTrackingService,
            @Value("${SEED_ADMIN_EMAIL:}") String adminEmail,
            @Value("${SEED_ADMIN_PASSWORD:}") String adminPassword
    ) {
        this.objectMapper = objectMapper;
        this.userService = userService;
        this.exerciseService = exerciseService;
        this.routineService = routineService;
        this.routineTrackingService = routineTrackingService;
        this.exerciseTrackingService = exerciseTrackingService;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        SeedData data = readSeedData();
        seedAdmin(data.adminDisplayName());
        Map<String, ExerciseDTO> exercises = seedExercises(data.exercises());
        Map<String, RoutineDTO> routines = seedRoutines(data.routines(), exercises);
        seedDemoUser(data.demoUser(), routines);
    }

    private SeedData readSeedData() {
        try (var input = new ClassPathResource(SEED_DATA_PATH).getInputStream()) {
            return objectMapper.readValue(input, SeedData.class);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read seed data from " + SEED_DATA_PATH, e);
        }
    }

    private void seedAdmin(String displayName) {
        if (!StringUtils.hasText(adminEmail)) {
            throw new IllegalStateException("SEED_ADMIN_EMAIL must be configured when app.seed.enabled=true");
        }
        if (userService.existsByEmail(adminEmail)) {
            UserDTO existingAdmin = userService.findByEmail(adminEmail);
            if (existingAdmin.role() != Role.ADMIN) {
                throw new IllegalStateException("SEED_ADMIN_EMAIL is already assigned to a non-admin account");
            }
            LOGGER.info("Admin seed skipped; user already exists for {}", adminEmail);
            return;
        }
        if (!StringUtils.hasText(adminPassword)) {
            throw new IllegalStateException("SEED_ADMIN_PASSWORD must be configured when app.seed.enabled=true");
        }

        userService.createAdminUser(CreateUserDto.builder()
                .displayName(displayName)
                .email(adminEmail)
                .password(adminPassword)
                .build());
        LOGGER.info("Seeded admin account {}", adminEmail);
    }

    private Map<String, ExerciseDTO> seedExercises(List<ExerciseSeed> exerciseSeeds) {
        Map<String, ExerciseDTO> exercises = new HashMap<>();
        exerciseService.getAll().forEach(exercise -> exercises.put(exercise.name(), exercise));

        for (ExerciseSeed exercise : exerciseSeeds) {
            if (exercises.containsKey(exercise.name())) {
                LOGGER.info("Exercise seed skipped; '{}' already exists", exercise.name());
                continue;
            }
            if (exerciseService.existsByName(exercise.name())) {
                LOGGER.info("Exercise seed skipped; '{}' exists but is not active", exercise.name());
                continue;
            }
            ExerciseDTO created = exerciseService.create(new ExerciseRequest(
                    exercise.name(), exercise.description(), exercise.muscle()));
            exercises.put(created.name(), created);
        }
        return exercises;
    }

    private Map<String, RoutineDTO> seedRoutines(
            List<RoutineSeed> routineSeeds,
            Map<String, ExerciseDTO> exercises
    ) {
        Map<String, RoutineDTO> routines = new HashMap<>();
        routineService.getAll().forEach(routine -> routines.put(routine.name(), routine));

        for (RoutineSeed routineSeed : routineSeeds) {
            if (routines.containsKey(routineSeed.name())) {
                LOGGER.info("Routine seed skipped; '{}' already exists", routineSeed.name());
                continue;
            }
            if (routineService.existsByName(routineSeed.name())) {
                LOGGER.info("Routine seed skipped; '{}' exists but is not active", routineSeed.name());
                continue;
            }

            for (RoutineExerciseSeed routineExercise : routineSeed.exercises()) {
                if (!exercises.containsKey(routineExercise.exerciseName())) {
                    throw new IllegalStateException("Seed routine '" + routineSeed.name()
                            + "' references an exercise that is not active: '" + routineExercise.exerciseName() + "'");
                }
            }

            RoutineDTO routine = routineService.create(new RoutineRequest(
                    routineSeed.name(),
                    routineSeed.description(),
                    routineSeed.category(),
                    routineSeed.difficulty()));
            for (RoutineExerciseSeed routineExercise : routineSeed.exercises()) {
                ExerciseDTO exercise = exercises.get(routineExercise.exerciseName());
                routine = routineService.addExercise(routine.id(), new CreateRoutineExerciseRequest(
                        exercise.id(),
                        routineExercise.reps(),
                        routineExercise.sets(),
                        routineExercise.orderInRoutine()));
            }
            routines.put(routine.name(), routine);
        }
        return routines;
    }

    private void seedDemoUser(DemoUserSeed demoUser, Map<String, RoutineDTO> routines) {
        UserDTO user;
        if (userService.existsByEmail(demoUser.email())) {
            user = userService.findByEmail(demoUser.email());
            LOGGER.info("Demo user seed found existing account {}", demoUser.email());
        } else {
            user = userService.createUser(CreateUserDto.builder()
                    .displayName(demoUser.displayName())
                    .email(demoUser.email())
                    .password(demoUser.password())
                    .build());
            LOGGER.info("Seeded demo user {}", demoUser.email());
        }

        Set<String> completedRoutineNames = new HashSet<>(demoUser.completedRoutineNames());
        Map<Long, RoutineTrackingDTO> trackedRoutines = new HashMap<>();
        routineTrackingService.getRoutinesByUser(user.id(), Collections.emptyList())
                .forEach(tracking -> trackedRoutines.put(tracking.routine().id(), tracking));

        for (String routineName : demoUser.followedRoutineNames()) {
            RoutineDTO routine = routines.get(routineName);
            if (routine == null) {
                throw new IllegalStateException("Demo user references a routine that is not active: '"
                        + routineName + "'");
            }

            RoutineTrackingDTO tracking = trackedRoutines.get(routine.id());
            if (tracking == null) {
                tracking = routineTrackingService.create(user.id(), routine.id());
                trackedRoutines.put(routine.id(), tracking);
            }
            if (completedRoutineNames.remove(routineName)
                    && tracking.status() != WorkoutStatus.COMPLETED) {
                exerciseTrackingService.completeRoutine(tracking.id(), user.id());
            }
        }
        if (!completedRoutineNames.isEmpty()) {
            throw new IllegalStateException("Demo user completion references routines that are not followed: "
                    + completedRoutineNames);
        }
    }

    private record SeedData(
            String adminDisplayName,
            List<ExerciseSeed> exercises,
            List<RoutineSeed> routines,
            DemoUserSeed demoUser
    ) {
    }

    private record ExerciseSeed(String name, String description, String muscle) {
    }

    private record RoutineSeed(
            String name,
            String description,
            String category,
            Difficulty difficulty,
            List<RoutineExerciseSeed> exercises
    ) {
    }

    private record RoutineExerciseSeed(String exerciseName, int reps, int sets, int orderInRoutine) {
    }

    private record DemoUserSeed(
            String email,
            String displayName,
            String password,
            List<String> followedRoutineNames,
            List<String> completedRoutineNames
    ) {
    }
}
