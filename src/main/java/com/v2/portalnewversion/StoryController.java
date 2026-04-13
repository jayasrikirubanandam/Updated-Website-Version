package com.v2.portalnewversion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stories")
public class StoryController {

    private final Path basePath;

    public StoryController(@Value("${portal.story.base-path:/Users/jayk/Documents}") String basePath) {
        this.basePath = Paths.get(basePath).toAbsolutePath().normalize();
    }

    @PostMapping("/check")
    public ResponseEntity<Map<String, Object>> checkStoryLocation(@RequestBody StoryLocationRequest request) {
        Optional<String> validationError = validateRequest(request);
        if (validationError.isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", validationError.get()));
        }

        Path storyPath;
        try {
            storyPath = resolveStoryPath(request);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
        boolean exists = Files.exists(storyPath);

        return ResponseEntity.ok(Map.of(
                "exists", exists,
                "path", storyPath.toString()));
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createStoryLocation(@RequestBody StoryLocationRequest request) {
        Optional<String> validationError = validateRequest(request);
        if (validationError.isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", validationError.get()));
        }

        Path storyPath;
        try {
            storyPath = resolveStoryPath(request);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
        if (Files.exists(storyPath)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Folder already exists", "path", storyPath.toString()));
        }

        try {
            Files.createDirectories(storyPath);
            return ResponseEntity.ok(Map.of(
                    "message", "Folder created successfully",
                    "path", storyPath.toString()));
        } catch (IOException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message", "Unable to create folder at the requested location",
                            "error", ex.getMessage()));
        }
    }

    private Optional<String> validateRequest(StoryLocationRequest request) {
        if (request == null) {
            return Optional.of("Request body is required");
        }

        if (isBlank(request.getStoryId()) || isBlank(request.getYear())
                || isBlank(request.getLob()) || isBlank(request.getFs())) {
            return Optional.of("Story ID, Year, LOB, and File System are required");
        }

        if (hasIllegalChars(request.getStoryId()) || hasIllegalChars(request.getYear())
                || hasIllegalChars(request.getLob()) || hasIllegalChars(request.getFs())) {
            return Optional.of("Input values contain invalid characters");
        }

        return Optional.empty();
    }

    private boolean isBlank(String value) {
        return !StringUtils.hasText(value);
    }

    private boolean hasIllegalChars(String value) {
        return value.contains("..") || value.contains("/") || value.contains("\\") || value.contains(":");
    }

    private Path resolveStoryPath(StoryLocationRequest request) {
        Path storyPath = basePath.resolve(Paths.get(
                request.getYear().trim(),
                request.getLob().trim(),
                request.getFs().trim(),
                request.getStoryId().trim())).normalize();

        if (!storyPath.startsWith(basePath)) {
            throw new IllegalArgumentException("Resolved path escapes the configured base directory");
        }

        return storyPath;
    }

    public static class StoryLocationRequest {
        private String storyId;
        private String year;
        private String lob;
        private String fs;

        public String getStoryId() {
            return storyId;
        }

        public void setStoryId(String storyId) {
            this.storyId = storyId;
        }

        public String getYear() {
            return year;
        }

        public void setYear(String year) {
            this.year = year;
        }

        public String getLob() {
            return lob;
        }

        public void setLob(String lob) {
            this.lob = lob;
        }

        public String getFs() {
            return fs;
        }

        public void setFs(String fs) {
            this.fs = fs;
        }
    }
}
