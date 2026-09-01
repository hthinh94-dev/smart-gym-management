import type { WorkoutPlanExercise } from "../types/workoutPlan.types";
import { exerciseLabels } from "../../../exercises/types/exercise.types";

export function WorkoutExerciseRow({ exercise, editable, onEdit }: { exercise: WorkoutPlanExercise; editable?: boolean; onEdit?: () => void }) {
    return <article className="workout-exercise-row">
        <div className="workout-exercise-name">
            <strong>{exercise.exerciseName}</strong>
            {exercise.notes && <p>{exercise.notes}</p>}
            {exercise.equipmentRequired && <p className="workout-exercise-equipment">Thiết bị: {exercise.equipmentRequired.length > 0 ? exercise.equipmentRequired.map((item) => exerciseLabels[item]).join(", ") : "Không cần thiết bị"}</p>}
            {editable && exercise.workoutPlanDetailId && <button type="button" className="workout-exercise-edit" onClick={onEdit}>Chỉnh sửa bài tập</button>}
        </div>
        <dl className="workout-exercise-metrics">
            <div><dt>Hiệp</dt><dd>{exercise.plannedSets}</dd></div>
            <div><dt>Lần</dt><dd>{exercise.plannedReps}</dd></div>
            <div><dt>RPE</dt><dd>{exercise.plannedRpe}</dd></div>
            <div><dt>Nghỉ</dt><dd>{exercise.restSeconds} giây</dd></div>
        </dl>
    </article>;
}
