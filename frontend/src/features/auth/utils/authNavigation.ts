import type { RoleName } from "../types/auth.types";

export function getAuthenticatedHomePath(role: RoleName) {
    if (role === "ROLE_ADMIN") return "/admin/users";
    if (role === "ROLE_PT") return "/pt/subscriptions/expiring";
    return "/member";
}
