package com.ramon.ordenes.services;

import com.ramon.commons.enums.FileType;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface FileStorageService {

    String guardar(MultipartFile archivo, FileType tipo, UUID asignacionId);
}