package com.ramon.commons.dto.assignment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record AssignmentResponse(
        UUID id,
        UUID orderId,
        UUID driverId,
        LocalDateTime assignedAt,
        List<AssignmentFileResponse> files
) {
}