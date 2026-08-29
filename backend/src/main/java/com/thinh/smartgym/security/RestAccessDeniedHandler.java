package com.thinh.smartgym.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.auth.service.RoleTransitionAuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Lớp xử lý ngoại lệ 403 Forbidden khi người dùng đã đăng nhập nhưng không có đủ quyền truy cập tài nguyên.
 * Ghi đè hoàn toàn phản hồi mặc định của Spring Security bằng dữ liệu JSON chuẩn hóa.
 */
@Component
@RequiredArgsConstructor
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;
    private final RoleTransitionAuditService roleTransitionAuditService;
    private static final Pattern ROLE_TRANSITION_PATH = Pattern.compile("^/api/v1/admin/users/(\\d+)/role$");

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);

        ErrorResponse body;
        if (accessDeniedException instanceof AccountStatusAccessDeniedException accountStatusException) {
            body = ErrorResponse.of(
                    accountStatusException.getErrorCode(),
                    accountStatusException.getMessage(),
                    Map.of("accountStatus", accountStatusException.getAccountStatus().name())
            );
        } else {
            auditDeniedRoleTransition(request);
            ErrorCode errorCode = ErrorCode.ACCESS_DENIED;
            body = ErrorResponse.of(
                    errorCode.getCode(),
                    errorCode.getMessage(),
                    Map.of()
            );
        }

        objectMapper.writeValue(response.getOutputStream(), body);
    }

    private void auditDeniedRoleTransition(HttpServletRequest request) {
        var matcher = ROLE_TRANSITION_PATH.matcher(request.getRequestURI());
        if (!matcher.matches()) return;
        try {
            var authentication = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication();
            Long actorId = authentication != null
                    && authentication.getPrincipal() instanceof AuthenticatedUserPrincipal principal
                    ? principal.getId() : null;
            roleTransitionAuditService.recordFailure(actorId, Long.parseLong(matcher.group(1)),
                    null, null, "ROLE_PT", "ADMIN_MEMBER_TO_PT", "AUTH-002");
        } catch (RuntimeException ignored) {
            // Security response must remain AUTH-002 even when audit persistence is unavailable.
        }
    }
}
