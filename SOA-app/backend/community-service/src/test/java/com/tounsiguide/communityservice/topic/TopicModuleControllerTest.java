package com.tounsiguide.communityservice.topic;

import com.tounsiguide.communityservice.common.error.ConflictException;
import com.tounsiguide.communityservice.common.error.GlobalExceptionHandler;
import com.tounsiguide.communityservice.common.security.CurrentUserArgumentResolver;
import com.tounsiguide.communityservice.common.security.ForbiddenException;
import com.tounsiguide.communityservice.topic.dto.ModuleDtos.ModuleResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TopicModuleControllerTest {

    @Mock
    private TopicModuleService service;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new TopicModuleController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new CurrentUserArgumentResolver())
                .build();
    }

    private static ModuleResponse response(ModuleStatus status) {
        return new ModuleResponse(3L, "cafes", "Cafés", "Où boire un café", "☕", status, "Sarra", Instant.now(),
                null, null, null, 4);
    }

    @Test
    void theListIsPublic() throws Exception {
        when(service.approved()).thenReturn(List.of(response(ModuleStatus.APPROVED)));

        mvc.perform(get("/api/v1/modules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("cafes"))
                .andExpect(jsonPath("$[0].postCount").value(4));
    }

    @Test
    void theModulePageTellsTheServiceWhetherTheCallerIsAdmin() throws Exception {
        when(service.bySlug("cafes", true)).thenReturn(response(ModuleStatus.PROPOSED));

        mvc.perform(get("/api/v1/modules/cafes").header("X-User-Roles", "MEMBER,ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROPOSED"));
    }

    @Test
    void proposingNeedsALoginAndANameAndADescription() throws Exception {
        mvc.perform(post("/api/v1/modules").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Cafés\",\"description\":\"x\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/modules").header("X-User-Id", "u").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"ab\",\"description\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.name").exists())
                .andExpect(jsonPath("$.details.description").exists());
        verifyNoInteractions(service);
    }

    @Test
    void aProposalIsCreatedAndADuplicateIs409() throws Exception {
        when(service.propose(any(), any())).thenReturn(response(ModuleStatus.PROPOSED));
        mvc.perform(post("/api/v1/modules").header("X-User-Id", "u").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Cafés\",\"description\":\"Où boire un café\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PROPOSED"));

        when(service.propose(any(), any())).thenThrow(new ConflictException("Un module porte déjà ce nom"));
        mvc.perform(post("/api/v1/modules").header("X-User-Id", "u").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Cafés\",\"description\":\"Où boire un café\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void theQueueDefaultsToProposedAndAnUnknownStatusIs400() throws Exception {
        when(service.byStatus(any(), any(Integer.class), any(Integer.class), any())).thenReturn(null);
        mvc.perform(get("/api/v1/modules/queue").header("X-User-Id", "admin-1").header("X-User-Roles", "ADMIN"))
                .andExpect(status().isOk());
        verify(service).byStatus(org.mockito.ArgumentMatchers.eq(ModuleStatus.PROPOSED), org.mockito.ArgumentMatchers.eq(0),
                org.mockito.ArgumentMatchers.eq(20), any());

        mvc.perform(get("/api/v1/modules/queue").param("status", "MAYBE").header("X-User-Id", "admin-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteAnswers204ForAnAdmin() throws Exception {
        mvc.perform(delete("/api/v1/modules/5").header("X-User-Id", "admin-1").header("X-User-Roles", "MEMBER,ADMIN"))
                .andExpect(status().isNoContent());
        verify(service).delete(org.mockito.ArgumentMatchers.eq(5L), any());
    }

    @Test
    void deleteNeedsALoginIsForbiddenToMembersAndRefusedForAnApprovedModule() throws Exception {
        mvc.perform(delete("/api/v1/modules/5"))
                .andExpect(status().isUnauthorized());

        doThrow(new ForbiddenException("Action réservée aux administrateurs"))
                .when(service).delete(org.mockito.ArgumentMatchers.eq(5L), any());
        mvc.perform(delete("/api/v1/modules/5").header("X-User-Id", "u").header("X-User-Roles", "MEMBER"))
                .andExpect(status().isForbidden());

        doThrow(new ConflictException("Archivez le module avant de le supprimer définitivement"))
                .when(service).delete(org.mockito.ArgumentMatchers.eq(6L), any());
        mvc.perform(delete("/api/v1/modules/6").header("X-User-Id", "admin-1").header("X-User-Roles", "ADMIN"))
                .andExpect(status().isConflict());
    }

    @Test
    void anAdminCreatesEditsAndRestoresAModule() throws Exception {
        String body = "{\"name\":\"Cafés\",\"description\":\"Où boire un café\"}";
        when(service.create(any(), any())).thenReturn(response(ModuleStatus.APPROVED));
        mvc.perform(post("/api/v1/modules/admin").header("X-User-Id", "admin-1").header("X-User-Roles", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        when(service.update(org.mockito.ArgumentMatchers.eq(3L), any(), any())).thenReturn(response(ModuleStatus.APPROVED));
        mvc.perform(put("/api/v1/modules/3").header("X-User-Id", "admin-1").header("X-User-Roles", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mvc.perform(put("/api/v1/modules/3").header("X-User-Id", "admin-1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"a\",\"description\":\"\"}"))
                .andExpect(status().isBadRequest());

        when(service.restore(org.mockito.ArgumentMatchers.eq(3L), any())).thenReturn(response(ModuleStatus.APPROVED));
        mvc.perform(post("/api/v1/modules/3/restore").header("X-User-Id", "admin-1").header("X-User-Roles", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }
}
