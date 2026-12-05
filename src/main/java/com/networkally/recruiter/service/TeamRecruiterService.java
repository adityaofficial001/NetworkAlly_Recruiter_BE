package com.networkally.recruiter.service;

import com.networkally.recruiter.dto.request.TeamRecruiterRequest;
import com.networkally.recruiter.dto.request.TeamRecruiterUpdateRequest;
import com.networkally.recruiter.exception.ResourceAlreadyExistsException;
import com.networkally.recruiter.exception.ResourceNotFoundException;
import com.networkally.recruiter.model.TeamRecruiter;
import com.networkally.recruiter.repository.TeamRecruiterRepository;
import com.networkally.recruiter.util.Text;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamRecruiterService {

    private final TeamRecruiterRepository teamRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    public TeamRecruiter create(String ownerUserId, TeamRecruiterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        String email = Text.email(request.getEmail());
        if (teamRepository.existsByOwnerUserIdAndEmailIgnoreCase(ownerUserId, email)) {
            throw new ResourceAlreadyExistsException("A recruiter with this email already exists");
        }
        TeamRecruiter saved = teamRepository.save(TeamRecruiter.builder()
                .ownerUserId(ownerUserId)
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(email)
                .mobileNumber(request.getMobileNumber().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build());
        notificationService.push(ownerUserId, "Recruiter " + saved.getFirstName() + " " + saved.getLastName() + " was added.");
        return saved;
    }

    public List<TeamRecruiter> list(String ownerUserId) {
        return teamRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerUserId);
    }

    public TeamRecruiter get(String ownerUserId, String id) {
        return findOwned(ownerUserId, id);
    }

    public TeamRecruiter update(String ownerUserId, String id, TeamRecruiterUpdateRequest request) {
        TeamRecruiter recruiter = findOwned(ownerUserId, id);
        String email = Text.email(request.getEmail());
        if (teamRepository.existsByOwnerUserIdAndEmailIgnoreCaseAndIdNot(ownerUserId, email, id)) {
            throw new ResourceAlreadyExistsException("A recruiter with this email already exists");
        }
        recruiter.setFirstName(request.getFirstName().trim());
        recruiter.setLastName(request.getLastName().trim());
        recruiter.setEmail(email);
        recruiter.setMobileNumber(request.getMobileNumber().trim());
        applyPassword(recruiter, request.getPassword(), request.getConfirmPassword());
        TeamRecruiter saved = teamRepository.save(recruiter);
        notificationService.push(ownerUserId, "Recruiter " + saved.getFirstName() + " " + saved.getLastName() + " was updated.");
        return saved;
    }

    public void delete(String ownerUserId, String id) {
        TeamRecruiter recruiter = findOwned(ownerUserId, id);
        teamRepository.delete(recruiter);
        notificationService.push(ownerUserId, "Recruiter " + recruiter.getFirstName() + " " + recruiter.getLastName() + " was deleted.");
    }

    private TeamRecruiter findOwned(String ownerUserId, String id) {
        return teamRepository.findByIdAndOwnerUserId(id, ownerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));
    }

    private void applyPassword(TeamRecruiter recruiter, String password, String confirmPassword) {
        boolean passwordBlank = password == null || password.isBlank();
        boolean confirmBlank = confirmPassword == null || confirmPassword.isBlank();
        if (passwordBlank && confirmBlank) {
            return;
        }
        if (passwordBlank || confirmBlank || !password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (password.length() < 6 || password.length() > 64) {
            throw new IllegalArgumentException("Password must be between 6 and 64 characters");
        }
        recruiter.setPasswordHash(passwordEncoder.encode(password));
    }
}
