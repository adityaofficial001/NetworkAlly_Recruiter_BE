package com.networkally.recruiter.dto.request;

import com.networkally.recruiter.enums.ApplicantStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationRequest {

    @NotBlank(message = "Candidate id is required")
    private String candidateId;

    @NotBlank(message = "Job id is required")
    private String jobId;

    @NotNull(message = "Status is required")
    private ApplicantStatus status;

    private String remark;
}
