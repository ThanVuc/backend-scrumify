package com.scrumify.scrumify.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.scrumify.scrumify.api.advice.GlobalExceptionHandler;
import com.scrumify.scrumify.application.dailynote.command.upsertdailynote.UpsertDailyNoteCommandHandler;
import com.scrumify.scrumify.application.dailynote.model.DailyNoteResult;
import com.scrumify.scrumify.application.dailynote.query.getdailynote.GetDailyNoteQueryHandler;
import com.scrumify.scrumify.domain.exception.DailyNoteForbiddenException;
import com.scrumify.scrumify.domain.exception.DailyNoteVersionConflictException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;

class DailyNoteControllerTests {

    private GetDailyNoteQueryHandler getDailyNoteQueryHandler;
    private UpsertDailyNoteCommandHandler upsertDailyNoteCommandHandler;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        getDailyNoteQueryHandler = mock(GetDailyNoteQueryHandler.class);
        upsertDailyNoteCommandHandler = mock(UpsertDailyNoteCommandHandler.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new DailyNoteController(
                        getDailyNoteQueryHandler,
                        upsertDailyNoteCommandHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void getAndSaveDailyNote_returnExpectedResponsesAndErrors() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID noteId = UUID.randomUUID();
        LocalDate noteDate = LocalDate.of(2026, 12, 12);
        Instant now = Instant.parse("2026-12-12T03:20:00Z");

        when(getDailyNoteQueryHandler.handle(argThat(q -> q != null && q.projectId().equals(projectId))))
                .thenReturn(DailyNoteResult.empty(projectId, noteDate));

        mockMvc.perform(get("/api/v1/projects/{projectId}/daily-notes/{noteDate}", projectId, "2026-12-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.projectId").value(projectId.toString()))
                .andExpect(jsonPath("$.noteDate").value("2026-12-12"))
                .andExpect(jsonPath("$.whatWeDid").value(""))
                .andExpect(jsonPath("$.whatsNext").value(""))
                .andExpect(jsonPath("$.version").value(0));

        when(upsertDailyNoteCommandHandler.handle(any())).thenReturn(new DailyNoteResult(
                noteId, projectId, noteDate, "Did X", "Next Y", 1L, now, now));

        mockMvc.perform(put("/api/v1/projects/{projectId}/daily-notes/{noteDate}", projectId, "2026-12-12")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"whatWeDid":"Did X","whatsNext":"Next Y","version":0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(noteId.toString()))
                .andExpect(jsonPath("$.version").value(1));

        verify(upsertDailyNoteCommandHandler).handle(argThat(cmd ->
                cmd.projectId().equals(projectId)
                        && cmd.noteDate().equals(noteDate)
                        && cmd.whatWeDid().equals("Did X")
                        && cmd.whatsNext().equals("Next Y")
                        && cmd.version() == 0L));

        // Invalid date format -> 400 VALIDATION_ERROR
        mockMvc.perform(get("/api/v1/projects/{projectId}/daily-notes/{noteDate}", projectId, "not-a-date"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        // Invalid body (negative version, missing whatsNext) -> 400 VALIDATION_ERROR
        mockMvc.perform(put("/api/v1/projects/{projectId}/daily-notes/{noteDate}", projectId, "2026-12-12")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"whatWeDid":"Did X","version":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        // 409 conflict
        doThrow(new DailyNoteVersionConflictException()).when(upsertDailyNoteCommandHandler).handle(any());
        mockMvc.perform(put("/api/v1/projects/{projectId}/daily-notes/{noteDate}", projectId, "2026-12-12")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"whatWeDid":"Did X","whatsNext":"Next Y","version":0}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("daily_note.note.version_conflict"));

        // 403 forbidden
        doThrow(new DailyNoteForbiddenException()).when(getDailyNoteQueryHandler).handle(any());
        mockMvc.perform(get("/api/v1/projects/{projectId}/daily-notes/{noteDate}", projectId, "2026-12-12"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("daily_note.access.forbidden"));

        // 404 project not found
        doThrow(new ProjectNotFoundException()).when(getDailyNoteQueryHandler).handle(any());
        mockMvc.perform(get("/api/v1/projects/{projectId}/daily-notes/{noteDate}", projectId, "2026-12-12"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("core.project.not_found"));
    }
}
