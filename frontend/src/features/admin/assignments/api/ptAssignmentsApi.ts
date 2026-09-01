import axios from "axios";
import { httpClient } from "../../../../lib/httpClient";
import type { PtMemberAssignment } from "../types/ptAssignment.types";

function record(value: unknown): value is Record<string, unknown> {
    return value !== null && typeof value === "object";
}

function isAssignment(value: unknown): value is PtMemberAssignment {
    return record(value)
        && Number.isInteger(value.id) && Number(value.id) > 0
        && Number.isInteger(value.ptUserId) && Number(value.ptUserId) > 0
        && typeof value.ptFullName === "string" && typeof value.ptEmail === "string"
        && Number.isInteger(value.memberUserId) && Number(value.memberUserId) > 0
        && typeof value.memberFullName === "string" && typeof value.memberEmail === "string"
        && typeof value.active === "boolean" && typeof value.assignedAt === "string";
}

export class PtAssignmentApiError extends Error {
    constructor(public errorCode: string, message: string) {
        super(message);
        this.name = "PtAssignmentApiError";
    }
}

async function request<T>(call: () => Promise<{ status: number; data: unknown }>,
                          check: (value: unknown) => value is T): Promise<T> {
    let response: { status: number; data: unknown };
    try {
        response = await call();
    } catch (error) {
        if (!axios.isAxiosError(error) || !error.response) {
            throw new PtAssignmentApiError("NETWORK-001", "Không thể kết nối đến hệ thống");
        }
        response = { status: error.response.status, data: error.response.data };
    }
    if (record(response.data) && response.data.success === false
            && typeof response.data.errorCode === "string" && typeof response.data.message === "string") {
        throw new PtAssignmentApiError(response.data.errorCode, response.data.message);
    }
    if (response.status < 200 || response.status >= 300 || !record(response.data)
            || response.data.success !== true || !check(response.data.data)) {
        throw new PtAssignmentApiError("SYS-001", "Phản hồi phân công PT không đúng contract");
    }
    return response.data.data;
}

export function getPtAssignments() {
    return request(() => httpClient.get("/admin/pt-assignments"),
        (value): value is PtMemberAssignment[] => Array.isArray(value) && value.every(isAssignment));
}

export function createPtAssignment(ptUserId: number, memberUserId: number) {
    return request(() => httpClient.post("/admin/pt-assignments", { ptUserId, memberUserId }), isAssignment);
}

export function deactivatePtAssignment(id: number) {
    return request(() => httpClient.delete(`/admin/pt-assignments/${id}`), isAssignment);
}

export function ptAssignmentErrorMessage(error: unknown) {
    return error instanceof PtAssignmentApiError
        ? `${error.errorCode} · ${error.message.replace(/[.]+$/, "")}`
        : "SYS-001 · Không thể xử lý phân công PT";
}
