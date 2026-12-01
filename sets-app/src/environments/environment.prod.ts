export const environment = {
    production: true,
    API_URL: 'https://sets-api.alexandre-vernet.fr/api',
    authUrl: () => `${ environment.API_URL }/auth`,
    muscleGroupUrl: () => `${ environment.API_URL }/muscle-group`,
    muscleUrl: () => `${ environment.API_URL }/muscle`,
    userExerciseUrl: () => `${ environment.API_URL }/user-exercise`,
    exerciseUrl: () => `${ environment.API_URL }/exercises`,
    historyUrl: () => `${ environment.API_URL }/history`,
    workoutUrl: () => `${ environment.API_URL }/workout`,
    passwordResetTokenUrl: () => `${ environment.API_URL }/password-reset-token`,
    gymUrl: () => `${ environment.API_URL }/gym`,
};
