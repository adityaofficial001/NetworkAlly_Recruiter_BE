package com.networkally.recruiter.service;

import com.networkally.recruiter.enums.Availability;
import com.networkally.recruiter.enums.JobPriority;
import com.networkally.recruiter.enums.JobStatus;
import com.networkally.recruiter.model.AppNotification;
import com.networkally.recruiter.model.CandidateApplication;
import com.networkally.recruiter.model.RecruiterJob;
import com.networkally.recruiter.repository.CandidateApplicationRepository;
import com.networkally.recruiter.repository.CandidateRepository;
import com.networkally.recruiter.repository.RecruiterJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final DateTimeFormatter UPDATED = DateTimeFormatter.ofPattern("MMM d, yyyy").withZone(ZoneOffset.UTC);

    private final CandidateRepository candidateRepository;
    private final RecruiterJobRepository jobRepository;
    private final CandidateApplicationRepository applicationRepository;
    private final NotificationService notificationService;

    public Map<String, Object> dashboard(String ownerUserId) {
        List<RecruiterJob> jobs = jobRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerUserId);
        List<CandidateApplication> applicants = applicationRepository.findByOwnerUserIdOrderByUpdatedAtDesc(ownerUserId);
        List<AppNotification> notifications = notificationService.latest(ownerUserId);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("candidatesAvailable", candidateRepository.countByOwnerUserIdAndAvailability(ownerUserId, Availability.YES));
        body.put("jobsAvailable", jobRepository.countByOwnerUserIdAndStatus(ownerUserId, JobStatus.OPEN));
        body.put("notificationsCaughtUp", notificationService.caughtUp(ownerUserId));
        body.put("notifications", notifications.stream().map(this::notification).toList());
        body.put("applicants", applicants.stream().limit(4).map(this::applicant).toList());
        body.put("latestJobs", jobs.stream().limit(3).map(this::latestJob).toList());
        body.put("latestJobsCount", jobs.size());
        return body;
    }

    private Map<String, Object> notification(AppNotification notification) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", notification.getId());
        row.put("message", notification.getMessage());
        row.put("read", notification.isRead());
        row.put("createdAt", notification.getCreatedAt());
        return row;
    }

    private Map<String, Object> applicant(CandidateApplication application) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", application.getName());
        row.put("jobTitle", application.getJobTitle());
        row.put("status", application.getStatus());
        row.put("updated", application.getUpdatedAt() == null ? "" : UPDATED.format(application.getUpdatedAt()));
        return row;
    }

    private Map<String, Object> latestJob(RecruiterJob job) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", job.getId());
        row.put("title", job.getJobTitle());
        row.put("positions", job.getPositions() == null ? 0 : job.getPositions());
        row.put("type", job.getWorkNature());
        row.put("location", job.getLocation() == null ? "-" : job.getLocation());
        row.put("priority", job.getPriority() == null ? JobPriority.LOW : job.getPriority());
        return row;
    }
}
