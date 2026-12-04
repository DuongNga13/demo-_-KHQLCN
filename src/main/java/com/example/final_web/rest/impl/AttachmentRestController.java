package com.example.final_web.rest.impl;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.exception.BadRequestException;
import com.example.final_web.common.exception.ResourceNotFoundException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(APIConstants.API_PREFIX + "/attachments")
public class AttachmentRestController {

    private static final Path UPLOAD_DIR = Paths.get("data", "uploads").toAbsolutePath().normalize();

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Map<String, Object>>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Tệp tải lên bị rỗng.");
        }
        Files.createDirectories(UPLOAD_DIR);

        String originalName = file.getOriginalFilename() != null
                ? Paths.get(file.getOriginalFilename()).getFileName().toString()
                : "attachment";
        String id = UUID.randomUUID().toString();
        String storedName = id + "__" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path target = UPLOAD_DIR.resolve(storedName).normalize();
        file.transferTo(target);

        Map<String, Object> attachment = Map.of(
                "id", id,
                "name", originalName,
                "size", file.getSize(),
                "mimeType", file.getContentType() != null ? file.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE,
                "uploadedAt", Instant.now().toString()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Tải tệp minh chứng thành công", Map.of("attachment", attachment)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> download(@PathVariable String id) throws IOException {
        if (!Files.exists(UPLOAD_DIR)) {
            throw new ResourceNotFoundException("Không tìm thấy tệp minh chứng.");
        }
        Path found = Files.list(UPLOAD_DIR)
                .filter(p -> p.getFileName().toString().startsWith(id + "__"))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tệp minh chứng."));

        Resource resource = new UrlResource(found.toUri());
        String filename = found.getFileName().toString().substring(id.length() + 2);
        String contentType = Files.probeContentType(found);
        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }
}
