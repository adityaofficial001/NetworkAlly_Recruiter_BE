package com.networkally.recruiter.service;

import com.networkally.recruiter.dto.request.JobRequest;
import com.networkally.recruiter.enums.JobPriority;
import com.networkally.recruiter.enums.JobStatus;
import com.networkally.recruiter.exception.ResourceNotFoundException;
import com.networkally.recruiter.model.RecruiterJob;
import com.networkally.recruiter.repository.CandidateApplicationRepository;
import com.networkally.recruiter.repository.RecruiterJobRepository;
import com.networkally.recruiter.util.FileStorageService;
import com.networkally.recruiter.util.Text;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JobService {

    private final RecruiterJobRepository jobRepository;
    private final CandidateApplicationRepository applicationRepository;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;
    private final RecruiterProfileService profileService;

    public RecruiterJob create(String ownerUserId, JobRequest request, MultipartFile document) throws IOException {
        RecruiterJob job = RecruiterJob.builder().ownerUserId(ownerUserId).build();
        apply(ownerUserId, job, request);
        attachDocument(job, document);
        RecruiterJob saved = jobRepository.save(job);
        notificationService.push(ownerUserId, "Job " + saved.getJobTitle() + " was added.");
        saved.setApplied(0);
        return saved;
    }

    public RecruiterJob update(String ownerUserId, String id, JobRequest request, MultipartFile document) throws IOException {
        RecruiterJob job = require(ownerUserId, id);
        apply(ownerUserId, job, request);
        attachDocument(job, document);
        RecruiterJob saved = jobRepository.save(job);
        saved.setApplied(applicationRepository.countByOwnerUserIdAndJobId(ownerUserId, saved.getId()));
        return saved;
    }

    public RecruiterJob get(String ownerUserId, String id) {
        RecruiterJob job = require(ownerUserId, id);
        job.setApplied(applicationRepository.countByOwnerUserIdAndJobId(ownerUserId, job.getId()));
        return job;
    }

    public List<RecruiterJob> list(String ownerUserId, String query, String priority, String location, boolean mine) {
        return jobRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerUserId).stream()
                .filter(job -> matches(job, ownerUserId, query, priority, location, mine))
                .peek(job -> job.setApplied(applicationRepository.countByOwnerUserIdAndJobId(ownerUserId, job.getId())))
                .toList();
    }

    public RecruiterJob storeDocument(String ownerUserId, String id, MultipartFile document) throws IOException {
        if (document == null || document.isEmpty()) {
            throw new IllegalArgumentException("Document is empty");
        }
        RecruiterJob job = require(ownerUserId, id);
        attachDocument(job, document);
        return jobRepository.save(job);
    }

    private void attachDocument(RecruiterJob job, MultipartFile document) throws IOException {
        if (document != null && !document.isEmpty()) {
            job.setDocumentPath(fileStorageService.storeDocument(document, "jobs/documents"));
        }
    }

    public void delete(String ownerUserId, String id) {
        jobRepository.delete(require(ownerUserId, id));
    }

    public Map<String, Object> positionSummary(String ownerUserId) {
        List<RecruiterJob> jobs = jobRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerUserId);
        int openJobs = 0;
        int closedJobs = 0;
        int totalPositions = 0;
        long applied = 0;
        List<Map<String, Object>> rows = new ArrayList<>();
        for (RecruiterJob job : jobs) {
            if (job.getStatus() == JobStatus.CLOSED) {
                closedJobs++;
            } else {
                openJobs++;
            }
            int positions = job.getPositions() == null ? 0 : job.getPositions();
            totalPositions += positions;
            long jobApplied = applicationRepository.countByOwnerUserIdAndJobId(ownerUserId, job.getId());
            applied += jobApplied;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("jobId", job.getId());
            row.put("title", job.getJobTitle());
            row.put("positions", positions);
            row.put("applied", jobApplied);
            row.put("status", job.getStatus() == null ? JobStatus.OPEN : job.getStatus());
            row.put("location", job.getLocation() == null ? "" : job.getLocation());
            row.put("positionType", job.getPositionType());
            row.put("workNature", job.getWorkNature());
            rows.add(row);
        }
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("openJobs", openJobs);
        summary.put("closedJobs", closedJobs);
        summary.put("totalPositions", totalPositions);
        summary.put("applied", applied);
        summary.put("rows", rows);
        return summary;
    }

    private void apply(String ownerUserId, RecruiterJob job, JobRequest request) {
        if (request.getMaxExp() < request.getMinExp()) {
            throw new IllegalArgumentException("Maximum experience cannot be less than minimum experience");
        }
        if (request.getMinExp() < 0 || request.getMaxExp() < 0) {
            throw new IllegalArgumentException("Experience cannot be negative");
        }
        if (request.getMinBudget() != null && request.getMaxBudget() != null
                && request.getMaxBudget() < request.getMinBudget()) {
            throw new IllegalArgumentException("Maximum budget cannot be less than minimum budget");
        }
        List<String> skills = request.getSkills().stream()
                .map(Text::blankToNull)
                .filter(skill -> skill != null)
                .distinct()
                .toList();
        if (skills.isEmpty()) {
            throw new IllegalArgumentException("Add at least one technology or primary skill");
        }
        job.setJobTitle(request.getJobTitle().trim());
        job.setPositions(request.getPositions());
        job.setPositionType(request.getPositionType());
        job.setMinExp(request.getMinExp());
        job.setMaxExp(request.getMaxExp());
        job.setQualification(request.getQualification());
        job.setWorkNature(request.getWorkNature());
        job.setSkills(new ArrayList<>(skills));
        job.setMinBudget(request.getMinBudget());
        job.setMaxBudget(request.getMaxBudget());
        job.setLocation(Text.blankToNull(request.getLocation()));
        job.setJoining(request.getJoining());
        job.setInterviewMode(request.getInterviewMode());
        job.setWorkingHours(Text.blankToNull(request.getWorkingHours()));
        job.setInterviewProcess(Text.blankToNull(request.getInterviewProcess()));
        job.setChargeType(request.getChargeType());
        job.setChargeValue(Text.blankToNull(request.getChargeValue()));
        job.setReplacementPeriod(request.getReplacementPeriod());
        job.setPaymentTerms(Text.blankToNull(request.getPaymentTerms()));
        job.setDescription(request.getDescription().trim());
        job.setPriority(request.getPriority() == null ? JobPriority.LOW : request.getPriority());
        job.setClient(Text.blankToNull(request.getClient()));
        job.setStatus(request.getStatus() == null ? JobStatus.OPEN : request.getStatus());
        String recruiterName = Text.blankToNull(request.getRecruiterName());
        job.setRecruiterName(recruiterName == null ? profileService.displayName(ownerUserId) : recruiterName);
        job.setRecruiterUserId(ownerUserId);
    }

    private boolean matches(RecruiterJob job, String ownerUserId, String query, String priority, String location, boolean mine) {
        if (mine && !ownerUserId.equals(job.getRecruiterUserId())) {
            return false;
        }
        JobPriority expectedPriority = JobPriority.from(priority);
        if (expectedPriority != null && job.getPriority() != expectedPriority) {
            return false;
        }
        if (Text.blankToNull(location) != null
                && (job.getLocation() == null || !job.getLocation().toLowerCase(Locale.ROOT).contains(location.trim().toLowerCase(Locale.ROOT)))) {
            return false;
        }
        String needle = Text.blankToNull(query);
        if (needle == null) {
            return true;
        }
        String haystack = String.join(" ",
                safe(job.getJobTitle()),
                safe(job.getClient()),
                job.getTechnologyLabel(),
                safe(job.getRecruiterName()),
                safe(job.getLocation())).toLowerCase(Locale.ROOT);
        return haystack.contains(needle.toLowerCase(Locale.ROOT));
    }

    private RecruiterJob require(String ownerUserId, String id) {
        return jobRepository.findByIdAndOwnerUserId(id, ownerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
