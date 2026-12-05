package com.networkally.recruiter.service;

import com.networkally.recruiter.dto.request.RecruiterProfileRequest;
import com.networkally.recruiter.exception.ResourceAlreadyExistsException;
import com.networkally.recruiter.exception.ResourceNotFoundException;
import com.networkally.recruiter.model.RecruiterProfile;
import com.networkally.recruiter.repository.RecruiterProfileRepository;
import com.networkally.recruiter.util.Text;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class RecruiterProfileService {

    private final RecruiterProfileRepository profileRepository;

    public Map<String, String> getInfo() {
        return Map.of(
                "module", "Recruiter",
                "application", "Network_Ally_Recruiter_BE",
                "status", "ready"
        );
    }

    public RecruiterProfile save(String userId, RecruiterProfileRequest request) {
        String email = Text.email(request.getEmail());
        RecruiterProfile profile = profileRepository.findByUserId(userId).orElseGet(RecruiterProfile::new);
        if (profileRepository.existsByEmailIgnoreCaseAndUserIdNot(email, userId)) {
            throw new ResourceAlreadyExistsException("Email is already used by another recruiter profile");
        }
        profile.setUserId(userId);
        profile.setFirstName(request.getFirstName().trim());
        profile.setLastName(request.getLastName().trim());
        profile.setEmail(email);
        profile.setMobileNumber(Text.blankToNull(request.getMobileNumber()));
        profile.setAgencyName(Text.blankToNull(request.getAgencyName()));
        profile.setProfileCompleted(true);
        return profileRepository.save(profile);
    }

    public RecruiterProfile getByUserId(String userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
    }

    public String displayName(String userId) {
        return profileRepository.findByUserId(userId)
                .map(profile -> (profile.getFirstName() + " " + profile.getLastName()).trim())
                .filter(name -> !name.isBlank())
                .orElse("You");
    }
}
