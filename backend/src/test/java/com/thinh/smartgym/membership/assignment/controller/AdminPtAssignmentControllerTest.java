package com.thinh.smartgym.membership.assignment.controller;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.membership.assignment.dto.CreatePtMemberAssignmentRequest;
import com.thinh.smartgym.membership.assignment.dto.PtMemberAssignmentResponse;
import com.thinh.smartgym.membership.assignment.service.PtMemberAssignmentService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminPtAssignmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PtMemberAssignmentService assignmentService;

    @Test
    void admin_ShouldAssignPtToMember() throws Exception {
        when(assignmentService.assign(any(), any(CreatePtMemberAssignmentRequest.class)))
                .thenReturn(response());

        mockMvc.perform(post("/api/v1/admin/pt-assignments")
                        .with(authentication(token(1L, RoleName.ROLE_ADMIN)))
                        .contentType("application/json")
                        .content("{\"ptUserId\":20,\"memberUserId\":101}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.ptUserId").value(20))
                .andExpect(jsonPath("$.data.memberUserId").value(101))
                .andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    void memberPtAndGuest_ShouldNotCallAdminAssignmentApi() throws Exception {
        mockMvc.perform(get("/api/v1/admin/pt-assignments")
                        .with(authentication(token(2L, RoleName.ROLE_MEMBER))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/pt-assignments")
                        .with(authentication(token(3L, RoleName.ROLE_PT))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/pt-assignments"))
                .andExpect(status().isUnauthorized());
    }

    private PtMemberAssignmentResponse response() {
        return new PtMemberAssignmentResponse(
                8L, 20L, "PT Local", "pt@test.local",
                101L, "Member Local", "member@test.local",
                true, Instant.parse("2026-08-10T01:00:00Z"));
    }

    private UsernamePasswordAuthenticationToken token(Long id, RoleName roleName) {
        User user = new User(roleName.name(), id + "@test.local", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        Role role = new Role(roleName);
        role.setId(id);
        user.attachUserRole(new UserRole(user, role));
        AuthenticatedUserPrincipal principal = AuthenticatedUserPrincipal.from(user);
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }
}
