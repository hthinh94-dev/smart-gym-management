package com.thinh.smartgym.admin.statistics.controller;

import com.thinh.smartgym.admin.statistics.dto.AdminStatisticsResponse;
import com.thinh.smartgym.admin.statistics.service.AdminStatisticsService;
import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

@SpringBootTest
@AutoConfigureMockMvc
class AdminStatisticsControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private AdminStatisticsService statisticsService;

    @Test
    void returnsSummaryEnvelope() throws Exception {
        AuthenticatedUserPrincipal principal = adminPrincipal();
        when(statisticsService.getSummary(principal)).thenReturn(new AdminStatisticsResponse(
                52, 38, 48, new BigDecimal("58400000.00"), Instant.parse("2026-08-25T09:00:00Z")));

        mockMvc.perform(get("/api/v1/admin/statistics/summary")
                        .with(authentication(new UsernamePasswordAuthenticationToken(
                                principal, null, principal.getAuthorities()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalMembers").value(52))
                .andExpect(jsonPath("$.data.activeSubscriptions").value(38))
                .andExpect(jsonPath("$.data.totalExercises").value(48))
                .andExpect(jsonPath("$.data.totalConfirmedSubscriptionValue").value(58400000.00))
                .andExpect(jsonPath("$.data.generatedAt").value("2026-08-25T09:00:00Z"));
    }

    @Test
    void missingTokenReturnsAcc005() throws Exception {
        mockMvc.perform(get("/api/v1/admin/statistics/summary"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));
    }

    @Test
    void openApiPublishesSummaryWithBearerAuth() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/admin/statistics/summary'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/admin/statistics/summary'].get.responses['200']").exists());
    }

    private AuthenticatedUserPrincipal adminPrincipal() {
        User user = new User("Local Admin", "admin@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(1L);
        Role role = new Role(RoleName.ROLE_ADMIN);
        role.setId(1L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
