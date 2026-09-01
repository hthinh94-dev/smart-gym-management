export function safeNotificationTarget(value: string | null) {
    return value
        && value.startsWith("/")
        && !value.startsWith("//")
        && !value.includes("\\")
        ? value
        : null;
}
