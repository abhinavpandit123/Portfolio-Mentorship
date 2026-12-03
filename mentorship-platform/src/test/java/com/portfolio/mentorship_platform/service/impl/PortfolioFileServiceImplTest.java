package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.PortfolioFileResponse;
import com.portfolio.mentorship_platform.entity.Portfolio;
import com.portfolio.mentorship_platform.entity.PortfolioFile;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.repository.PortfolioFileRepository;
import com.portfolio.mentorship_platform.repository.PortfolioProjectRepository;
import com.portfolio.mentorship_platform.repository.PortfolioRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import com.portfolio.mentorship_platform.service.PortfolioFileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortfolioFileServiceImplTest {

    @TempDir
    Path tempDir;

    @Mock
    private PortfolioFileRepository fileRepository;

    @Mock
    private PortfolioProjectRepository projectRepository;

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private UserRepository userRepository;

    private PortfolioFileServiceImpl fileService;
    private User owner;
    private Portfolio portfolio;

    @BeforeEach
    void setUp() {
        PortfolioAccessHelper accessHelper = new PortfolioAccessHelper(userRepository, portfolioRepository);
        fileService = new PortfolioFileServiceImpl(
                fileRepository,
                projectRepository,
                accessHelper,
                tempDir.toString(),
                1024L
        );

        owner = new User("Alice", "alice@example.com", "hashed-pw");
        ReflectionTestUtils.setField(owner, "id", 1L);

        portfolio = new Portfolio(owner, "Design Portfolio", "UI/UX", "Design");
        ReflectionTestUtils.setField(portfolio, "id", 10L);
    }

    @Test
    void uploadFile_validImage_storesFileAndMetadata() throws Exception {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(owner));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));
        when(fileRepository.save(any(PortfolioFile.class))).thenAnswer(inv -> {
            PortfolioFile saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 100L);
            return saved;
        });

        MockMultipartFile multipart = new MockMultipartFile(
                "file",
                "preview.png",
                "image/png",
                new byte[]{1, 2, 3, 4}
        );

        PortfolioFileResponse response = fileService.uploadFile("alice@example.com", 10L, null, multipart);

        assertEquals(100L, response.id());
        assertEquals("preview.png", response.originalFilename());
        assertEquals("IMAGE", response.fileCategory());
        assertEquals("/api/portfolios/10/files/100/download", response.downloadUrl());
        assertEquals(1L, Files.list(tempDir).count());
    }

    @Test
    void uploadFile_oversized_throwsBadRequest() {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(owner));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));

        MockMultipartFile oversized = new MockMultipartFile(
                "file",
                "big.pdf",
                "application/pdf",
                new byte[2048]
        );

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                fileService.uploadFile("alice@example.com", 10L, null, oversized)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void uploadFile_invalidExtension_throwsBadRequest() {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(owner));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));

        MockMultipartFile executable = new MockMultipartFile(
                "file",
                "script.exe",
                "application/octet-stream",
                new byte[]{1, 2, 3}
        );

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                fileService.uploadFile("alice@example.com", 10L, null, executable)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void downloadFile_existingFile_returnsResource() throws Exception {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(owner));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));
        when(fileRepository.save(any(PortfolioFile.class))).thenAnswer(inv -> {
            PortfolioFile saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 100L);
            return saved;
        });

        MockMultipartFile multipart = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "pdf-content".getBytes()
        );
        fileService.uploadFile("alice@example.com", 10L, null, multipart);

        PortfolioFile storedEntity = new PortfolioFile(
                portfolio,
                null,
                owner,
                "resume.pdf",
                Files.list(tempDir).findFirst().orElseThrow().getFileName().toString(),
                tempDir.toString(),
                "application/pdf",
                11L,
                com.portfolio.mentorship_platform.entity.FileCategory.DOCUMENT
        );
        ReflectionTestUtils.setField(storedEntity, "id", 100L);
        when(fileRepository.findByIdAndPortfolioId(100L, 10L)).thenReturn(Optional.of(storedEntity));

        PortfolioFileService.DownloadedFile downloaded =
                fileService.downloadFile("alice@example.com", 10L, 100L);

        assertEquals("resume.pdf", downloaded.originalFilename());
        assertTrue(downloaded.resource().exists());
    }
}

