package com.tounsiguide.communityservice.notification;

import com.tounsiguide.communityservice.common.PageResponse;
import com.tounsiguide.communityservice.common.error.GlobalExceptionHandler;
import com.tounsiguide.communityservice.common.security.CurrentUserArgumentResolver;
import com.tounsiguide.communityservice.notification.dto.NotificationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    @Mock
    private NotificationService service;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new NotificationController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new CurrentUserArgumentResolver())
                .build();
    }

    @Test
    void anonymousCallersGet401() throws Exception {
        mvc.perform(get("/api/v1/notifications")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/notifications/unread-count")).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void theListAndTheUnreadCountAreTheCallers() throws Exception {
        NotificationResponse item = new NotificationResponse(1L, NotificationType.PRECISION_REQUEST, "author-1", "Sarra",
                12L, 20L, "Sarra vous demande une précision.", false, Instant.parse("2026-11-22T10:00:00Z"));
        when(service.list(any(), eq(0), eq(20))).thenReturn(new PageResponse<>(List.of(item), 0, 20, 1, 1));
        when(service.unreadCount(any())).thenReturn(1L);

        mvc.perform(get("/api/v1/notifications").header("X-User-Id", "member-2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].type").value("PRECISION_REQUEST"))
                .andExpect(jsonPath("$.content[0].commentId").value(20));
        mvc.perform(get("/api/v1/notifications/unread-count").header("X-User-Id", "member-2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unread").value(1));
    }

    @Test
    void readAllAnswersTheNumberUpdated() throws Exception {
        when(service.markAllRead(any())).thenReturn(2);

        mvc.perform(post("/api/v1/notifications/read-all").header("X-User-Id", "member-2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updated").value(2));
    }
}
