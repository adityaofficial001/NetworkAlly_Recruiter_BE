package com.networkally.recruiter.service;

import com.networkally.recruiter.dto.request.ApplicationRequest;
import com.networkally.recruiter.enums.ApplicantStatus;
import com.networkally.recruiter.exception.ResourceAlreadyExistsException;
import com.networkally.recruiter.model.Candidate;
import com.networkally.recruiter.model.CandidateApplication;
import com.networkally.recruiter.model.RecruiterJob;
import com.networkally.recruiter.repository.CandidateApplicationRepository;
import com.networkally.recruiter.util.Csvs;
import com.networkally.recruiter.util.Text;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final CandidateApplicationRepository applicationRepository;
    private final CandidateService candidateService;
    private final JobService jobService;

    public CandidateApplication create(String ownerUserId, ApplicationRequest request) {
        Candidate candidate = candidateService.get(ownerUserId, request.getCandidateId());
        RecruiterJob job = jobService.get(ownerUserId, request.getJobId());
        boolean duplicate = applicationRepository.findByOwnerUserIdOrderByUpdatedAtDesc(ownerUserId).stream()
                .anyMatch(row -> candidate.getId().equals(row.getCandidateId()) && job.getId().equals(row.getJobId()));
        if (duplicate) {
            throw new ResourceAlreadyExistsException("This candidate is already applied to that job");
        }
        ApplicantStatus status = request.getStatus();
        String remark = Text.blankToNull(request.getRemark());
        return applicationRepository.save(CandidateApplication.builder()
                .ownerUserId(ownerUserId)
                .candidateId(candidate.getId())
                .jobId(job.getId())
                .name(candidate.displayName())
                .jobTitle(job.getJobTitle())
                .technology(candidate.getPrimaryTechnology())
                .client(job.getClient())
                .status(status)
                .remark(remark == null ? status.getLabel() : remark)
                .build());
    }

    public List<CandidateApplication> report(
            String ownerUserId,
            String query,
            String technology,
            String status,
            LocalDate from,
            LocalDate to) {
        return applicationRepository.findByOwnerUserIdOrderByUpdatedAtDesc(ownerUserId).stream()
                .filter(row -> matches(row, query, technology, status, from, to))
                .toList();
    }

    public String export(String ownerUserId, String query, String technology, String status, LocalDate from, LocalDate to) {
        StringBuilder csv = new StringBuilder();
        csv.append("Candidate Name,Job Title,Technology,Client,Status,Updated Date,Remark\n");
        for (CandidateApplication row : report(ownerUserId, query, technology, status, from, to)) {
            csv.append(Csvs.cell(row.getName())).append(',')
                    .append(Csvs.cell(row.getJobTitle())).append(',')
                    .append(Csvs.cell(row.getTechnology())).append(',')
                    .append(Csvs.cell(row.getClient())).append(',')
                    .append(Csvs.cell(row.getStatus() == null ? "" : row.getStatus().getLabel())).append(',')
                    .append(row.getUpdatedAt() == null ? "" : row.getUpdatedAt().toString()).append(',')
                    .append(Csvs.cell(row.getRemark()))
                    .append('\n');
        }
        return csv.toString();
    }

    private boolean matches(CandidateApplication row, String query, String technology, String status, LocalDate from, LocalDate to) {
        ApplicantStatus expected = ApplicantStatus.from(status);
        if (expected != null && row.getStatus() != expected) {
            return false;
        }
        if (!contains(row.getTechnology(), technology)) {
            return false;
        }
        LocalDate updated = row.getUpdatedAt() == null ? null : row.getUpdatedAt().atZone(java.time.ZoneOffset.UTC).toLocalDate();
        if (from != null && (updated == null || updated.isBefore(from))) {
            return false;
        }
        if (to != null && (updated == null || updated.isAfter(to))) {
            return false;
        }
        String needle = Text.blankToNull(query);
        if (needle == null) {
            return true;
        }
        String haystack = String.join(" ",
                safe(row.getName()),
                safe(row.getJobTitle()),
                safe(row.getTechnology()),
                safe(row.getClient()),
                safe(row.getStatus() == null ? "" : row.getStatus().getLabel())).toLowerCase(Locale.ROOT);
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
}
