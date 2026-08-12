package com.thinh.smartgym.membership.subscription.controller;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.membership.subscription.dto.*;
import com.thinh.smartgym.membership.subscription.entity.RenewalRequestStatus;
import com.thinh.smartgym.membership.subscription.service.SubscriptionApprovalService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminSubscriptionControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private SubscriptionApprovalService approvalService;

    @Test
    void listPending_ShouldReturnRequestTypeAndPageEnvelope() throws Exception {
        when(approvalService.listPending(any(AuthenticatedUserPrincipal.class), eq(SubscriptionRequestType.NEW_SUBSCRIPTION), eq(0), eq(20)))
                .thenReturn(new com.thinh.smartgym.common.response.PageResponse<>(java.util.List.of(), 0, 0, 0, 20));

        mockMvc.perform(get("/api/v1/admin/subscriptions")
                        .param("requestType", "NEW_SUBSCRIPTION")
                        .with(authentication(TestPrincipals.adminAuthentication())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.currentPage").value(0));
    }

    @Test
    void approve_ShouldReturnApprovalResponse() throws Exception {
        when(approvalService.approve(any(), eq(55L), any(ApproveSubscriptionRequest.class)))
                .thenReturn(new ApprovalResponse(55L, 101L, 2L, "Gói 90 ngày", "ACTIVE",
                        SubscriptionRequestType.NEW_SUBSCRIPTION, null, null,
                        java.time.LocalDate.of(2026, 8, 9), java.time.LocalDate.of(2026, 11, 7),
                        null, null, "admin@smartgym.test", java.time.Instant.parse("2026-08-09T04:00:00Z")));

        mockMvc.perform(post("/api/v1/admin/subscriptions/55/approve")
                        .with(authentication(TestPrincipals.adminAuthentication()))
                        .contentType("application/json")
                        .content("{\"requestType\":\"NEW_SUBSCRIPTION\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.requestType").value("NEW_SUBSCRIPTION"));
    }

    @Test
    void memberCallingAdminEndpoint_ShouldBeForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/admin/subscriptions")
                        .with(authentication(TestPrincipals.memberAuthentication())))
                .andExpect(status().isForbidden());
    }

    @Test
    void cancelRenewal_ShouldReturnCancelledResponse() throws Exception {
        when(approvalService.cancelRenewal(any(AuthenticatedUserPrincipal.class), eq(88L)))
                .thenReturn(new CancelRenewalRequestResponse(88L, RenewalRequestStatus.CANCELLED, 48L,
                        "admin@smartgym.test", java.time.Instant.parse("2026-08-09T04:00:00Z")));

        mockMvc.perform(post("/api/v1/admin/renewal-requests/88/cancel")
                        .with(authentication(TestPrincipals.adminAuthentication())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.data.renewalRequestId").value(88));
    }

    private static final class TestPrincipals {
        private static UsernamePasswordAuthenticationToken adminAuthentication() {
            return authentication(principal(RoleName.ROLE_ADMIN, 202L));
        }
        private static UsernamePasswordAuthenticationToken memberAuthentication() {
            return authentication(principal(RoleName.ROLE_MEMBER, 101L));
        }
        private static UsernamePasswordAuthenticationToken authentication(AuthenticatedUserPrincipal principal) {
            return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        }
        private static AuthenticatedUserPrincipal principal(RoleName roleName, Long id) {
            User user = new User(roleName.name(), roleName.name().toLowerCase() + "@smartgym.test", "hash", AccountStatus.ACTIVE);
            user.setId(id);
            Role role = new Role(roleName);
            role.setId(roleName == RoleName.ROLE_ADMIN ? 1L : 2L);
            user.attachUserRole(new UserRole(user, role));
            return AuthenticatedUserPrincipal.from(user);
        }
    }
}
