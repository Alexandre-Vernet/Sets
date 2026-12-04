import {
    ChangeDetectionStrategy,
    ChangeDetectorRef,
    Component,
    computed,
    effect,
    ElementRef,
    inject,
    input,
    signal,
    ViewChild
} from '@angular/core';
import { filter, map } from 'rxjs';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { Exercise } from '../../../../interfaces/Exercise';
import { HistoryService } from '../../../services/history.service';
import { History } from '../../../../interfaces/History';
import { ExercisesTableComponent } from './exercises-table/exercises-table.component';
import { WorkoutService } from '../../../services/workout.service';
import { Workout } from '../../../../interfaces/Workout';
import { MuscleGroup } from '../../../../interfaces/MuscleGroup';
import { AlertService } from '../../../services/alert.service';
import { UpperCasePipe } from '@angular/common';
import { CustomError } from "../../../../interfaces/CustomError";
import { MuscleGroupEnum } from "../../../../interfaces/MuscleGroupEnum";
import { DEFAULT_VALUE_REST_TIME, RestTimeService } from "../../../services/rest-time.service";
import { ExerciseService } from '../../../services/exercise.service';
import { NO_EXERCISES_DIALOG } from '../../../shared/utils/confirm-no-exercises-dialog';
import { getErrorMessage } from '../../../shared/utils/http-error';
import { RestTimePipe } from "../../../shared/pipes/rest-time.pipe";
import { SwipeDirective } from '../../../shared/directives/swipe.directive';
import { NumberStepperComponent } from '../../../shared/number-stepper/number-stepper.component';
import { ToggleSwitchComponent } from '../../../shared/toggle-switch/toggle-switch.component';
import { ConfirmDialogComponent } from '../../../shared/confirm-dialog/confirm-dialog.component';
import { ReorderExercisesDialogComponent } from './reorder-exercises-dialog/reorder-exercises-dialog.component';
import { I18N } from '../../../shared/i18n/i18n';

@Component({
    selector: 'app-workout-session',
    imports: [
        ExercisesTableComponent,
        RouterLink,
        UpperCasePipe,
        RestTimePipe,
        SwipeDirective,
        NumberStepperComponent,
        ToggleSwitchComponent,
        ConfirmDialogComponent,
        ReorderExercisesDialogComponent
    ],
    templateUrl: './workout-session.component.html',
    styleUrl: './workout-session.component.scss',
    changeDetection: ChangeDetectionStrategy.OnPush,
    standalone: true
})
export class WorkoutSessionComponent {

    protected readonly i18n = I18N.workout.workoutSession;
    protected readonly NO_EXERCISES_DIALOG = NO_EXERCISES_DIALOG;
    protected readonly confirmNoExercisesOpen = signal(false);
    protected readonly reorderOpen = signal(false);

    muscleGroupId = input.required<number>();
    tab = input<number, string>(1, {
        transform: (value: string) => value !== null ? Number(value) : 1
    });
    gymId = input<number | undefined, string | undefined>(undefined, {
        transform: (value: string | undefined) => value !== undefined && value !== null ? Number(value) : undefined
    });

    protected readonly exercises = signal<Exercise[]>([]);
    protected readonly exercisesMade = signal<History[]>([]);
    protected readonly currentExercise = signal<Exercise | undefined>(undefined);
    protected muscleGroupEnum!: MuscleGroupEnum;

    protected readonly activeStep = signal(1);

    protected readonly formWorkout = new FormGroup({
        weight: new FormControl<number | null>({ value: null, disabled: false },
            [Validators.min(0), Validators.max(1000)]
        ),
        reps: new FormControl<number>({ value: 8, disabled: false },
            [Validators.required, Validators.min(1), Validators.max(100)]
        ),
        unilateral: new FormControl<boolean>(false, [Validators.required])
    });

    protected readonly animationDirection = signal<'left' | 'right'>('right');
    protected readonly animationId = signal(0);
    private currentTab!: number;

    @ViewChild('exerciseRail') private exerciseRail?: ElementRef<HTMLElement>;

    protected readonly isResting = computed(() =>
        this.restTimeService.restTime() !== DEFAULT_VALUE_REST_TIME
    );

    private readonly activatedRoute = inject(ActivatedRoute);
    private readonly workoutService = inject(WorkoutService);
    private readonly exerciseService = inject(ExerciseService);
    private readonly historyService = inject(HistoryService);
    private readonly alertService = inject(AlertService);
    private readonly router = inject(Router);
    private readonly changeDetectorRef = inject(ChangeDetectorRef);
    protected readonly restTimeService = inject(RestTimeService);

    constructor() {
        effect(() => {
            if (!this.tab()) {
                this.setTabUrl(1);
            }
            this.currentTab = this.tab() ?? 1;
            this.activeStep.set(this.currentTab);
        });

        effect(() => {
            this.muscleGroupEnum = this.muscleGroupId();
            this.findExercises();
        });

        effect(() => {
            this.activeStep();
            setTimeout(() => this.scrollActiveChipIntoView(), 0);
        });
    }

    protected toggleTimer() {
        if (this.restTimeService.restTime() !== DEFAULT_VALUE_REST_TIME) {
            this.stopTimer();
        } else {
            this.restTimeService.saveRestTimeInfo({
                muscleGroup: this.muscleGroupEnum,
                tab: this.currentTab,
                gymId: this.gymId()
            });
            this.startTimer();
            this.createWorkout();
        }
    }

    protected switchPanel(exercise: Exercise, index?: number) {
        if (this.currentTab === index) {
            return;
        }
        this.animationId.update(id => id + 1);
        this.currentExercise.set(exercise);
        this.fillInputWeightRepsLastSavedValue();
        this.exercisesMade.set([]);
        this.stopTimer();
        this.setTabUrl(index);
    }

    // Read at click time (via the template method call) rather than cached, so it
    // always reflects the tab query param set by setTabUrl() for the step currently shown.
    protected currentSessionUrl(): string {
        return this.router.url;
    }

    protected onWeightChange(value: number | null) {
        this.formWorkout.controls.weight.setValue(value);
    }

    protected onRepsChange(value: number | null) {
        this.formWorkout.controls.reps.setValue(value ?? 1);
    }

    protected onUnilateralChange(value: boolean) {
        this.formWorkout.controls.unilateral.setValue(value);
    }

    protected confirmAddExercises() {
        this.confirmNoExercisesOpen.set(false);
        this.router.navigate(['/', 'library'], { queryParams: { muscleGroup: this.muscleGroupEnum } });
    }

    protected cancelAddExercises() {
        this.confirmNoExercisesOpen.set(false);
        this.redirectWorkoutHome();
    }

    protected onExercisesReordered(exercises: Exercise[]) {
        this.exercises.set(exercises);

        const newIndex = exercises.findIndex(exercise => exercise.id === this.currentExercise()?.id);
        if (newIndex !== -1 && newIndex + 1 !== this.activeStep()) {
            // activeStep/currentTab stay in sync with the "tab" query param (see the
            // constructor's effect()): going through setTabUrl() rather than setting
            // activeStep directly keeps switchPanel()'s currentTab guard accurate, so the
            // rail chip at the exercise's new position is still clickable afterwards.
            this.setTabUrl(newIndex + 1);
        }
    }

    private findExercises() {
        this.exerciseService.findAddedExercisesByMuscleGroupId(this.muscleGroupEnum)
            .pipe(
                map(exercises => {
                    if (!exercises || exercises.length === 0) {
                        this.confirmNoExercisesOpen.set(true);
                        return null;
                    }

                    return exercises;
                }),
                filter(exercises => !!exercises)
            )
            .subscribe({
                next: (exercises) => {
                    this.exercises.set(exercises);
                    const initialExercise = exercises[this.activeStep() - 1] ?? exercises[0];
                    this.currentExercise.set(initialExercise);
                    if (!exercises[this.activeStep() - 1]) {
                        this.switchPanel(initialExercise);
                    }
                    this.fillInputWeightRepsLastSavedValue();
                },
                error: (err: CustomError) => {
                    if (err?.error?.errorCode === 'muscleGroupDoesntExist') {
                        this.redirectWorkoutHome();
                    }
                    this.alertService.show({
                        severity: 'error',
                        message: getErrorMessage(err, this.i18n.fetchExercisesErrorMessage)
                    });
                }
            });
    }


    protected nextStep() {
        if (this.activeStep() < this.exercises().length) {
            this.activeStep.update(step => step + 1);
            this.animationDirection.set('right');

            const nextExercise = this.exercises()[this.activeStep() - 1];
            this.switchPanel(nextExercise, this.activeStep());
        }
    }

    protected previousStep() {
        if (this.activeStep() > 1) {
            this.activeStep.update(step => step - 1);
            this.animationDirection.set('left');

            const previousExercise = this.exercises()[this.activeStep() - 1];
            this.switchPanel(previousExercise, this.activeStep());
        }
    }

    private scrollActiveChipIntoView() {
        const container = this.exerciseRail?.nativeElement;
        const activeChip = container?.querySelector<HTMLElement>('.rail-chip.active');
        if (!container || !activeChip) {
            return;
        }

        const targetScrollLeft = activeChip.offsetLeft - (container.clientWidth - activeChip.offsetWidth) / 2;
        container.scrollTo({ left: targetScrollLeft, behavior: 'smooth' });
    }

    private setTabUrl(index?: number) {
        if (index !== undefined) {
            this.router.navigate([], {
                relativeTo: this.activatedRoute,
                queryParams: { tab: index },
                queryParamsHandling: 'merge'
            });
        }
    }

    private fillInputWeightRepsLastSavedValue() {
        this.historyService.findLastHistoryWeightByExerciseId(this.currentExercise()!.id!, this.gymId())
            .subscribe(history => {
                this.formWorkout.patchValue({
                    weight: history?.weight,
                    reps: history?.reps ?? 8,
                    unilateral: history?.unilateral ?? false
                });
                // formWorkout is a plain FormGroup, not a signal: in this zoneless app,
                // nothing else guarantees a render after this async response lands, so
                // the pre-filled value can silently stay invisible until some unrelated
                // signal write happens to trigger one (see CLAUDE.md on signals vs RxJS).
                this.changeDetectorRef.markForCheck();
            });
    }

    private startTimer() {
        this.restTimeService.startTimer();
        this.formWorkout.disable();
    }

    private stopTimer() {
        if (this.exercisesMade().length > 0) {
            const { minutes, seconds } = this.restTimeService.restTime();
            // No centiseconds here: unlike the live countdown (RestTimePipe), this value is
            // only ever shown once stored in a history row, where that precision isn't readable.
            const formattedRestTime = `${ minutes.toString().padStart(2, '0') }:${ seconds.toString().padStart(2, '0') }`;

            this.exercisesMade.update(list => {
                const last = list[list.length - 1];
                return [...list.slice(0, -1), { ...last, restTime: formattedRestTime }];
            });
        }

        this.restTimeService.stopTimer();
        this.formWorkout.enable();
    }

    private createWorkout() {
        const { weight, reps, unilateral } = this.formWorkout.getRawValue();
        const history: History = {
            exercise: this.currentExercise()!,
            weight: weight ?? undefined,
            reps: reps ?? undefined,
            unilateral: unilateral ?? undefined
        };

        const muscleGroup: MuscleGroup = {
            id: this.muscleGroupEnum
        };

        const gymId = this.gymId();
        const workout: Workout = {
            muscleGroup,
            date: new Date(),
            gym: gymId !== undefined ? { id: gymId } : undefined
        };

        this.workoutService.create(workout, history)
            .subscribe({
                next: (workout) => {
                    const histories = workout.histories ?? [];
                    const lastHistoryId = histories[histories.length - 1].id;
                    const exerciseMade: History = {
                        id: lastHistoryId,
                        weight: weight ?? undefined,
                        reps: reps ?? undefined,
                        unilateral: unilateral ?? undefined,
                        restTime: '/'
                    };

                    this.exercisesMade.update(list => [...list, exerciseMade]);
                },
                error: (err: CustomError) => {
                    this.alertService.show({
                        severity: 'error',
                        message: getErrorMessage(err, this.i18n.saveErrorMessage)
                    });
                }
            });
    }

    private redirectWorkoutHome() {
        this.router.navigate(['/', 'workout']);
    }
}
