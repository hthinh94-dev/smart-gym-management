import { zodResolver } from "@hookform/resolvers/zod";
import { useForm, type SubmitHandler } from "react-hook-form";
import { z } from "zod";
import type { WorkoutLogExerciseOption, WorkoutLogRequest } from "../types/workoutLog.types";
import { getVietnamBusinessDate } from "../../progress/utils/businessDate";

const schema = z.object({
    exerciseKey: z.string().min(1, "Vui lòng chọn bài tập"),
    logDate: z.string().min(1, "Ngày ghi nhận là bắt buộc").refine((value) => value <= getVietnamBusinessDate(), "Ngày log không được ở tương lai"),
    actualSets: z.coerce.number().int("Số set phải là số nguyên").min(1, "Số set tối thiểu là 1").max(10, "Số set tối đa là 10"),
    actualReps: z.coerce.number().int("Số reps phải là số nguyên").min(1, "Số reps tối thiểu là 1").max(100, "Số reps tối đa là 100"),
    weightUsedKg: z.coerce.number().min(0, "Khối lượng tạ không được âm").max(99999, "Khối lượng tạ vượt quá giới hạn"),
    actualRpe: z.coerce.number().min(1, "RPE tối thiểu là 1").max(10, "RPE tối đa là 10"),
    notes: z.string().max(1000, "Ghi chú tối đa 1000 ký tự"),
});
type FormValues = z.input<typeof schema>;

export function WorkoutLogForm({ exercises, isSaving, error, onSubmit }: { exercises: WorkoutLogExerciseOption[]; isSaving: boolean; error?: unknown; onSubmit: (payload: WorkoutLogRequest) => void }) {
    const form = useForm<FormValues>({ defaultValues: { exerciseKey: "", logDate: getVietnamBusinessDate(), actualSets: "", actualReps: "", weightUsedKg: "", actualRpe: "", notes: "" }, resolver: zodResolver(schema), mode: "onBlur" });
    const submit: SubmitHandler<FormValues> = (values) => {
        const selected = exercises.find((item) => item.workoutPlanDetailId === Number(values.exerciseKey));
        if (!selected?.workoutPlanDetailId) return;
        onSubmit({ exerciseId: selected.exerciseId, workoutPlanDetailId: selected.workoutPlanDetailId, logDate: values.logDate, actualSets: Number(values.actualSets), actualReps: Number(values.actualReps), weightUsedKg: Number(values.weightUsedKg), actualRpe: Number(values.actualRpe), ...(values.notes.trim() ? { notes: values.notes.trim() } : {}) });
    };
    return <section className="workout-log-form-section" aria-labelledby="workout-log-form-title">
        <div className="member-section-heading"><p>Ghi nhận kết quả</p><h2 id="workout-log-form-title">Nhật ký buổi tập</h2></div>
        {exercises.length === 0 && <p className="workout-log-inline-note">Giáo án ACTIVE chưa có mã chi tiết bài tập để ghi nhật ký. Vui lòng tải lại sau khi giáo án được cập nhật</p>}
        <form className="workout-log-form" onSubmit={form.handleSubmit(submit)} noValidate>
            <label>Bài tập *<select disabled={isSaving || exercises.length === 0} {...form.register("exerciseKey")}><option value="">Chọn bài tập trong giáo án ACTIVE</option>{exercises.map((item) => <option key={item.workoutPlanDetailId} value={item.workoutPlanDetailId}>{item.dayName} · {item.exerciseName}</option>)}</select>{form.formState.errors.exerciseKey && <span className="workout-log-field-error">{form.formState.errors.exerciseKey.message}</span>}</label>
            <label>Ngày tập *<input type="date" max={getVietnamBusinessDate()} disabled={isSaving} {...form.register("logDate")} />{form.formState.errors.logDate && <span className="workout-log-field-error">{form.formState.errors.logDate.message}</span>}</label>
            <label>Set thực tế *<input type="number" min="1" max="10" step="1" placeholder="4" disabled={isSaving} {...form.register("actualSets")} />{form.formState.errors.actualSets && <span className="workout-log-field-error">{form.formState.errors.actualSets.message}</span>}</label>
            <label>Reps thực tế *<input type="number" min="1" max="100" step="1" placeholder="10" disabled={isSaving} {...form.register("actualReps")} />{form.formState.errors.actualReps && <span className="workout-log-field-error">{form.formState.errors.actualReps.message}</span>}</label>
            <label>Khối lượng tạ (kg) *<input type="number" min="0" step="0.1" placeholder="22.5" disabled={isSaving} {...form.register("weightUsedKg")} />{form.formState.errors.weightUsedKg && <span className="workout-log-field-error">{form.formState.errors.weightUsedKg.message}</span>}</label>
            <label>RPE thực tế *<input type="number" min="1" max="10" step="0.1" placeholder="8" disabled={isSaving} {...form.register("actualRpe")} />{form.formState.errors.actualRpe && <span className="workout-log-field-error">{form.formState.errors.actualRpe.message}</span>}</label>
            <label className="workout-log-notes">Ghi chú <textarea maxLength={1000} rows={3} placeholder="Cảm nhận sau buổi tập" disabled={isSaving} {...form.register("notes")} />{form.formState.errors.notes && <span className="workout-log-field-error">{form.formState.errors.notes.message}</span>}</label>
            {error instanceof Error && <div className="workout-log-api-error" role="alert">{error.message}</div>}
            <button className="workout-log-submit" type="submit" disabled={isSaving || exercises.length === 0}>{isSaving ? "Đang lưu nhật ký" : "Lưu nhật ký"}</button>
        </form>
    </section>;
}
