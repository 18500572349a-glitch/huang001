package com.example.demo001.api;

import java.util.List;

public record PageResponse<T>(
        List<T> records,
        long total,
        long currentPage,
        long totalPages
) {
}
