import { useEffect } from "react";
import { exerciseLabels, type Exercise } from "../types/exercise.types";

export function ExerciseDetailDialog({ item, onClose }: { item: Exercise; onClose: () => void }) {
    useEffect(() => { const handler = (event: KeyboardEvent) => { if (event.key === "Escape") onClose(); }; document.addEventListener("keydown", handler); return () => document.removeEventListener("keydown", handler); }, [onClose]);
    return <div className="exercise-dialog-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}><section className="exercise-detail-dialog" role="dialog" aria-modal="true" aria-labelledby="exerciseDetailTitle">
        <header><div><p className="page-eyebrow">Chi tiết bài tập</p><h2 id="exerciseDetailTitle">{item.name}</h2></div><button type="button" aria-label="Đóng chi tiết bài tập" onClick={onClose}>X</button></header>
        <dl className="exercise-detail-grid"><div><dt>Nhóm cơ chính</dt><dd>{exerciseLabels[item.primaryMuscleGroup]}</dd></div><div><dt>Kiểu vận động</dt><dd>{exerciseLabels[item.movementPattern]}</dd></div><div><dt>Độ khó</dt><dd>{exerciseLabels[item.difficultyLevel]}</dd></div><div><dt>Thiết bị</dt><dd>{item.equipmentRequired.length ? item.equipmentRequired.map((value) => exerciseLabels[value]).join(", ") : "Không cần thiết bị"}</dd></div></dl>
        <div className="exercise-instructions"><h3>Hướng dẫn thực hiện</h3><p>{item.instructionText}</p></div>
        <div className="exercise-metadata"><div><strong>Nhóm cơ phụ</strong><span>{item.secondaryMuscleGroups.length ? item.secondaryMuscleGroups.map((value) => exerciseLabels[value]).join(", ") : "Không có"}</span></div><div><strong>Vùng cơ thể</strong><span>{item.targetBodyRegions.map((value) => exerciseLabels[value]).join(", ")}</span></div><div><strong>Lưu ý hạn chế</strong><span>{item.contraindicationTags.length ? item.contraindicationTags.map((value) => exerciseLabels[value]).join(", ") : "Không có"}</span></div></div>
        <footer><button type="button" onClick={onClose}>Đóng</button></footer>
    </section></div>;
}
