export const MUSCLE_GROUPS = ["CHEST", "BACK", "SHOULDERS", "ARMS", "LEGS", "GLUTES", "CORE", "CARDIO", "FULL_BODY"] as const;
export const MOVEMENT_PATTERNS = ["PUSH", "PULL", "SQUAT", "HINGE", "LUNGE", "CARRY", "ROTATION"] as const;
export const DIFFICULTY_LEVELS = ["BEGINNER", "INTERMEDIATE", "ADVANCED"] as const;
export const BODY_REGIONS = ["UPPER_BODY", "LOWER_BODY", "CORE", "FULL_BODY"] as const;
export const EQUIPMENT = ["BARBELL", "DUMBBELL", "MACHINE", "CABLE", "BENCH"] as const;
export const CONTRAINDICATION_TAGS = ["KNEE_FLEXION_LIMITED", "OVERHEAD_MOVEMENT_LIMITED", "LOWER_BACK_LOAD_LIMITED", "WRIST_FLEXION_LIMITED", "NECK_LOAD_LIMITED"] as const;

export type MuscleGroup = typeof MUSCLE_GROUPS[number];
export type MovementPattern = typeof MOVEMENT_PATTERNS[number];
export type DifficultyLevel = typeof DIFFICULTY_LEVELS[number];
export type BodyRegion = typeof BODY_REGIONS[number];
export type Equipment = typeof EQUIPMENT[number];
export type ContraindicationTag = typeof CONTRAINDICATION_TAGS[number];

export type Exercise = {
    id: number;
    name: string;
    primaryMuscleGroup: MuscleGroup;
    secondaryMuscleGroups: MuscleGroup[];
    movementPattern: MovementPattern;
    targetBodyRegions: BodyRegion[];
    equipmentRequired: Equipment[];
    difficultyLevel: DifficultyLevel;
    contraindicationTags: ContraindicationTag[];
    instructionText: string;
    isActive?: boolean;
    createdAt: string;
    updatedAt: string;
};

export type ExerciseInput = Omit<Exercise, "id" | "isActive" | "createdAt" | "updatedAt">;

export type ExerciseFilters = {
    page: number;
    size: number;
    search: string;
    muscleGroup: MuscleGroup | "";
    equipment: Equipment | "";
    difficulty: DifficultyLevel | "";
};

export type ExercisePage = {
    content: Exercise[];
    totalElements: number;
    totalPages: number;
    currentPage: number;
    pageSize: number;
};

export const exerciseLabels = {
    CHEST: "Ngực", BACK: "Lưng", SHOULDERS: "Vai", ARMS: "Tay", LEGS: "Chân", GLUTES: "Mông", CORE: "Cơ trung tâm", CARDIO: "Tim mạch", FULL_BODY: "Toàn thân",
    PUSH: "Đẩy", PULL: "Kéo", SQUAT: "Squat", HINGE: "Gập hông", LUNGE: "Chùng chân", CARRY: "Mang tải", ROTATION: "Xoay",
    BEGINNER: "Cơ bản", INTERMEDIATE: "Trung cấp", ADVANCED: "Nâng cao",
    UPPER_BODY: "Thân trên", LOWER_BODY: "Thân dưới",
    BARBELL: "Thanh đòn", DUMBBELL: "Tạ đơn", MACHINE: "Máy tập", CABLE: "Cáp", BENCH: "Ghế tập",
    KNEE_FLEXION_LIMITED: "Hạn chế gập gối", OVERHEAD_MOVEMENT_LIMITED: "Hạn chế đưa tay qua đầu", LOWER_BACK_LOAD_LIMITED: "Hạn chế tải lưng dưới", WRIST_FLEXION_LIMITED: "Hạn chế gập cổ tay", NECK_LOAD_LIMITED: "Hạn chế tải vùng cổ",
} satisfies Record<MuscleGroup | MovementPattern | DifficultyLevel | BodyRegion | Equipment | ContraindicationTag, string>;
