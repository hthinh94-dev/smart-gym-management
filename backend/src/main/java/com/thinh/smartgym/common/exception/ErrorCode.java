package com.thinh.smartgym.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    EMAIL_ALREADY_EXISTS(
            "ACC-001",
            HttpStatus.CONFLICT,
            "Email này đã được sử dụng bởi một tài khoản khác trong hệ thống."
    ),
    INVALID_PASSWORD(
            "ACC-002",
            HttpStatus.BAD_REQUEST,
            "Mật khẩu không đáp ứng yêu cầu bảo mật."
    ),
    ACCOUNT_LOCKED(
            "ACC-004",
            HttpStatus.FORBIDDEN,
            "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên để được hỗ trợ."
    ),
    ACCOUNT_DISABLED(
            "ACC-006",
            HttpStatus.FORBIDDEN,
            "Tài khoản đã bị vô hiệu hóa vĩnh viễn. Vui lòng liên hệ ban quản trị."
    ),
    INVALID_CREDENTIALS(
            "ACC-007",
            HttpStatus.UNAUTHORIZED,
            "Tên đăng nhập hoặc mật khẩu không chính xác."
    ),
    PROFILE_NOT_FOUND(
            "PROF-001",
            HttpStatus.NOT_FOUND,
            "Hồ sơ thể trạng chưa được hoàn thiện."
    ),
    ACTIVE_SUBSCRIPTION_REQUIRED(
            "SUB-001",
            HttpStatus.FORBIDDEN,
            "Bạn cần có gói tập còn hiệu lực để sử dụng chức năng này."
    ),
    MEMBERSHIP_PACKAGE_NOT_FOUND(
            "SUB-002",
            HttpStatus.NOT_FOUND,
            "Không tìm thấy gói tập."
    ),
    MEMBERSHIP_PACKAGE_INACTIVE(
            "SUB-003",
            HttpStatus.CONFLICT,
            "Gói tập đã ngừng hoạt động và không thể đăng ký."
    ),
    ACTIVE_SUBSCRIPTION_ALREADY_EXISTS(
            "SUB-004",
            HttpStatus.CONFLICT,
            "Bạn đang có gói tập ACTIVE và không thể đăng ký gói mới."
    ),
    SUBSCRIPTION_NOT_FOUND(
            "SUB-005",
            HttpStatus.NOT_FOUND,
            "Không tìm thấy Subscription hiện hành của hội viên."
    ),
    PENDING_SUBSCRIPTION_ALREADY_EXISTS(
            "SUB-006",
            HttpStatus.CONFLICT,
            "Bạn đã có yêu cầu đăng ký gói tập đang chờ xử lý."
    ),
    CONCURRENT_UPDATE(
            "CON-001",
            HttpStatus.CONFLICT,
            "Dữ liệu yêu cầu đã được một transaction khác cập nhật. Vui lòng tải lại trạng thái trước khi thử lại."
    ),
    MEMBERSHIP_PACKAGE_NAME_ALREADY_EXISTS(
            "SUB-007",
            HttpStatus.CONFLICT,
            "Tên gói tập đã tồn tại."
    ),
    EXERCISE_NOT_FOUND(
            "EXR-001",
            HttpStatus.NOT_FOUND,
            "Không tìm thấy bài tập."
    ),
    EXERCISE_NAME_ALREADY_EXISTS(
            "EXR-002",
            HttpStatus.CONFLICT,
            "Tên bài tập đã tồn tại."
    ),
    CURRENT_WORKOUT_PLAN_NOT_FOUND(
            "WRK-001",
            HttpStatus.NOT_FOUND,
            "Bạn chưa có giáo án tập luyện hiện hành."
    ),
    ACCESS_DENIED(
            "AUTH-002",
            HttpStatus.FORBIDDEN,
            "Tài khoản không có quyền thực hiện thao tác này."
    ),
    VALIDATION_ERROR(
            "VAL-001",
            HttpStatus.BAD_REQUEST,
            "Dữ liệu đầu vào không hợp lệ."
    ),
    INTERNAL_CONFIGURATION_ERROR(
            "SYS-001",
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Hệ thống chưa được cấu hình đầy đủ. Vui lòng liên hệ quản trị viên."
    ),
    RECOMMENDATION_GENERATION_FAILED(
            "AI-001",
            HttpStatus.BAD_GATEWAY,
            "Không thể tạo lộ trình an toàn tại thời điểm hiện tại. Vui lòng thử lại sau."
    ),
    NOTIFICATION_NOT_FOUND(
            "NOT-001",
            HttpStatus.NOT_FOUND,
            "Không tìm thấy thông báo thuộc tài khoản hiện hành."
    );

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;

    ErrorCode(String code, HttpStatus httpStatus, String message) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getMessage() {
        return message;
    }
}
