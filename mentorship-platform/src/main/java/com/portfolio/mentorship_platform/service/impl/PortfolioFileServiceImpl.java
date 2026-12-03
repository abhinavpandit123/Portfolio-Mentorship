package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.PortfolioFileResponse;
import com.portfolio.mentorship_platform.entity.FileCategory;
import com.portfolio.mentorship_platform.entity.Portfolio;
import com.portfolio.mentorship_platform.entity.PortfolioFile;
import com.portfolio.mentorship_platform.entity.PortfolioProject;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.mapper.PortfolioFileMapper;
import com.portfolio.mentorship_platform.repository.PortfolioFileRepository;
import com.portfolio.mentorship_platform.repository.PortfolioProjectRepository;
import com.portfolio.mentorship_platform.service.PortfolioFileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class PortfolioFileServiceImpl implements PortfolioFileService {

    private static final Map<String, FileCategory> ALLOWED_EXTENSIONS = Map.of(
            "jpg", FileCategory.IMAGE,
            "jpeg", FileCategory.IMAGE,
            "png", FileCategory.IMAGE,
            "webp", FileCategory.IMAGE,
            "gif", FileCategory.IMAGE,
            "pdf", FileCategory.DOCUMENT,
            "doc", FileCategory.DOCUMENT,
            "docx", FileCategory.DOCUMENT,
            "txt", FileCategory.DOCUMENT
    );

    private static final Map<String, Set<String>> ALLOWED_MIME_TYPES = Map.of(
            "jpg", Set.of("image/jpeg"),
            "jpeg", Set.of("image/jpeg"),
            "png", Set.of("image/png"),
            "webp", Set.of("image/webp"),
            "gif", Set.of("image/gif"),
            "pdf", Set.of("application/pdf"),
            "doc", Set.of("application/msword"),
            "docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            "txt", Set.of("text/plain")
    );

    private final PortfolioFileRepository fileRepository;
    private final PortfolioProjectRepository projectRepository;
    private final PortfolioAccessHelper accessHelper;
    private final Path uploadRoot;
    private final long maxFileSizeBytes;

    public PortfolioFileServiceImpl(
            PortfolioFileRepository fileRepository,
            PortfolioProjectRepository projectRepository,
            PortfolioAccessHelper accessHelper,
            @Value("${app.storage.upload-dir:uploads}") String uploadDir,
            @Value("${app.storage.max-file-size-bytes:10485760}") long maxFileSizeBytes) {
        this.fileRepository = fileRepository;
        this.projectRepository = projectRepository;
        this.accessHelper = accessHelper;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    @Override
    @Transactional
    public PortfolioFileResponse uploadFile(
            String email,
            Long portfolioId,
            Long projectId,
            MultipartFile file) {

        Portfolio portfolio = accessHelper.findOwnedPortfolio(email, portfolioId);
        User user = portfolio.getUser();

        PortfolioProject project = null;
        if (projectId != null) {
            project = projectRepository.findByIdAndPortfolioId(projectId, portfolioId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Project not found in this portfolio"
                    ));
        }

        ValidatedFile validated = validateFile(file);
        String storedFilename = UUID.randomUUID() + "." + validated.extension();
        Path targetPath = resolveSafePath(storedFilename);

        try {
            Files.createDirectories(uploadRoot);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to store file"
            );
        }

        PortfolioFile entity = new PortfolioFile(
                portfolio,
                project,
                user,
                validated.originalFilename(),
                storedFilename,
                targetPath.toString(),
                validated.contentType(),
                file.getSize(),
                validated.category()
        );

        PortfolioFile saved = fileRepository.save(entity);
        return PortfolioFileMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PortfolioFileResponse> getPortfolioFiles(String email, Long portfolioId) {
        accessHelper.findUserByEmail(email);
        accessHelper.findPortfolioById(portfolioId);

        return fileRepository.findAllByPortfolioIdOrderByUploadedAtDesc(portfolioId)
                .stream()
                .map(PortfolioFileMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PortfolioFileResponse getFileMetadata(String email, Long portfolioId, Long fileId) {
        accessHelper.findUserByEmail(email);
        PortfolioFile file = findFileInPortfolio(portfolioId, fileId);
        return PortfolioFileMapper.toResponse(file);
    }

    @Override
    @Transactional(readOnly = true)
    public DownloadedFile downloadFile(String email, Long portfolioId, Long fileId) {
        accessHelper.findUserByEmail(email);
        PortfolioFile file = findFileInPortfolio(portfolioId, fileId);

        Path path = resolveSafePath(file.getStoredFilename());
        if (!Files.exists(path) || !Files.isReadable(path)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Stored file not found"
            );
        }

        try {
            Resource resource = new UrlResource(path.toUri());
            return new DownloadedFile(
                    resource,
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getFileSize()
            );
        } catch (MalformedURLException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not read file"
            );
        }
    }

    @Override
    @Transactional
    public void deleteFile(String email, Long portfolioId, Long fileId) {
        accessHelper.findOwnedPortfolio(email, portfolioId);
        PortfolioFile file = findFileInPortfolio(portfolioId, fileId);

        fileRepository.delete(file);
        deletePhysicalFiles(List.of(file));
    }

    @Override
    public void deletePhysicalFiles(List<PortfolioFile> files) {
        for (PortfolioFile file : files) {
            try {
                Path path = resolveSafePath(file.getStoredFilename());
                Files.deleteIfExists(path);
            } catch (IOException | ResponseStatusException ignored) {
                // Best-effort cleanup so DB transaction does not leave orphaned state
            }
        }
    }

    private PortfolioFile findFileInPortfolio(Long portfolioId, Long fileId) {
        return fileRepository.findByIdAndPortfolioId(fileId, portfolioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "File not found in this portfolio"
                ));
    }

    private ValidatedFile validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File must not be empty"
            );
        }

        if (file.getSize() > maxFileSizeBytes) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File size exceeds maximum limit of " + maxFileSizeBytes + " bytes"
            );
        }

        String rawFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(rawFilename)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Original filename is required"
            );
        }

        String cleanFilename = Paths.get(rawFilename).getFileName().toString();
        String extension = extractExtension(cleanFilename);
        FileCategory category = ALLOWED_EXTENSIONS.get(extension);

        if (category == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported file extension: ." + extension
            );
        }

        String contentType = file.getContentType() != null
                ? file.getContentType().toLowerCase(Locale.ROOT)
                : "";

        Set<String> allowedMimes = ALLOWED_MIME_TYPES.get(extension);
        if (allowedMimes == null || !allowedMimes.contains(contentType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid content type '" + contentType + "' for ." + extension + " file"
            );
        }

        return new ValidatedFile(cleanFilename, extension, contentType, category);
    }

    private String extractExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File must have a valid extension"
            );
        }
        return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private Path resolveSafePath(String storedFilename) {
        Path resolved = uploadRoot.resolve(storedFilename).normalize();
        if (!resolved.startsWith(uploadRoot)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid file path"
            );
        }
        return resolved;
    }

    private record ValidatedFile(
            String originalFilename,
            String extension,
            String contentType,
            FileCategory category
    ) {
    }
}

