import { Route, RouterOutlet } from '@angular/router';
import { ListExercisesComponent } from './navbar/library/list-exercises/list-exercises.component';
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { authGuard } from './auth/auth.guard';
import {
    SelectMuscleGroupWorkoutComponent
} from './navbar/workout/select-muscle-group-workout/select-muscle-group-workout.component';
import { MenuUrls } from './shared/menu-urls';
import { WorkoutSessionComponent } from './navbar/workout/workout-session/workout-session.component';
import { ViewProfileComponent } from './navbar/view-profile/view-profile.component';
import { CalendarComponent } from './navbar/calendar/calendar.component';
import { ResetPasswordComponent } from './auth/reset-password/reset-password.component';
import { ViewExerciseComponent } from './navbar/library/view-exercise/view-exercise.component';
import { GraphsComponent } from './navbar/stats/graphs/graphs.component';
import { StatsComponent } from './navbar/stats/stats.component';
import { AddExerciseComponent } from './navbar/view-profile/admin/add-exercise/add-exercise.component';
import { defaultHomePageGuard } from './auth/default-home-page.guard';
import { NotFoundComponent } from "./shared/not-found/not-found.component";
import { ListGymComponent } from './navbar/view-profile/list-gym/list-gym.component';
import { I18N } from './shared/i18n/i18n';


export const appRoutes: Route[] = [
    {
        // ViewExerciseComponent is nested (not a sibling) so ListExercisesComponent stays
        // mounted underneath it — the exercise detail renders in its child <router-outlet>
        // as a sliding overlay instead of a full page swap, while keeping a real,
        // shareable URL and working browser back button.
        path: MenuUrls.library,
        component: ListExercisesComponent,
        title: I18N.library.listExercises.title,
        children: [
            {
                path: 'exercise/:exerciseId',
                component: ViewExerciseComponent
            },
            {
                path: '**',
                redirectTo: ''
            }
        ]
    },
    {
        path: MenuUrls.calendar,
        component: CalendarComponent,
        title: I18N.navbar.calendar,
        canActivate: [authGuard]
    },
    {
        path: MenuUrls.workout,
        children: [
            {
                path: 'select-muscle-group-workout',
                component: SelectMuscleGroupWorkoutComponent,
                title: I18N.workout.selectMuscleGroup.title
            },
            {
                path: 'workout-session/:muscleGroupId',
                component: WorkoutSessionComponent,
                title: I18N.navbar.workout
            },
            {
                path: '**',
                redirectTo: 'select-muscle-group-workout'
            }
        ],
        canActivate: [authGuard]
    },
    {
        path: MenuUrls.stats,
        canActivate: [authGuard],
        children: [
            {
                path: '',
                component: StatsComponent,
                title: I18N.stats.stats.title
            },
            {
                path: 'graphs/:exerciseId',
                component: GraphsComponent
            },
            {
                path: '**',
                redirectTo: ''
            }
        ]
    },
    {
        path: MenuUrls.user,
        children: [
            {
                path: 'view-profile',
                component: ViewProfileComponent,
                title: I18N.navbar.profile
            },
            {
                path: 'gym',
                component: ListGymComponent,
                title: I18N.viewProfile.listGym.title
            },
            {
                path: '**',
                redirectTo: 'view-profile'
            },
        ],
        canActivate: [authGuard]
    },
    {
        path: MenuUrls.admin,
        children: [
            {
                path: 'add-exercise',
                component: AddExerciseComponent,
                title: I18N.viewProfile.addExercise.titleAdd
            },
            {
                path: 'update-exercise/:exerciseId',
                component: AddExerciseComponent,
                title: I18N.viewProfile.addExercise.titleEdit
            },
            {
                path: '**',
                redirectTo: 'view-profile'
            },
        ],
        canActivate: [authGuard]
    },
    {
        path: 'auth',
        children: [
            {
                path: 'login',
                component: LoginComponent,
                title: I18N.auth.login.title
            },
            {
                path: 'register',
                component: RegisterComponent,
                title: I18N.auth.register.title
            },
            {
                path: 'reset-password',
                component: ResetPasswordComponent,
                title: I18N.auth.resetPassword.title
            },
            {
                path: '**',
                redirectTo: 'login'
            }
        ]
    },
    {
        path: 'not-found',
        component: NotFoundComponent,
        title: I18N.common.notFound.title
    },
    {
        path: '**',
        canActivate: [defaultHomePageGuard],
        component: RouterOutlet
    }
];
