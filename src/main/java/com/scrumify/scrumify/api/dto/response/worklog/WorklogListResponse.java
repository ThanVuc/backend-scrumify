package com.scrumify.scrumify.api.dto.response.worklog;

import java.util.List;

public record WorklogListResponse(List<WorklogResponse> items) {
}
