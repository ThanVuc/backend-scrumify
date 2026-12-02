package com.scrumify.scrumify.api.dto.response.comment;

import java.util.List;

public record CommentListResponse(List<CommentResponse> items) {
}
