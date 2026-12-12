package com.scrumify.scrumify.api.dto.response.pbi;

import java.util.List;

import com.scrumify.scrumify.api.dto.response.comment.CommentResponse;

public record PbiDetailResponse(
        PbiResponse pbi,
        List<TaskResponse> tasks,
        List<CommentResponse> comments,
        List<PbiLinkItemResponse> linkedPbis) {
}
