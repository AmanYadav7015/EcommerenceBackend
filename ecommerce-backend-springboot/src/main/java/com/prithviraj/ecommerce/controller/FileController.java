package com.prithviraj.ecommerce.controller;

import com.prithviraj.ecommerce.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private static final String UPLOAD_DIR = "uploads";

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/upload")
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new BadRequestException("File is empty");

        Files.createDirectories(Path.of(UPLOAD_DIR));

        String ext = "";
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }

        String filename = UUID.randomUUID() + ext;
        Path target = Path.of(UPLOAD_DIR).resolve(filename);

        file.transferTo(target.toFile());

        return Map.of(
                "filename", filename,
                "path", target.toString()
        );
    }
}
