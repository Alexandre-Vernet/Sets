import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, EMPTY } from 'rxjs';
import { AlertService } from '../../services/alert.service';
import { HistoryService } from '../../services/history.service';
import { Exercise } from '../../../interfaces/Exercise';
import { CustomError } from '../../../interfaces/CustomError';
import { getErrorMessage } from '../../shared/utils/http-error';
import { getMuscleGroupColor, getMuscleGroupLabel } from '../../shared/utils/muscle-group-color';
import { I18N } from '../../shared/i18n/i18n';
import { MuscleGroupEnum } from '../../../interfaces/MuscleGroupEnum';

interface ExerciseGroup {
    readonly label: string;
    readonly color: string;
    readonly exercises: readonly Exercise[];
}

@Component({
    selector: 'app-stats',
    imports: [RouterLink],
    templateUrl: './stats.component.html',
    styleUrl: './stats.component.scss',
    changeDetection: ChangeDetectionStrategy.OnPush
})
export class StatsComponent {

    protected readonly i18n = I18N.stats.stats;

    private readonly historyService = inject(HistoryService);
    private readonly alertService = inject(AlertService);

    protected readonly userExercisesCountTotalWorkout = toSignal(
        this.historyService.getGlobalStatsWithListExercises().pipe(
            catchError((err: CustomError) => {
                this.alertService.show({
                    severity: 'error',
                    message: getErrorMessage(err, this.i18n.statsLoadError)
                });
                return EMPTY;
            })
        )
    );

    protected readonly groupedExercises = computed<ExerciseGroup[]>(() => {
        const exercisesByGroupName = new Map<string, Exercise[]>();

        for (const exercise of this.userExercisesCountTotalWorkout()!.exercises) {
            const muscleGroup = exercise.muscles?.[0]?.muscleGroup;
            // Cardio exercises (course à pied, marche...) have no numeric weight/reps
            // progression to chart, so they're excluded from the stats list entirely.
            if (muscleGroup?.id === MuscleGroupEnum.CARDIO) {
                continue;
            }

            const muscleGroupName = muscleGroup?.name ?? '';
            const exercisesInGroup = exercisesByGroupName.get(muscleGroupName) ?? [];
            exercisesInGroup.push(exercise);
            exercisesByGroupName.set(muscleGroupName, exercisesInGroup);
        }

        return [...exercisesByGroupName.entries()]
            .map(([muscleGroupName, exercisesInGroup]) => ({
                label: getMuscleGroupLabel(muscleGroupName),
                color: getMuscleGroupColor(muscleGroupName),
                exercises: exercisesInGroup
            }))
            .sort((a, b) => a.label.localeCompare(b.label));
    });
}
