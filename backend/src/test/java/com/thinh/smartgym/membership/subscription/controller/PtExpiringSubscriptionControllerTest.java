package com.thinh.smartgym.membership.subscription.controller;

import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.membership.subscription.dto.ExpiringSubscriptionResponse;
import com.thinh.smartgym.membership.subscription.dto.ExpiryLevel;
import com.thinh.smartgym.membership.subscription.service.ExpiringSubscriptionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
class PtExpiringSubscriptionControllerTest {
    @Autowired MockMvc mockMvc;
    @MockitoBean ExpiringSubscriptionService service;

    @Test
    void pt_ShouldReceiveOnlyServiceOwnedAssignmentResults() throws Exception {
        when(service.getForPt(any())).thenReturn(List.of(new ExpiringSubscriptionResponse(
                9L, 101L, "Assigned Member", "assigned@test.local", "Gói 30",
                LocalDate.of(2026, 7, 20), LocalDate.of(2026, 8, 15), 5, ExpiryLevel.URGENT)));
        mockMvc.perform(get("/api/v1/pt/subscriptions/expiring")
                        .with(authentication(AdminExpiringSubscriptionControllerTest.token(20L, RoleName.ROLE_PT))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].memberId").value(101));
    }

    @Test
    void memberAndGuest_ShouldNotCallPtApi() throws Exception {
        mockMvc.perform(get("/api/v1/pt/subscriptions/expiring")
                        .with(authentication(AdminExpiringSubscriptionControllerTest.token(2L, RoleName.ROLE_MEMBER))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/pt/subscriptions/expiring"))
                .andExpect(status().isUnauthorized());
    }
}
