import { exerciseLabels, type Exercise } from "../types/exercise.types";

export function ExerciseTable({ items, onView, onEdit, onDeactivate, pendingId, showStatus = false }: { items: Exercise[]; onView: (item: Exercise) => void; onEdit?: (item: Exercise) => void; onDeactivate?: (item: Exercise) => void; pendingId?: number; showStatus?: boolean }) {
    return <div className="exercise-table-shell"><table className={`exercise-table${showStatus ? " exercise-table-admin" : ""}`}><thead><tr><th>Bài tập</th><th>Nhóm cơ chính</th><th>Kiểu vận động</th><th>Thiết bị</th><th>Độ khó</th>{showStatus && <th>Trạng thái</th>}<th>Thao tác</th></tr></thead><tbody>{items.map((item) => <tr key={item.id}>
        <td><strong>{item.name}</strong><span>{item.targetBodyRegions.map((value) => exerciseLabels[value]).join(", ")}</span></td>
        <td>{exerciseLabels[item.primaryMuscleGroup]}</td><td>{exerciseLabels[item.movementPattern]}</td>
        <td>{item.equipmentRequired.length ? item.equipmentRequired.map((value) => exerciseLabels[value]).join(", ") : "Không cần thiết bị"}</td>
        <td><span className={`exercise-difficulty ${item.difficultyLevel.toLowerCase()}`}>{exerciseLabels[item.difficultyLevel]}</span></td>
        {showStatus && <td><span className={`exercise-status ${item.isActive === false ? "inactive" : "active"}`}>{item.isActive === false ? "INACTIVE" : "ACTIVE"}</span></td>}
        <td><div className="exercise-row-actions"><button type="button" onClick={() => onView(item)}>Xem</button>{onEdit && <button type="button" onClick={() => onEdit(item)} disabled={pendingId === item.id}>Cập nhật</button>}{onDeactivate && item.isActive !== false && <button className="danger-action" type="button" onClick={() => onDeactivate(item)} disabled={pendingId === item.id}>{pendingId === item.id ? "Đang xử lý" : "Vô hiệu hóa"}</button>}{onDeactivate && item.isActive === false && <span className="exercise-inactive-note">Đã vô hiệu hóa</span>}</div></td>
    </tr>)}</tbody></table></div>;
}
