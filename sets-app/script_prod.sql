-- Création salle
UPDATE public.gym
SET "name"='Maison'
WHERE id=5;
INSERT INTO public.gym ("name",user_id)
VALUES ('Travail',1);
INSERT INTO public.gym ("name",user_id)
VALUES ('Basic Fit Hypo',1);
INSERT INTO public.gym ("name",user_id)
VALUES ('Basic Fit Barrière de Paris',1);


update workout
set gym_id = 13
WHERE user_id = 1
  and muscle_group_id = 3
  AND "date" > '2025-12-02 00:00:00';



update workout
set gym_id = 14
WHERE user_id = 1
  and muscle_group_id <> 3
  AND "date" > '2026-07-05 00:00:00';





-- Report séance martin
-- Pectoraux
INSERT INTO public.workout (id,user_id,muscle_group_id,"date",gym_id)
VALUES (1200,1,1,'2026-11-14 00:00:00.000',15);
-- Auto-generated SQL script #202611252223
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (37,93.0,1200,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (37,93.0,1200,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (37,93.0,1200,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (37,93.0,1200,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (102,79.0,1200,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (102,79.0,1200,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (102,79.0,1200,7,false);

-- Triceps
INSERT INTO public.workout (id,user_id,muscle_group_id,"date",gym_id)
VALUES (1201,1,2,'2026-11-14 00:00:00.000',15);
-- Auto-generated SQL script #202611252228
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (6,50.0,1201,6,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (6,50.0,1201,6,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (6,50.0,1201,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (6,8.0,1201,9,true);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (6,8.0,1201,9,true);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (71,32.0,1201,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (71,32.0,1201,9,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (99,73.0,1201,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (99,73.0,1201,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (99,73.0,1201,10,false);


-- Epaules
-- Auto-generated SQL script #202611252229
INSERT INTO public.workout (id,user_id,muscle_group_id,"date",gym_id)
VALUES (1202,1,4,'2026-11-14 00:00:00.000',15);

INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (94,41.0,1202,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (94,41.0,1202,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (94,41.0,1202,6,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (13,16.0,1202,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (13,16.0,1202,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (13,16.0,1202,8,false);


-- Dos
INSERT INTO public.workout (id,user_id,muscle_group_id,"date",gym_id)
VALUES (1203,1,5,'2026-11-26 00:00:00.000',15);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (56,63.0,1203,10,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (56,63.0,1203,10,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (56,63.0,1203,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (56,63.0,1203,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (92,45.0,1203,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (92,45.0,1203,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (92,45.0,1203,7,false);


-- Biceps
INSERT INTO public.workout (id,user_id,muscle_group_id,"date",gym_id)
VALUES (1204,1,6,'2026-11-26 00:00:00.000',15);

INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (105,64.0,1204,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (105,64.0,1204,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (105,64.0,1204,6,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (105,64.0,1204,6,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (21,18.0,1204,9,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (21,18.0,1204,9,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (21,18.0,1204,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (101,36.0,1204,9,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (21,36.0,1204,9,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (21,41.0,1204,9,false);



-- Report séance martin 28/11
-- Pectoraux
INSERT INTO public.workout (id,user_id,muscle_group_id,"date",gym_id)
VALUES (1205,1,1,'2026-11-28 00:00:00.000',15);
-- Auto-generated SQL script #202611252223
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (37,93.0,1205,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (37,93.0,1205,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (37,93.0,1205,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (37,100.0,1205,6,false);

INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (102,79.0,1205,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (102,79.0,1205,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (102,79.0,1205,7,false);

-- Triceps
INSERT INTO public.workout (id,user_id,muscle_group_id,"date",gym_id)
VALUES (1206,1,2,'2026-11-28 00:00:00.000',15);
-- Auto-generated SQL script #202611252228
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (6,50.0,1206,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (6,50.0,1206,6,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (6,50.0,1206,7,false);

INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (200,14.0,1206,9,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (200,14.0,1206,9,false);

INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (71,32.0,1206,9,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (71,32.0,1206,9,false);

INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (99,82.0,1206,9,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (99,82.0,1206,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (99,82.0,1206,10,false);


-- Epaules
-- Auto-generated SQL script #202611252229
INSERT INTO public.workout (id,user_id,muscle_group_id,"date",gym_id)
VALUES (1207,1,4,'2026-11-28 00:00:00.000',15);

INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (94,41.0,1207,7,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (94,41.0,1207,6,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (94,41.0,1207,6,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (13,16.0,1207,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (13,16.0,1207,8,false);
INSERT INTO public.history (exercise_id,weight,workout_id,reps,unilateral)
VALUES (13,16.0,1207,8,false);




-- Update extension triceps (nouvel exercice)

UPDATE history h
SET
    exercise_id = 200,
    unilateral = false
    FROM workout w
WHERE w.id = h.workout_id
  AND w.user_id = 1
  AND h.exercise_id = 6
  AND h.unilateral = true;




-- Auto-generated SQL script #202611261954
UPDATE public.gym
SET active=false
WHERE id=5;
