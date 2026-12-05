package com.scrumify.scrumify.application.common.model;

import java.util.List;

public record PageSlice<T>(List<T> items, PaginationResult pagination) {
}
