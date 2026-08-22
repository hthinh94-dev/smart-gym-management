import type { WorkoutLogFilters as Filters } from "../types/workoutLog.types";

export function WorkoutLogFilters({ filters, disabled, onChange }: { filters: Filters; disabled?: boolean; onChange: (next: Pick<Filters, "startDate" | "endDate">) => void }) {
    return <section className="workout-log-filter-section" aria-label="Bộ lọc lịch sử nhật ký"><div className="workout-log-filter-fields"><label>Từ ngày<input type="date" value={filters.startDate} disabled={disabled} onChange={(event) => onChange({ startDate: event.target.value, endDate: filters.endDate })} /></label><label>Đến ngày<input type="date" value={filters.endDate} disabled={disabled} onChange={(event) => onChange({ startDate: filters.startDate, endDate: event.target.value })} /></label></div></section>;
}
