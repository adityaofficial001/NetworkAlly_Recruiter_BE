package com.networkally.recruiter.service;

import com.networkally.recruiter.dto.request.CandidateRequest;
import com.networkally.recruiter.dto.response.PageResponse;
import com.networkally.recruiter.enums.Availability;
import com.networkally.recruiter.enums.CandidateStatus;
import com.networkally.recruiter.enums.CandidateType;
import com.networkally.recruiter.enums.EngagementType;
import com.networkally.recruiter.exception.ResourceAlreadyExistsException;
import com.networkally.recruiter.exception.ResourceNotFoundException;
import com.networkally.recruiter.model.Candidate;
import com.networkally.recruiter.repository.CandidateApplicationRepository;
import com.networkally.recruiter.repository.CandidateRepository;
import com.networkally.recruiter.util.Csvs;
import com.networkally.recruiter.util.FileStorageService;
import com.networkally.recruiter.util.Text;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final CandidateApplicationRepository applicationRepository;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;

    public Candidate create(String ownerUserId, CandidateRequest request, MultipartFile photo, MultipartFile cv) throws IOException {
        String email = Text.email(request.getEmail());
        if (candidateRepository.existsByOwnerUserIdAndEmailIgnoreCase(ownerUserId, email)) {
            throw new ResourceAlreadyExistsException("A candidate with this email already exists");
        }
        Candidate candidate = Candidate.builder().ownerUserId(ownerUserId).email(email).build();
        apply(candidate, request);
        attachFiles(candidate, photo, cv);
        Candidate saved = candidateRepository.save(candidate);
        notificationService.push(ownerUserId, "Candidate " + saved.displayName() + " was added.");
        return saved;
    }

    public Candidate update(String ownerUserId, String id, CandidateRequest request, MultipartFile photo, MultipartFile cv) throws IOException {
        Candidate candidate = get(ownerUserId, id);
        String email = Text.email(request.getEmail());
        if (!email.equalsIgnoreCase(candidate.getEmail())
                && candidateRepository.existsByOwnerUserIdAndEmailIgnoreCase(ownerUserId, email)) {
            throw new ResourceAlreadyExistsException("A candidate with this email already exists");
        }
        candidate.setEmail(email);
        apply(candidate, request);
        attachFiles(candidate, photo, cv);
        return candidateRepository.save(candidate);
    }

    public Candidate get(String ownerUserId, String id) {
        return candidateRepository.findByIdAndOwnerUserId(id, ownerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));
    }

    public PageResponse<Candidate> list(
            String ownerUserId,
            String query,
            String technology,
            Double minExp,
            Double maxExp,
            LocalDate availableFrom,
            LocalDate availableTo,
            String availability,
            String location,
            String engagement,
            String status,
            int page,
            int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 10 : Math.min(size, 50);
        List<Candidate> matched = candidateRepository.findByOwnerUserIdOrderByUpdatedAtDesc(ownerUserId).stream()
                .filter(candidate -> matches(candidate, query, technology, minExp, maxExp,
                        availableFrom, availableTo, availability, location, engagement, status))
                .toList();
        int from = safePage * safeSize;
        List<Candidate> items = from >= matched.size()
                ? List.of()
                : new ArrayList<>(matched.subList(from, Math.min(from + safeSize, matched.size())));
        return PageResponse.<Candidate>builder()
                .items(items)
                .total(matched.size())
                .page(safePage)
                .size(safeSize)
                .build();
    }

    public String export(
            String ownerUserId,
            String query,
            String technology,
            Double minExp,
            Double maxExp,
            LocalDate availableFrom,
            LocalDate availableTo,
            String availability,
            String location,
            String engagement,
            String status) {
        List<Candidate> matched = candidateRepository.findByOwnerUserIdOrderByUpdatedAtDesc(ownerUserId).stream()
                .filter(candidate -> matches(candidate, query, technology, minExp, maxExp,
                        availableFrom, availableTo, availability, location, engagement, status))
                .toList();
        StringBuilder csv = new StringBuilder();
        csv.append("First Name,Last Name,Email,Mobile,Designation,Experience,Available,Status,Location,Partner Rate,Engagement Type,Technology,Updated On\n");
        for (Candidate candidate : matched) {
            csv.append(Csvs.cell(candidate.getFirstName())).append(',')
                    .append(Csvs.cell(candidate.getLastName())).append(',')
                    .append(Csvs.cell(candidate.getEmail())).append(',')
                    .append(Csvs.cell(candidate.getMobileNumber())).append(',')
                    .append(Csvs.cell(candidate.getDesignation())).append(',')
                    .append(candidate.getExperienceYears() == null ? "" : candidate.getExperienceYears()).append(',')
                    .append(Csvs.cell(label(candidate.getAvailability()))).append(',')
                    .append(Csvs.cell(label(candidate.getStatus()))).append(',')
                    .append(Csvs.cell(candidate.getLocation())).append(',')
                    .append(Csvs.cell(candidate.getTechnologyRate())).append(',')
                    .append(Csvs.cell(label(candidate.getEngagementType()))).append(',')
                    .append(Csvs.cell(candidate.getPrimaryTechnology())).append(',')
                    .append(candidate.getUpdatedAt() == null ? "" : candidate.getUpdatedAt().toString())
                    .append('\n');
        }
        return csv.toString();
    }

    public Candidate storePhoto(String ownerUserId, String id, MultipartFile photo) throws IOException {
        Candidate candidate = get(ownerUserId, id);
        candidate.setPhotoPath(fileStorageService.storePhoto(photo, "candidates/photos"));
        return candidateRepository.save(candidate);
    }

    public Candidate storeCv(String ownerUserId, String id, MultipartFile cv) throws IOException {
        Candidate candidate = get(ownerUserId, id);
        candidate.setCvPath(fileStorageService.storeDocument(cv, "candidates/cvs"));
        return candidateRepository.save(candidate);
    }

    public void delete(String ownerUserId, String id) {
        Candidate candidate = get(ownerUserId, id);
        applicationRepository.deleteByOwnerUserIdAndCandidateId(ownerUserId, id);
        candidateRepository.delete(candidate);
        notificationService.push(ownerUserId, "Candidate " + candidate.displayName() + " was deleted.");
    }

    private void apply(Candidate candidate, CandidateRequest request) {
        candidate.setFirstName(request.getFirstName().trim());
        candidate.setLastName(Text.blankToNull(request.getLastName()));
        candidate.setMobileNumber(request.getMobileNumber().trim());
        candidate.setDesignation(request.getDesignation().trim());
        candidate.setExperienceYears(request.getExperienceYears());
        candidate.setLocation(request.getLocation().trim());
        candidate.setPrimaryTechnology(request.getPrimaryTechnology().trim());
        candidate.setTechnologyRate(Text.blankToNull(request.getTechnologyRate()));
        candidate.setLinkedInUrl(Text.blankToNull(request.getLinkedInUrl()));
        candidate.setPancardNo(normalizePan(request.getPancardNo()));
        candidate.setHighestQualification(request.getHighestQualification().trim());
        boolean creating = candidate.getId() == null;
        if (request.getEngagementType() != null) {
            candidate.setEngagementType(request.getEngagementType());
        } else if (creating || candidate.getEngagementType() == null) {
            candidate.setEngagementType(EngagementType.ONSITE);
        }
        if (request.getAvailability() != null) {
            candidate.setAvailability(request.getAvailability());
        } else if (creating || candidate.getAvailability() == null) {
            candidate.setAvailability(Availability.YES);
        }
        if (request.getCandidateType() != null) {
            candidate.setCandidateType(request.getCandidateType());
        } else if (creating || candidate.getCandidateType() == null) {
            candidate.setCandidateType(CandidateType.PERMANENT);
        }
        candidate.setCurrentCompany(Text.blankToNull(request.getCurrentCompany()));
        candidate.setNoticePeriod(request.getNoticePeriod().trim());
        candidate.setCurrentCtc(Text.blankToNull(request.getCurrentCtc()));
        candidate.setExpectedCtc(Text.blankToNull(request.getExpectedCtc()));
        if (request.getStatus() != null) {
            candidate.setStatus(request.getStatus());
        } else if (creating || candidate.getStatus() == null) {
            candidate.setStatus(CandidateStatus.APPLIED);
        }
        if (Text.blankToNull(request.getAvailableFrom()) != null) {
            candidate.setAvailableFrom(parseDate(request.getAvailableFrom()));
        }
    }

    private boolean matches(
            Candidate candidate,
            String query,
            String technology,
            Double minExp,
            Double maxExp,
            LocalDate availableFrom,
            LocalDate availableTo,
            String availability,
            String location,
            String engagement,
            String status) {
        if (Text.blankToNull(status) != null && !"All".equalsIgnoreCase(status)
                && candidate.getStatus() != CandidateStatus.from(status)) {
            return false;
        }
        if (minExp != null && (candidate.getExperienceYears() == null || candidate.getExperienceYears() < minExp)) {
            return false;
        }
        if (maxExp != null && (candidate.getExperienceYears() == null || candidate.getExperienceYears() > maxExp)) {
            return false;
        }
        if (availableFrom != null && (candidate.getAvailableFrom() == null || candidate.getAvailableFrom().isBefore(availableFrom))) {
            return false;
        }
        if (availableTo != null && (candidate.getAvailableFrom() == null || candidate.getAvailableFrom().isAfter(availableTo))) {
            return false;
        }
        if (!contains(candidate.getNoticePeriod(), availability) && !contains(label(candidate.getAvailability()), availability)) {
            return false;
        }
        if (!contains(candidate.getLocation(), location)) {
            return false;
        }
        if (!contains(label(candidate.getEngagementType()), engagement)) {
            return false;
        }
        if (!contains(candidate.getPrimaryTechnology(), technology)) {
            return false;
        }
        String needle = Text.blankToNull(query);
        if (needle == null) {
            return true;
        }
        String haystack = String.join(" ",
                safe(candidate.displayName()),
                safe(candidate.getEmail()),
                safe(candidate.getDesignation()),
                safe(candidate.getPrimaryTechnology()),
                safe(candidate.getLocation())).toLowerCase(Locale.ROOT);
        return haystack.contains(needle.toLowerCase(Locale.ROOT));
    }

    private boolean contains(String value, String filter) {
        String expected = Text.blankToNull(filter);
        if (expected == null) {
            return true;
        }
        return value != null && value.toLowerCase(Locale.ROOT).contains(expected.toLowerCase(Locale.ROOT));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String label(Availability value) {
        return value == null ? "" : value.getLabel();
    }

    private String label(CandidateStatus value) {
        return value == null ? "" : value.getLabel();
    }

    private String label(EngagementType value) {
        return value == null ? "" : value.getLabel();
    }

    private void attachFiles(Candidate candidate, MultipartFile photo, MultipartFile cv) throws IOException {
        if (photo != null && !photo.isEmpty()) {
            candidate.setPhotoPath(fileStorageService.storePhoto(photo, "candidates/photos"));
        }
        if (cv != null && !cv.isEmpty()) {
            candidate.setCvPath(fileStorageService.storeDocument(cv, "candidates/cvs"));
        }
    }

    private String normalizePan(String raw) {
        String pan = Text.blankToNull(raw);
        if (pan == null) {
            return null;
        }
        pan = pan.toUpperCase(Locale.ROOT).replaceAll("\\s", "");
        if (!pan.matches("^[A-Z]{5}[0-9]{4}[A-Z]$")) {
            throw new IllegalArgumentException("Pancard number must look like ABCDE1234F");
        }
        return pan;
    }

    private LocalDate parseDate(String raw) {
        String value = Text.blankToNull(raw);
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("availableFrom must be a date in yyyy-MM-dd format");
        }
    }
}
