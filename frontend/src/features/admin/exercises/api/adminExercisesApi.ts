import { httpClient } from "../../../../lib/httpClient";
import { executeExerciseRequest, isExercise, isExercisePage } from "../../../exercises/api/exerciseApi";
import type { ExerciseFilters, ExerciseInput } from "../../../exercises/types/exercise.types";

export function getAdminExercises(filters: ExerciseFilters) {
    const params: Record<string, string | number> = { page: filters.page, size: filters.size };
    if (filters.search.trim()) params.search = filters.search.trim();
    if (filters.muscleGroup) params.muscleGroup = filters.muscleGroup;
    if (filters.equipment) params.equipment = filters.equipment;
    if (filters.difficulty) params.difficulty = filters.difficulty;
    return executeExerciseRequest(() => httpClient.get("/admin/exercises", { params }), isExercisePage)
        .then((response) => response.data);
}

export function createExercise(payload: ExerciseInput) { return executeExerciseRequest(() => httpClient.post("/admin/exercises", payload), isExercise); }
export function updateExercise(id: number, payload: ExerciseInput) { return executeExerciseRequest(() => httpClient.put(`/admin/exercises/${id}`, payload), isExercise); }
export function deactivateExercise(id: number) { return executeExerciseRequest(() => httpClient.delete(`/admin/exercises/${id}`), isExercise); }
