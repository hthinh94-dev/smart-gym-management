import { useState } from "react";
import type { WorkoutPlanExercise, WorkoutPlanExerciseUpdateRequest } from "../types/workoutPlan.types";

export function WorkoutPlanExerciseEditDialog({ exercise, isPending, error, onCancel, onConfirm }: {
    exercise: WorkoutPlanExercise;
    isPending: boolean;
    error?: string;
    onCancel: () => void;
    onConfirm: (request: WorkoutPlanExerciseUpdateRequest) => void;
}) {
    const [sets, setSets] = useState(String(exercise.plannedSets));
    const [reps, setReps] = useState(String(exercise.plannedReps));
    const [rpe, setRpe] = useState(String(exercise.plannedRpe));
    const [rest, setRest] = useState(String(exercise.restSeconds));
    const [notes, setNotes] = useState(exercise.notes ?? "");
    function submit() {
        onConfirm({ exerciseId: exercise.exerciseId, plannedSets: Number(sets), plannedReps: Number(reps), plannedRpe: Number(rpe), restSeconds: Number(rest), notes: notes.trim() || undefined });
    }
    return <div className="workout-dialog-backdrop"><section className="workout-activate-dialog workout-edit-dialog" role="dialog" aria-modal="true" aria-labelledby="edit-workout-exercise-title">
        <p className="page-eyebrow">Chỉnh sửa giáo án</p><h2 id="edit-workout-exercise-title">{exercise.exerciseName}</h2>
        <div className="workout-edit-fields"><label>Hiệp<input type="number" min="1" max="5" value={sets} disabled={isPending} onChange={(event) => setSets(event.target.value)} /></label><label>Lần<input type="number" min="1" max="30" value={reps} disabled={isPending} onChange={(event) => setReps(event.target.value)} /></label><label>RPE<input type="number" min="6" max="9" step="0.5" value={rpe} disabled={isPending} onChange={(event) => setRpe(event.target.value)} /></label><label>Nghỉ (giây)<input type="number" min="30" max="300" value={rest} disabled={isPending} onChange={(event) => setRest(event.target.value)} /></label></div>
        <label className="workout-edit-notes">Ghi chú<textarea maxLength={500} value={notes} disabled={isPending} onChange={(event) => setNotes(event.target.value)} /></label>
        {error && <p className="workout-dialog-error" role="alert">{error}</p>}
        <div><button type="button" disabled={isPending} onClick={onCancel}>Hủy chỉnh sửa</button><button type="button" disabled={isPending} onClick={submit}>{isPending ? "Đang lưu" : "Lưu thay đổi"}</button></div>
    </section></div>;
}
