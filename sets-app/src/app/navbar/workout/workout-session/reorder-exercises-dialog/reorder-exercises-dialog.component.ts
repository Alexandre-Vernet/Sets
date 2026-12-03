import { ChangeDetectionStrategy, Component, effect, HostListener, inject, input, output, signal } from '@angular/core';
import { Exercise } from '../../../../../interfaces/Exercise';
import { ExerciseService } from '../../../../services/exercise.service';
import { AlertService } from '../../../../services/alert.service';
import { getErrorMessage } from '../../../../shared/utils/http-error';
import { I18N } from '../../../../shared/i18n/i18n';

@Component({
    selector: 'app-reorder-exercises-dialog',
    templateUrl: './reorder-exercises-dialog.component.html',
    styleUrl: './reorder-exercises-dialog.component.scss',
    changeDetection: ChangeDetectionStrategy.OnPush,
    standalone: true
})
export class ReorderExercisesDialogComponent {
    protected readonly i18n = I18N.workout.reorderExercisesDialog;

    open = input.required<boolean>();
    exercises = input.required<Exercise[]>();
    muscleGroupId = input.required<number>();

    closed = output<void>();
    reordered = output<Exercise[]>();

    protected readonly orderedExercises = signal<Exercise[]>([]);
    protected readonly draggingIndex = signal<number | null>(null);
    protected readonly dragOffsetY = signal(0);
    protected readonly saving = signal(false);

    private readonly exerciseService = inject(ExerciseService);
    private readonly alertService = inject(AlertService);

    private pointerId: number | null = null;
    private startY = 0;
    private slotHeight = 0;

    constructor() {
        effect(() => {
            if (this.open()) {
                this.orderedExercises.set([...this.exercises()]);
            }
        });
    }

    @HostListener('document:keydown.escape')
    protected onEscape() {
        if (this.open()) {
            this.close();
        }
    }

    protected onPointerDown(event: PointerEvent, index: number) {
        if (this.orderedExercises().length < 2) {
            return;
        }

        const handle = event.currentTarget as HTMLElement;
        const row = handle.closest<HTMLElement>('.reorder-row');
        if (!row) {
            return;
        }

        handle.setPointerCapture(event.pointerId);
        this.pointerId = event.pointerId;
        this.startY = event.clientY;
        this.slotHeight = row.getBoundingClientRect().height + this.readRowGap(row);
        this.draggingIndex.set(index);
        this.dragOffsetY.set(0);
    }

    protected onPointerMove(event: PointerEvent) {
        const draggingIndex = this.draggingIndex();
        if (draggingIndex === null || event.pointerId !== this.pointerId || this.slotHeight === 0) {
            return;
        }

        const deltaY = event.clientY - this.startY;
        const steps = Math.trunc(deltaY / this.slotHeight + Math.sign(deltaY) * 0.5);
        const targetIndex = Math.min(Math.max(draggingIndex + steps, 0), this.orderedExercises().length - 1);

        if (targetIndex !== draggingIndex) {
            this.orderedExercises.update(list => {
                const next = [...list];
                const [moved] = next.splice(draggingIndex, 1);
                next.splice(targetIndex, 0, moved);
                return next;
            });
            this.startY += (targetIndex - draggingIndex) * this.slotHeight;
            this.draggingIndex.set(targetIndex);
        }

        this.dragOffsetY.set(event.clientY - this.startY);
    }

    protected onPointerUp() {
        this.draggingIndex.set(null);
        this.dragOffsetY.set(0);
        this.pointerId = null;
    }

    protected rowTransform(index: number): string | null {
        return this.draggingIndex() === index ? `translateY(${ this.dragOffsetY() }px)` : null;
    }

    protected close() {
        const exerciseIds = this.orderedExercises().map(exercise => exercise.id!);
        const hasChanged = exerciseIds.some((id, index) => id !== this.exercises()[index]?.id);

        if (!hasChanged) {
            this.closed.emit();
            return;
        }

        this.saving.set(true);
        this.exerciseService.reorderExercises(this.muscleGroupId(), exerciseIds)
            .subscribe({
                next: (exercises) => {
                    this.saving.set(false);
                    this.reordered.emit(exercises);
                    this.closed.emit();
                },
                error: (err) => {
                    this.saving.set(false);
                    this.alertService.show({
                        severity: 'error',
                        message: getErrorMessage(err, this.i18n.updateErrorMessage)
                    });
                }
            });
    }

    private readRowGap(row: HTMLElement): number {
        const container = row.parentElement;
        if (!container) {
            return 0;
        }

        const gap = getComputedStyle(container).rowGap;
        return gap ? parseFloat(gap) : 0;
    }
}
