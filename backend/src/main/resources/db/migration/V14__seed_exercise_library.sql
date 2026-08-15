-- Deterministic Exercise Library seed for M4. Bodyweight exercises intentionally
-- have no row in exercise_equipment.

INSERT INTO exercises
    (name, normalized_name, primary_muscle_group, movement_pattern, difficulty_level, instruction_text, is_active)
VALUES
    ('Push-Up', 'push-up', 'CHEST', 'PUSH', 'BEGINNER', 'Keep a straight body line, lower the chest under control, then press to full arm extension.', 1),
    ('Incline Push-Up', 'incline push-up', 'CHEST', 'PUSH', 'BEGINNER', 'Place hands on a stable bench, keep the trunk braced, and press through a full comfortable range.', 1),
    ('Barbell Bench Press', 'barbell bench press', 'CHEST', 'PUSH', 'INTERMEDIATE', 'Set the shoulder blades, lower the bar to the mid chest, and press without lifting the hips.', 1),
    ('Dumbbell Bench Press', 'dumbbell bench press', 'CHEST', 'PUSH', 'INTERMEDIATE', 'Press the dumbbells from chest level while keeping wrists stacked over elbows.', 1),
    ('Cable Chest Fly', 'cable chest fly', 'CHEST', 'PUSH', 'INTERMEDIATE', 'Maintain a soft elbow bend and bring the handles together without rounding the shoulders.', 1),
    ('Machine Chest Press', 'machine chest press', 'CHEST', 'PUSH', 'BEGINNER', 'Adjust the seat to chest height and press the handles forward with controlled tempo.', 1),
    ('Pull-Up', 'pull-up', 'BACK', 'PULL', 'ADVANCED', 'Start from a stable hang, pull the chest toward the bar, and lower without swinging.', 1),
    ('Inverted Row', 'inverted row', 'BACK', 'PULL', 'BEGINNER', 'Keep the body rigid and pull the chest toward the bar while retracting the shoulder blades.', 1),
    ('Barbell Bent-Over Row', 'barbell bent-over row', 'BACK', 'PULL', 'INTERMEDIATE', 'Hinge with a neutral spine and row the bar toward the lower ribs without jerking.', 1),
    ('Seated Cable Row', 'seated cable row', 'BACK', 'PULL', 'BEGINNER', 'Sit tall, pull the handle toward the abdomen, and avoid leaning backward.', 1),
    ('Lat Pulldown', 'lat pulldown', 'BACK', 'PULL', 'BEGINNER', 'Pull the bar toward the upper chest while keeping the torso stable and shoulders down.', 1),
    ('Dumbbell Single-Arm Row', 'dumbbell single-arm row', 'BACK', 'PULL', 'INTERMEDIATE', 'Support the torso on a bench and row the dumbbell toward the hip with a neutral spine.', 1),
    ('Bodyweight Squat', 'bodyweight squat', 'LEGS', 'SQUAT', 'BEGINNER', 'Sit the hips down between the feet, keep knees tracking over toes, and stand tall.', 1),
    ('Goblet Squat', 'goblet squat', 'LEGS', 'SQUAT', 'BEGINNER', 'Hold one dumbbell at the chest, brace the trunk, squat to a comfortable depth, and stand.', 1),
    ('Barbell Back Squat', 'barbell back squat', 'LEGS', 'SQUAT', 'ADVANCED', 'Brace before descending, keep the bar over midfoot, and drive upward with knees tracking toes.', 1),
    ('Machine Leg Press', 'machine leg press', 'LEGS', 'SQUAT', 'BEGINNER', 'Place feet securely, lower until the hips remain supported, and press without locking the knees.', 1),
    ('Reverse Lunge', 'reverse lunge', 'LEGS', 'LUNGE', 'BEGINNER', 'Step backward, lower both knees under control, and return by driving through the front foot.', 1),
    ('Dumbbell Walking Lunge', 'dumbbell walking lunge', 'LEGS', 'LUNGE', 'INTERMEDIATE', 'Take controlled steps, keep the torso upright, and align the front knee over the foot.', 1),
    ('Glute Bridge', 'glute bridge', 'GLUTES', 'HINGE', 'BEGINNER', 'Brace the trunk and extend the hips by squeezing the glutes without arching the lower back.', 1),
    ('Barbell Hip Thrust', 'barbell hip thrust', 'GLUTES', 'HINGE', 'INTERMEDIATE', 'Drive through the feet and extend the hips until the torso is level without overextending.', 1),
    ('Romanian Deadlift', 'romanian deadlift', 'GLUTES', 'HINGE', 'INTERMEDIATE', 'Push the hips backward with a neutral spine and keep the load close to the legs.', 1),
    ('Conventional Deadlift', 'conventional deadlift', 'BACK', 'HINGE', 'ADVANCED', 'Brace firmly, push the floor away, and keep the bar close while standing to full extension.', 1),
    ('Dumbbell Shoulder Press', 'dumbbell shoulder press', 'SHOULDERS', 'PUSH', 'INTERMEDIATE', 'Press overhead with ribs controlled and lower the dumbbells to a comfortable shoulder position.', 1),
    ('Machine Shoulder Press', 'machine shoulder press', 'SHOULDERS', 'PUSH', 'BEGINNER', 'Adjust the seat, keep the back supported, and press without shrugging.', 1),
    ('Dumbbell Lateral Raise', 'dumbbell lateral raise', 'SHOULDERS', 'PUSH', 'BEGINNER', 'Raise the dumbbells to shoulder height with soft elbows and avoid using momentum.', 1),
    ('Cable Face Pull', 'cable face pull', 'SHOULDERS', 'PULL', 'BEGINNER', 'Pull the rope toward eye level and rotate the hands apart while keeping the neck relaxed.', 1),
    ('Dumbbell Biceps Curl', 'dumbbell biceps curl', 'ARMS', 'PULL', 'BEGINNER', 'Keep elbows near the torso, curl without swinging, and lower through a full range.', 1),
    ('Cable Triceps Pushdown', 'cable triceps pushdown', 'ARMS', 'PUSH', 'BEGINNER', 'Keep elbows fixed at the sides and extend the arms without leaning over the handle.', 1),
    ('Bench Dip', 'bench dip', 'ARMS', 'PUSH', 'INTERMEDIATE', 'Keep shoulders controlled, lower only through a comfortable range, and press through the palms.', 1),
    ('Front Plank', 'front plank', 'CORE', 'CARRY', 'BEGINNER', 'Maintain a straight line from head to heels while breathing and bracing the abdomen.', 1),
    ('Dead Bug', 'dead bug', 'CORE', 'ROTATION', 'BEGINNER', 'Keep the lower back supported while extending opposite arm and leg slowly.', 1),
    ('Cable Wood Chop', 'cable wood chop', 'CORE', 'ROTATION', 'INTERMEDIATE', 'Rotate through the trunk and hips under control without pulling only with the arms.', 1),
    ('Farmers Carry', 'farmers carry', 'FULL_BODY', 'CARRY', 'INTERMEDIATE', 'Walk tall with weights at the sides, maintain even steps, and resist leaning.', 1),
    ('Mountain Climber', 'mountain climber', 'CARDIO', 'CARRY', 'BEGINNER', 'Hold a strong plank and alternate driving the knees forward without bouncing the hips.', 1),
    ('Burpee', 'burpee', 'FULL_BODY', 'SQUAT', 'ADVANCED', 'Move from squat to plank and back with control; use a low-impact step variation when needed.', 1),
    ('Dumbbell Thruster', 'dumbbell thruster', 'FULL_BODY', 'SQUAT', 'ADVANCED', 'Drive out of the squat and transfer momentum into an overhead press while keeping the trunk braced.', 1);

INSERT INTO exercise_secondary_muscles (exercise_id, muscle_group)
SELECT id, 'ARMS' FROM exercises WHERE normalized_name IN ('push-up', 'incline push-up', 'barbell bench press', 'dumbbell bench press', 'machine chest press')
UNION ALL SELECT id, 'SHOULDERS' FROM exercises WHERE normalized_name IN ('push-up', 'incline push-up', 'barbell bench press', 'dumbbell bench press', 'cable chest fly', 'machine chest press')
UNION ALL SELECT id, 'ARMS' FROM exercises WHERE normalized_name IN ('pull-up', 'inverted row', 'barbell bent-over row', 'seated cable row', 'lat pulldown', 'dumbbell single-arm row')
UNION ALL SELECT id, 'GLUTES' FROM exercises WHERE normalized_name IN ('bodyweight squat', 'goblet squat', 'barbell back squat', 'machine leg press', 'reverse lunge', 'dumbbell walking lunge')
UNION ALL SELECT id, 'LEGS' FROM exercises WHERE normalized_name IN ('glute bridge', 'barbell hip thrust', 'romanian deadlift', 'conventional deadlift')
UNION ALL SELECT id, 'CORE' FROM exercises WHERE normalized_name IN ('barbell back squat', 'romanian deadlift', 'conventional deadlift', 'farmers carry', 'dumbbell thruster')
UNION ALL SELECT id, 'ARMS' FROM exercises WHERE normalized_name IN ('dumbbell shoulder press', 'machine shoulder press', 'cable face pull')
UNION ALL SELECT id, 'SHOULDERS' FROM exercises WHERE normalized_name IN ('bench dip', 'dumbbell thruster')
UNION ALL SELECT id, 'FULL_BODY' FROM exercises WHERE normalized_name IN ('mountain climber', 'burpee');

INSERT INTO exercise_target_body_regions (exercise_id, body_region)
SELECT id, 'UPPER_BODY' FROM exercises WHERE primary_muscle_group IN ('CHEST', 'BACK', 'SHOULDERS', 'ARMS')
UNION ALL SELECT id, 'LOWER_BODY' FROM exercises WHERE primary_muscle_group IN ('LEGS', 'GLUTES')
UNION ALL SELECT id, 'CORE' FROM exercises WHERE primary_muscle_group = 'CORE'
UNION ALL SELECT id, 'FULL_BODY' FROM exercises WHERE primary_muscle_group IN ('CARDIO', 'FULL_BODY');

INSERT INTO exercise_equipment (exercise_id, equipment)
SELECT id, 'BARBELL' FROM exercises WHERE normalized_name IN ('barbell bench press', 'barbell bent-over row', 'barbell back squat', 'barbell hip thrust', 'romanian deadlift', 'conventional deadlift')
UNION ALL SELECT id, 'BENCH' FROM exercises WHERE normalized_name IN ('incline push-up', 'barbell bench press', 'dumbbell bench press', 'dumbbell single-arm row', 'barbell hip thrust', 'bench dip')
UNION ALL SELECT id, 'DUMBBELL' FROM exercises WHERE normalized_name IN ('dumbbell bench press', 'dumbbell single-arm row', 'goblet squat', 'dumbbell walking lunge', 'dumbbell shoulder press', 'dumbbell lateral raise', 'dumbbell biceps curl', 'farmers carry', 'dumbbell thruster')
UNION ALL SELECT id, 'CABLE' FROM exercises WHERE normalized_name IN ('cable chest fly', 'seated cable row', 'lat pulldown', 'cable face pull', 'cable triceps pushdown', 'cable wood chop')
UNION ALL SELECT id, 'MACHINE' FROM exercises WHERE normalized_name IN ('machine chest press', 'machine leg press', 'machine shoulder press');

INSERT INTO exercise_contraindication_tags (exercise_id, contraindication_tag)
SELECT id, 'WRIST_FLEXION_LIMITED' FROM exercises WHERE normalized_name IN ('push-up', 'incline push-up', 'barbell bench press', 'dumbbell bench press', 'front plank', 'mountain climber', 'burpee')
UNION ALL SELECT id, 'OVERHEAD_MOVEMENT_LIMITED' FROM exercises WHERE normalized_name IN ('dumbbell shoulder press', 'machine shoulder press', 'dumbbell thruster')
UNION ALL SELECT id, 'KNEE_FLEXION_LIMITED' FROM exercises WHERE movement_pattern IN ('SQUAT', 'LUNGE')
UNION ALL SELECT id, 'LOWER_BACK_LOAD_LIMITED' FROM exercises WHERE normalized_name IN ('barbell bent-over row', 'barbell back squat', 'romanian deadlift', 'conventional deadlift', 'cable wood chop', 'farmers carry')
UNION ALL SELECT id, 'NECK_LOAD_LIMITED' FROM exercises WHERE normalized_name IN ('barbell back squat', 'dumbbell shoulder press', 'machine shoulder press');
