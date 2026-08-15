import { DIFFICULTY_LEVELS, EQUIPMENT, MUSCLE_GROUPS, exerciseLabels, type ExerciseFilters as Filters } from "../types/exercise.types";

export function ExerciseFilters({ filters, onChange }: { filters: Filters; onChange: (next: Filters) => void }) {
    function update(values: Partial<Filters>) { onChange({ ...filters, ...values, page: 0 }); }
    return <div className="exercise-filters">
        <label className="exercise-search">Tìm kiếm<input value={filters.search} onChange={(event) => update({ search: event.target.value })} placeholder="Tên bài tập" /></label>
        <label>Nhóm cơ<select value={filters.muscleGroup} onChange={(event) => update({ muscleGroup: event.target.value as Filters["muscleGroup"] })}><option value="">Tất cả</option>{MUSCLE_GROUPS.map((value) => <option value={value} key={value}>{exerciseLabels[value]}</option>)}</select></label>
        <label>Thiết bị<select value={filters.equipment} onChange={(event) => update({ equipment: event.target.value as Filters["equipment"] })}><option value="">Tất cả</option>{EQUIPMENT.map((value) => <option value={value} key={value}>{exerciseLabels[value]}</option>)}</select></label>
        <label>Độ khó<select value={filters.difficulty} onChange={(event) => update({ difficulty: event.target.value as Filters["difficulty"] })}><option value="">Tất cả</option>{DIFFICULTY_LEVELS.map((value) => <option value={value} key={value}>{exerciseLabels[value]}</option>)}</select></label>
    </div>;
}
