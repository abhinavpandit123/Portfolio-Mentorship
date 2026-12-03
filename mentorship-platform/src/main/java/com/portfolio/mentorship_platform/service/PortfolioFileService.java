package com.portfolio.mentorship_platform.service;

import com.portfolio.mentorship_platform.dto.PortfolioFileResponse;
import com.portfolio.mentorship_platform.entity.PortfolioFile;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PortfolioFileService {

    record DownloadedFile(
            Resource resource,
            String originalFilename,
            String contentType,
            long fileSize
    ) {
    }

    PortfolioFileResponse uploadFile(String email, Long portfolioId, Long projectId, MultipartFile file);

    List<PortfolioFileResponse> getPortfolioFiles(String email, Long portfolioId);

    PortfolioFileResponse getFileMetadata(String email, Long portfolioId, Long fileId);

    DownloadedFile downloadFile(String email, Long portfolioId, Long fileId);

    void deleteFile(String email, Long portfolioId, Long fileId);

    void deletePhysicalFiles(List<PortfolioFile> files);
}

