package com.thinh.smartgym.notification.controller;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.notification.dto.NotificationResponse;
import com.thinh.smartgym.notification.dto.ReadAllResponse;
import com.thinh.smartgym.notification.dto.UnreadCountResponse;
import com.thinh.smartgym.notification.service.NotificationService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NotificationControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private NotificationService notificationService;

    @Test
    void listAndUnreadCountReturnStandardContracts() throws Exception {
        AuthenticatedUserPrincipal principal = principal();
        NotificationResponse notification = new NotificationResponse(9L, "SUBSCRIPTION_APPROVED",
                "Gói tập được duyệt", "Nội dung", "/member/subscription", false, null,
                Instant.parse("2026-08-22T10:00:00Z"));
        when(notificationService.list(principal, 0, 20, false))
                .thenReturn(new PageResponse<>(List.of(notification), 1, 1, 0, 20));
        when(notificationService.unreadCount(principal)).thenReturn(new UnreadCountResponse(1));

        mockMvc.perform(get("/api/v1/notifications")
                        .with(authentication(token(principal))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].id").value(9))
                .andExpect(jsonPath("$.data.content[0].isRead").value(false))
                .andExpect(jsonPath("$.data.pageSize").value(20));

        mockMvc.perform(get("/api/v1/notifications/unread-count")
                        .with(authentication(token(principal))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(1));
    }

    @Test
    void markOperationsAndOpenApiAreAvailable() throws Exception {
        AuthenticatedUserPrincipal principal = principal();
        when(notificationService.markRead(principal, 9L)).thenReturn(
                new NotificationResponse(9L, "SUBSCRIPTION_APPROVED", "Title", "Message", null,
                        true, Instant.parse("2026-08-23T03:00:00Z"), Instant.parse("2026-08-22T10:00:00Z")));
        when(notificationService.markAllRead(principal)).thenReturn(new ReadAllResponse(2));

        mockMvc.perform(patch("/api/v1/notifications/9/read")
                        .with(authentication(token(principal))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isRead").value(true));
        mockMvc.perform(patch("/api/v1/notifications/read-all")
                        .with(authentication(token(principal))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updatedCount").value(2));
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/notifications'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/notifications/unread-count'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/notifications/{id}/read'].patch").exists())
                .andExpect(jsonPath("$.paths['/api/v1/notifications/read-all'].patch").exists());
    }

    @Test
    void missingTokenReturnsAcc005() throws Exception {
        mockMvc.perform(get("/api/v1/notifications"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));
    }

    private UsernamePasswordAuthenticationToken token(AuthenticatedUserPrincipal principal) {
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    private AuthenticatedUserPrincipal principal() {
        User user = new User("Notification Member", "notification-controller@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(101L);
        Role role = new Role(RoleName.ROLE_MEMBER);
        role.setId(2L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
