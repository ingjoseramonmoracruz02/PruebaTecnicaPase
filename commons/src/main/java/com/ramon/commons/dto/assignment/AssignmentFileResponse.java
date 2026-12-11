package com.ramon.commons.dto.assignment;

import com.ramon.commons.enums.FileType;

import java.time.LocalDateTime;
import java.util.UUID;

public record AssignmentFileResponse(
        UUID id,
        FileType fileType,
        String originalName,
        String contentType,
        long sizeBytes,
        LocalDateTime uploadedAt
) {
}