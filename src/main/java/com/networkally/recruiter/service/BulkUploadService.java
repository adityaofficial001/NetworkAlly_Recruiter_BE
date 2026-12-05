package com.networkally.recruiter.service;

import com.networkally.recruiter.model.BulkUpload;
import com.networkally.recruiter.repository.BulkUploadRepository;
import com.networkally.recruiter.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
@RequiredArgsConstructor
public class BulkUploadService {

    private static final int MAX_ENTRIES = 500;

    private final BulkUploadRepository bulkUploadRepository;
    private final FileStorageService fileStorageService;
    private final RecruiterProfileService profileService;
    private final NotificationService notificationService;

    public BulkUpload upload(String ownerUserId, MultipartFile file) throws IOException {
        Counts counts = count(file);
        String original = file.getOriginalFilename() == null ? "candidates.zip" : file.getOriginalFilename();
        String stored = fileStorageService.storeZip(file, "candidates/bulk");
        BulkUpload saved = bulkUploadRepository.save(BulkUpload.builder()
                .ownerUserId(ownerUserId)
                .fileName(original)
                .storedPath(stored)
                .totalCv(counts.total)
                .successCv(counts.success)
                .failedCv(counts.failed)
                .createdDate(LocalDate.now())
                .createdBy(profileService.displayName(ownerUserId))
                .build());
        notificationService.push(ownerUserId, "Bulk upload " + original + " was added.");
        return saved;
    }

    public List<BulkUpload> list(String ownerUserId, LocalDate from, LocalDate to) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new IllegalArgumentException("To Date cannot be earlier than From Date");
        }
        return bulkUploadRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerUserId).stream()
                .filter(row -> from == null || (row.getCreatedDate() != null && !row.getCreatedDate().isBefore(from)))
                .filter(row -> to == null || (row.getCreatedDate() != null && !row.getCreatedDate().isAfter(to)))
                .toList();
    }

    private Counts count(MultipartFile file) throws IOException {
        int total = 0;
        int success = 0;
        int failed = 0;
        try (ZipInputStream zip = new ZipInputStream(file.getInputStream())) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                String name = entry.getName() == null ? "" : entry.getName().toLowerCase(Locale.ROOT);
                if (name.contains("..")) {
                    throw new IllegalArgumentException("The ZIP file contains an invalid path");
                }
                total++;
                if (total > MAX_ENTRIES) {
                    throw new IllegalArgumentException("A bulk upload can contain at most 500 CVs");
                }
                if (name.endsWith(".pdf") || name.endsWith(".doc") || name.endsWith(".docx")) {
                    success++;
                } else {
                    failed++;
                }
            }
        }
        return new Counts(total, success, failed);
    }

    private record Counts(int total, int success, int failed) {
    }
}
