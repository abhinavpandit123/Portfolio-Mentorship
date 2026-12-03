package com.portfolio.mentorship_platform.controller;

import com.portfolio.mentorship_platform.dto.PortfolioFileResponse;
import com.portfolio.mentorship_platform.service.PortfolioFileService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/portfolios/{portfolioId}/files")
public class PortfolioFileController {

    private final PortfolioFileService portfolioFileService;

    public PortfolioFileController(PortfolioFileService portfolioFileService) {
        this.portfolioFileService = portfolioFileService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PortfolioFileResponse uploadFile(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @RequestParam(value = "projectId", required = false) Long projectId,
            @RequestParam("file") MultipartFile file) {
        return portfolioFileService.uploadFile(user.getUsername(), portfolioId, projectId, file);
    }

    @GetMapping
    public List<PortfolioFileResponse> getPortfolioFiles(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId) {
        return portfolioFileService.getPortfolioFiles(user.getUsername(), portfolioId);
    }

    @GetMapping("/{fileId}")
    public PortfolioFileResponse getFileMetadata(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @PathVariable Long fileId) {
        return portfolioFileService.getFileMetadata(user.getUsername(), portfolioId, fileId);
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @PathVariable Long fileId) {

        PortfolioFileService.DownloadedFile downloaded =
                portfolioFileService.downloadFile(user.getUsername(), portfolioId, fileId);

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(downloaded.originalFilename(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(downloaded.contentType()))
                .contentLength(downloaded.fileSize())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(downloaded.resource());
    }

    @DeleteMapping("/{fileId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFile(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @PathVariable Long fileId) {
        portfolioFileService.deleteFile(user.getUsername(), portfolioId, fileId);
    }
}

