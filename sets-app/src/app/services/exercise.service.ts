import { Service, inject } from '@angular/core';
import { environment } from '../../environments/environment';
import { HttpClient } from '@angular/common/http';
import { Exercise } from '../../interfaces/Exercise';
import { ExerciseMuscle } from '../../interfaces/ExerciseMuscle';

@Service()
export class ExerciseService {
    private readonly http = inject(HttpClient);


    exerciseUrl = environment.exerciseUrl();

    findAll() {
        return this.http.get<Exercise[]>(`${ this.exerciseUrl }`);
    }

    search(value: string) {
        return this.http.get<Exercise[]>(`${ this.exerciseUrl }/search`, {
            params: {
                search: value
            }
        });
    }

    findExercisesByMuscleGroup(muscleGroupId: number) {
        return this.http.get<Exercise[]>(`${ this.exerciseUrl }/muscle-group/${ muscleGroupId }`);
    }

    findCardioExercises() {
        return this.http.get<Exercise[]>(`${ this.exerciseUrl }/user/cardio`);
    }

    findExerciseMuscle(exerciseId: number) {
        return this.http.get<ExerciseMuscle>(`${ this.exerciseUrl }/${ exerciseId }`);
    }

    createOrUpdateExercise(exerciseMuscle: ExerciseMuscle) {
        return this.http.post<Exercise>(`${ this.exerciseUrl }`, exerciseMuscle);
    }

    generateExerciseDescription(exerciseName: string) {
        return this.http.get<{ description: string }>(`${ this.exerciseUrl }/description`, {
            params: {
                exerciseName
            }
        });
    }

    findAddedExercisesByMuscleGroupId(muscleGroupId: number) {
        return this.http.get<Exercise[]>(`${ this.exerciseUrl }/user/added/${ muscleGroupId }`);
    }

    toggleExerciseWorkout(exercise: Exercise) {
        return this.http.post<Exercise>(`${ this.exerciseUrl }/user/toggle`, exercise);
    }

    reorderExercises(muscleGroupId: number, exerciseIds: number[]) {
        return this.http.put<Exercise[]>(`${ this.exerciseUrl }/user/order/${ muscleGroupId }`, exerciseIds);
    }
}
