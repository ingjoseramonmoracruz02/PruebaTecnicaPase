package com.ramon.ordenes.services;

import com.ramon.commons.dto.assignment.AssignmentFileResponse;
import com.ramon.commons.dto.assignment.AssignmentRequest;
import com.ramon.commons.dto.assignment.AssignmentResponse;
import com.ramon.commons.enums.FileType;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface AssignmentService {

    AssignmentResponse asignar(UUID orderId, AssignmentRequest request);

    AssignmentResponse obtenerPorOrden(UUID orderId);

    AssignmentFileResponse agregarArchivo(UUID orderId, MultipartFile archivo, FileType tipo);
}