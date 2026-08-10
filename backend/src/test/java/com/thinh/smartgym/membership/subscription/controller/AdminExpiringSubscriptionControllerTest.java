package com.thinh.smartgym.membership.subscription.controller;

import com.thinh.smartgym.auth.entity.*;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.membership.subscription.dto.ExpiringSubscriptionResponse;
import com.thinh.smartgym.membership.subscription.dto.ExpiryLevel;
import com.thinh.smartgym.membership.subscription.service.ExpiringSubscriptionService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminExpiringSubscriptionControllerTest {
    @Autowired MockMvc mockMvc;
    @MockitoBean ExpiringSubscriptionService service;

    @Test
    void admin_ShouldReceiveExpiringMemberNameAndEmail() throws Exception {
        when(service.getForAdmin(any(), org.mockito.ArgumentMatchers.eq(30)))
                .thenReturn(List.of(response()));
        mockMvc.perform(get("/api/v1/admin/subscriptions/expiring")
                        .with(authentication(token(1L, RoleName.ROLE_ADMIN))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].daysRemaining").value(1))
                .andExpect(jsonPath("$.data[0].memberFullName").value("Member"))
                .andExpect(jsonPath("$.data[0].memberEmail").value("member@test.local"));
    }

    @Test
    void memberAndGuest_ShouldNotCallAdminExpiryApi() throws Exception {
        mockMvc.perform(get("/api/v1/admin/subscriptions/expiring")
                        .with(authentication(token(2L, RoleName.ROLE_MEMBER))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/subscriptions/expiring"))
                .andExpect(status().isUnauthorized());
    }

    private ExpiringSubscriptionResponse response() {
        return new ExpiringSubscriptionResponse(9L, 2L, "Member", "member@test.local", "Gói 30",
                LocalDate.of(2026, 7, 12), LocalDate.of(2026, 8, 11), 1, ExpiryLevel.URGENT);
    }

    static UsernamePasswordAuthenticationToken token(Long id, RoleName roleName) {
        User user = new User(roleName.name(), id + "@test.local", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        Role role = new Role(roleName);
        role.setId(id);
        user.attachUserRole(new UserRole(user, role));
        AuthenticatedUserPrincipal principal = AuthenticatedUserPrincipal.from(user);
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }
}
