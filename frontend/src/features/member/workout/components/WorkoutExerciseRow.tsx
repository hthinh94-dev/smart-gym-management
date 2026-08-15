import type { WorkoutPlanExercise } from "../types/workoutPlan.types";

export function WorkoutExerciseRow({ exercise }: { exercise: WorkoutPlanExercise }) {
    return <article className="workout-exercise-row">
        <div className="workout-exercise-name">
            <strong>{exercise.exerciseName}</strong>
            {exercise.notes && <p>{exercise.notes}</p>}
        </div>
        <dl className="workout-exercise-metrics">
            <div><dt>Hiệp</dt><dd>{exercise.plannedSets}</dd></div>
            <div><dt>Lần</dt><dd>{exercise.plannedReps}</dd></div>
            <div><dt>RPE</dt><dd>{exercise.plannedRpe}</dd></div>
            <div><dt>Nghỉ</dt><dd>{exercise.restSeconds} giây</dd></div>
        </dl>
    </article>;
}
