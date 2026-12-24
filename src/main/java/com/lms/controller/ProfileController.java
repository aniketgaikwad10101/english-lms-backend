 
package com.lms.controller;

import com.lms.dto.ProfileResponse;
import com.lms.dto.ProfileUpdateRequest;
import com.lms.service.ProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    // Get logged-in user's profile
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                profileService.getMyProfile(email));
    }

    // Update logged-in user's profile
    @PutMapping("/me")
    public ResponseEntity<ProfileResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody ProfileUpdateRequest request) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                profileService.updateMyProfile(email, request));
    }
}
