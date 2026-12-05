package com.networkally.recruiter.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.networkally.recruiter.dto.json.FlexibleDoubleDeserializer;
import com.networkally.recruiter.dto.json.MobileDeserializer;
import com.networkally.recruiter.dto.json.MoneyDeserializer;
import com.networkally.recruiter.enums.Availability;
import com.networkally.recruiter.enums.CandidateStatus;
import com.networkally.recruiter.enums.CandidateType;
import com.networkally.recruiter.enums.EngagementType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CandidateRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @JsonAlias("emailId")
    @Schema(description = "Enter Email ID", example = "candidate@example.com")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Mobile number must be 10-15 digits")
    @JsonDeserialize(using = MobileDeserializer.class)
    @JsonAlias({"mobile", "phone", "phoneNumber"})
    @Schema(description = "Enter Mobile Number", example = "+919876543210")
    private String mobileNumber;

    @NotBlank(message = "Designation is required")
    private String designation;

    @NotNull(message = "Experience is required")
    @DecimalMin(value = "0.0", message = "Experience cannot be negative")
    @JsonAlias("experience")
    @JsonDeserialize(using = FlexibleDoubleDeserializer.class)
    @Schema(description = "Experience (In Years)", example = "5.5")
    private Double experienceYears;

    @NotBlank(message = "Location is required")
    private String location;

    @NotBlank(message = "Primary technology is required")
    private String primaryTechnology;

    @JsonDeserialize(using = MoneyDeserializer.class)
    @Schema(description = "Technology Rate (monthly rate, INR)", example = "150000")
    private String technologyRate;

    private String linkedInUrl;

    private String pancardNo;

    @NotBlank(message = "Highest qualification is required")
    private String highestQualification;

    @Schema(description = "Engagement Type", example = "Onsite")
    private EngagementType engagementType;

    @Schema(example = "Yes")
    private Availability availability;

    @Schema(description = "Candidate Type", example = "Permanent")
    private CandidateType candidateType;

    private String currentCompany;

    @NotBlank(message = "Notice period is required")
    private String noticePeriod;

    @JsonDeserialize(using = MoneyDeserializer.class)
    @Schema(description = "Current CTC", example = "1200000")
    private String currentCtc;

    @JsonDeserialize(using = MoneyDeserializer.class)
    @Schema(description = "Expected CTC", example = "1800000")
    private String expectedCtc;

    /** Applied, Offered, or Joined. Defaults to Applied. */
    private CandidateStatus status;

    /** ISO date (yyyy-MM-dd) used by the candidate list date filter. */
    private String availableFrom;
}
