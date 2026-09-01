import type { WorkoutDay } from "../types/workoutPlan.types";
import { WorkoutExerciseRow } from "./WorkoutExerciseRow";

export function WorkoutDaySection({ day, editable, onEdit }: { day: WorkoutDay; editable?: boolean; onEdit?: (exercise: WorkoutDay["exercises"][number]) => void }) {
    return <section className="workout-day-section" aria-labelledby={`workout-day-${day.dayNumber}`}>
        <header className="workout-day-heading">
            <div>
                <p className="workout-day-number">Buổi {day.dayNumber}</p>
                <h2 id={`workout-day-${day.dayNumber}`}>{day.dayName}</h2>
            </div>
            {day.focus && <p className="workout-day-focus">{day.focus}</p>}
        </header>
        {day.exercises.length > 0
            ? <div className="workout-exercise-list">{day.exercises.map((exercise) => <WorkoutExerciseRow key={exercise.workoutPlanDetailId ?? exercise.exerciseId} exercise={exercise} editable={editable} onEdit={() => onEdit?.(exercise)} />)}</div>
            : <p className="workout-day-empty">Buổi này chưa có bài tập</p>}
    </section>;
}
