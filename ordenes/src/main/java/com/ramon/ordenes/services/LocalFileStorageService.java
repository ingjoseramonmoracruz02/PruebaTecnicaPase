package com.ramon.ordenes.services;

import com.ramon.commons.enums.FileType;
import com.ramon.commons.exceptions.DatoInvalidoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Slf4j
public class LocalFileStorageService implements FileStorageService {

    // Firmas binarias (magic bytes): validan el contenido real, no solo la extensión
    private static final byte[] PDF = {0x25, 0x50, 0x44, 0x46};                       // %PDF
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47};                // .PNG
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};        // JPEG

    private final Path baseDir;

    public LocalFileStorageService(@Value("${app.storage.path:uploads}") String storagePath) {
        this.baseDir = Paths.get(storagePath).toAbsolutePath().normalize();
    }

    @Override
    public String guardar(MultipartFile archivo, FileType tipo, UUID asignacionId) {
        if (archivo == null || archivo.isEmpty()) {
            throw new DatoInvalidoException("El archivo es requerido y no puede estar vacío");
        }

        String extension = validarYObtenerExtension(archivo, tipo);

        try {
            Path carpeta = baseDir.resolve(asignacionId.toString());
            Files.createDirectories(carpeta);
            Path destino = carpeta.resolve(UUID.randomUUID() + extension);
            try (InputStream in = archivo.getInputStream()) {
                Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("Archivo guardado en {}", destino);
            return destino.toString();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el archivo", e);
        }
    }

    private String validarYObtenerExtension(MultipartFile archivo, FileType tipo) {
        byte[] cabecera = leerCabecera(archivo);

        if (tipo == FileType.PDF) {
            if (!empiezaCon(cabecera, PDF)) {
                throw new DatoInvalidoException("El archivo no es un PDF válido");
            }
            return ".pdf";
        }

        if (empiezaCon(cabecera, PNG)) {
            return ".png";
        }
        if (empiezaCon(cabecera, JPG)) {
            return ".jpg";
        }
        throw new DatoInvalidoException("La imagen debe ser PNG o JPG");
    }

    private byte[] leerCabecera(MultipartFile archivo) {
        try (InputStream in = archivo.getInputStream()) {
            return in.readNBytes(8);
        } catch (IOException e) {
            throw new DatoInvalidoException("No se pudo leer el archivo");
        }
    }

    private boolean empiezaCon(byte[] datos, byte[] firma) {
        if (datos.length < firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if (datos[i] != firma[i]) {
                return false;
            }
        }
        return true;
    }
}