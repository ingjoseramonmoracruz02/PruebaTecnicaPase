package com.ramon.ordenes.mapper;

import com.ramon.commons.dto.assignment.AssignmentFileResponse;
import com.ramon.commons.dto.assignment.AssignmentResponse;
import com.ramon.ordenes.entities.AssignmentFile;
import com.ramon.ordenes.entities.OrderAssignment;
import org.springframework.stereotype.Component;

@Component
public class AssignmentMapper {

    public AssignmentResponse entidadAResponse(OrderAssignment entidad) {
        return entidad == null
                ? null
                : new AssignmentResponse(
                entidad.getId(),
                entidad.getOrder().getId(),
                entidad.getDriverId(),
                entidad.getAssignedAt(),
                entidad.getFiles().stream()
                        .map(this::archivoAResponse)
                        .toList());
    }

    public AssignmentFileResponse archivoAResponse(AssignmentFile archivo) {
        return archivo == null
                ? null
                : new AssignmentFileResponse(
                archivo.getId(),
                archivo.getFileType(),
                archivo.getOriginalName(),
                archivo.getContentType(),
                archivo.getSizeBytes(),
                archivo.getUploadedAt());
    }
}