export interface MuscleGroup {
    id: number;
    name?: string;
}

interface MuscleGroupInfo {
    label: string;
    color: string;
}

export type MuscleGroupKey =
    | 'pectoraux'
    | 'abdominaux'
    | 'cardio'
    | 'triceps'
    | 'jambes'
    | 'epaules'
    | 'dos'
    | 'biceps';

export const muscleGroupMap: Record<MuscleGroupKey, MuscleGroupInfo> = {
    pectoraux: {
        label: 'Pectoraux',
        color: '#d50000'
    },
    triceps: {
        label: 'Triceps',
        color: '#f6bf26'
    },
    jambes: {
        label: 'Jambes',
        color: '#33b679'
    },
    epaules: {
        label: 'Épaules',
        color: '#039be5'
    },
    dos: {
        label: 'Dos',
        color: '#3f51b5'
    },
    biceps: {
        label: 'Biceps',
        color: '#8e24aa'
    },
    abdominaux: {
        label: 'Abdominaux',
        color: '#0b8043'
    },
    cardio: {
        label: 'Cardio',
        color: '#e67c73'
    },
};
