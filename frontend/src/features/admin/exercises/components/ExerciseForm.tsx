import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { BODY_REGIONS, CONTRAINDICATION_TAGS, DIFFICULTY_LEVELS, EQUIPMENT, MOVEMENT_PATTERNS, MUSCLE_GROUPS, exerciseLabels, type Exercise, type ExerciseInput } from "../../../exercises/types/exercise.types";

const schema = z.object({
    name: z.string().trim().min(2, "Tên bài tập phải có ít nhất 2 ký tự").max(150, "Tên bài tập tối đa 150 ký tự"),
    primaryMuscleGroup: z.enum(MUSCLE_GROUPS), secondaryMuscleGroups: z.array(z.enum(MUSCLE_GROUPS)), movementPattern: z.enum(MOVEMENT_PATTERNS),
    targetBodyRegions: z.array(z.enum(BODY_REGIONS)).min(1, "Chọn ít nhất một vùng cơ thể"), equipmentRequired: z.array(z.enum(EQUIPMENT)), difficultyLevel: z.enum(DIFFICULTY_LEVELS),
    contraindicationTags: z.array(z.enum(CONTRAINDICATION_TAGS)), instructionText: z.string().trim().min(10, "Hướng dẫn phải có ít nhất 10 ký tự"),
}).refine((value) => !value.secondaryMuscleGroups.includes(value.primaryMuscleGroup), { path: ["secondaryMuscleGroups"], message: "Nhóm cơ phụ không được trùng nhóm cơ chính" });

const empty: ExerciseInput = { name: "", primaryMuscleGroup: "CHEST", secondaryMuscleGroups: [], movementPattern: "PUSH", targetBodyRegions: [], equipmentRequired: [], difficultyLevel: "BEGINNER", contraindicationTags: [], instructionText: "" };

export function ExerciseForm({ current, isPending, apiError, onCancel, onSubmit }: { current?: Exercise; isPending: boolean; apiError?: string; onCancel: () => void; onSubmit: (input: ExerciseInput) => void }) {
    const form = useForm<ExerciseInput>({ resolver: zodResolver(schema), defaultValues: empty });
    useEffect(() => { form.reset(current ? { name: current.name, primaryMuscleGroup: current.primaryMuscleGroup, secondaryMuscleGroups: current.secondaryMuscleGroups, movementPattern: current.movementPattern, targetBodyRegions: current.targetBodyRegions, equipmentRequired: current.equipmentRequired, difficultyLevel: current.difficultyLevel, contraindicationTags: current.contraindicationTags, instructionText: current.instructionText } : empty); }, [current, form]);
    return <form className="exercise-form" onSubmit={form.handleSubmit((values) => onSubmit({ ...values, name: values.name.trim(), instructionText: values.instructionText.trim() }))} noValidate>
        <header><div><p className="page-eyebrow">{current ? "Cập nhật bài tập" : "Tạo bài tập"}</p><h2>{current?.name ?? "Bài tập mới"}</h2></div><button type="button" aria-label="Đóng biểu mẫu bài tập" onClick={onCancel} disabled={isPending}>X</button></header>
        <div className="exercise-form-grid"><label>Tên bài tập *<input {...form.register("name")} />{form.formState.errors.name && <span>{form.formState.errors.name.message}</span>}</label><label>Nhóm cơ chính *<select {...form.register("primaryMuscleGroup")}>{MUSCLE_GROUPS.map((value) => <option value={value} key={value}>{exerciseLabels[value]}</option>)}</select></label><label>Kiểu vận động *<select {...form.register("movementPattern")}>{MOVEMENT_PATTERNS.map((value) => <option value={value} key={value}>{exerciseLabels[value]}</option>)}</select></label><label>Độ khó *<select {...form.register("difficultyLevel")}>{DIFFICULTY_LEVELS.map((value) => <option value={value} key={value}>{exerciseLabels[value]}</option>)}</select></label></div>
        <fieldset><legend>Nhóm cơ phụ</legend><div className="exercise-checkbox-grid">{MUSCLE_GROUPS.map((value) => <label key={value}><input type="checkbox" value={value} {...form.register("secondaryMuscleGroups")} />{exerciseLabels[value]}</label>)}</div>{form.formState.errors.secondaryMuscleGroups && <p className="exercise-field-error">{form.formState.errors.secondaryMuscleGroups.message}</p>}</fieldset>
        <fieldset><legend>Vùng cơ thể *</legend><div className="exercise-checkbox-grid">{BODY_REGIONS.map((value) => <label key={value}><input type="checkbox" value={value} {...form.register("targetBodyRegions")} />{exerciseLabels[value]}</label>)}</div>{form.formState.errors.targetBodyRegions && <p className="exercise-field-error">{form.formState.errors.targetBodyRegions.message}</p>}</fieldset>
        <fieldset><legend>Thiết bị <span>Để trống nếu là bài bodyweight</span></legend><div className="exercise-checkbox-grid">{EQUIPMENT.map((value) => <label key={value}><input type="checkbox" value={value} {...form.register("equipmentRequired")} />{exerciseLabels[value]}</label>)}</div></fieldset>
        <fieldset><legend>Chống chỉ định</legend><div className="exercise-checkbox-grid">{CONTRAINDICATION_TAGS.map((value) => <label key={value}><input type="checkbox" value={value} {...form.register("contraindicationTags")} />{exerciseLabels[value]}</label>)}</div></fieldset>
        <label className="exercise-instruction-field">Hướng dẫn thực hiện *<textarea rows={5} {...form.register("instructionText")} />{form.formState.errors.instructionText && <span>{form.formState.errors.instructionText.message}</span>}</label>
        {apiError && <div className="exercise-form-api-error" role="alert">{apiError}</div>}
        <footer><button type="button" onClick={onCancel} disabled={isPending}>Quay lại</button><button className="primary-action" type="submit" disabled={isPending}>{isPending ? "Đang lưu" : current ? "Lưu thay đổi" : "Tạo bài tập"}</button></footer>
    </form>;
}
