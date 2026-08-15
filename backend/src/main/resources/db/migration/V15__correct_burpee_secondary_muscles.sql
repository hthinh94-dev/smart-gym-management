DELETE esm
FROM exercise_secondary_muscles esm
JOIN exercises e ON e.id = esm.exercise_id
WHERE e.normalized_name = 'burpee'
  AND esm.muscle_group = 'FULL_BODY';

INSERT INTO exercise_secondary_muscles (exercise_id, muscle_group)
SELECT e.id, 'SHOULDERS'
FROM exercises e
WHERE e.normalized_name = 'burpee'
  AND NOT EXISTS (
      SELECT 1
      FROM exercise_secondary_muscles esm
      WHERE esm.exercise_id = e.id
        AND esm.muscle_group = 'SHOULDERS'
  );
