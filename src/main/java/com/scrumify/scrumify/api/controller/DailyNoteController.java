package com.scrumify.scrumify.api.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scrumify.scrumify.api.dto.request.dailynote.UpsertDailyNoteRequest;
import com.scrumify.scrumify.api.dto.response.dailynote.DailyNoteResponse;
import com.scrumify.scrumify.api.mapper.DailyNoteMapper;
import com.scrumify.scrumify.application.dailynote.command.upsertdailynote.UpsertDailyNoteCommandHandler;
import com.scrumify.scrumify.application.dailynote.query.getdailynote.GetDailyNoteQueryHandler;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/daily-notes")
public class DailyNoteController {
    private final GetDailyNoteQueryHandler getDailyNoteQueryHandler;
    private final UpsertDailyNoteCommandHandler upsertDailyNoteCommandHandler;

    public DailyNoteController(
            GetDailyNoteQueryHandler getDailyNoteQueryHandler,
            UpsertDailyNoteCommandHandler upsertDailyNoteCommandHandler) {
        this.getDailyNoteQueryHandler = getDailyNoteQueryHandler;
        this.upsertDailyNoteCommandHandler = upsertDailyNoteCommandHandler;
    }

    @GetMapping("/{noteDate}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public DailyNoteResponse getByDate(
            @PathVariable UUID projectId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate noteDate) {
        var result = getDailyNoteQueryHandler.handle(DailyNoteMapper.toGetQuery(projectId, noteDate));
        return DailyNoteMapper.toResponse(result);
    }

    @PutMapping("/{noteDate}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public DailyNoteResponse save(
            @PathVariable UUID projectId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate noteDate,
            @Valid @RequestBody UpsertDailyNoteRequest request) {
        var result = upsertDailyNoteCommandHandler.handle(
                DailyNoteMapper.toUpsertCommand(projectId, noteDate, request));
        return DailyNoteMapper.toResponse(result);
    }
}
