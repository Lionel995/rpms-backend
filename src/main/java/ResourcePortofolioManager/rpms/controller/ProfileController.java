package ResourcePortofolioManager.rpms.controller;

import ResourcePortofolioManager.rpms.models.dto.request.UpdateProfileRequest;
import ResourcePortofolioManager.rpms.models.dto.response.ProfileResponse;
import ResourcePortofolioManager.rpms.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // get my profile
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProfileResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                profileService.getMyProfile(userDetails.getUsername()));
    }

    // update my profile
    @PutMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProfileResponse> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(
                profileService.updateMyProfile(userDetails.getUsername(), request));
    }

    // upload profile picture
    @PostMapping("/picture")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProfileResponse> uploadProfilePicture(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(
                profileService.uploadProfilePicture(userDetails.getUsername(), file));
    }

    // serve profile picture
    @GetMapping("/picture/{userId}")
    public ResponseEntity<Resource> getProfilePicture(@PathVariable UUID userId) {
        try {
            ProfileResponse profile = profileService.getMyProfile(userId.toString());
            Path filePath = Paths.get(profile.getProfilePictureUrl());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                throw new RuntimeException("Profile picture not found.");
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(resource);

        } catch (MalformedURLException e) {
            throw new RuntimeException("Could not load profile picture.");
        }
    }
}