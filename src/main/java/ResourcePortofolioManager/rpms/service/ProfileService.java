package ResourcePortofolioManager.rpms.service;

import ResourcePortofolioManager.rpms.models.dto.request.UpdateProfileRequest;
import ResourcePortofolioManager.rpms.models.dto.response.ProfileResponse;
import ResourcePortofolioManager.rpms.models.entity.User;
import ResourcePortofolioManager.rpms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    // ─── GET MY PROFILE ───────────────────────────────────────
    public ProfileResponse getMyProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToProfileResponse(user);
    }

    // ─── UPDATE MY PROFILE ────────────────────────────────────
    public ProfileResponse updateMyProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getFirstName() != null)
            user.setFirstName(request.getFirstName());
        if (request.getLastName() != null)
            user.setLastName(request.getLastName());
        if (request.getTelephone() != null)
            user.setTelephone(request.getTelephone());
        if (request.getAddress() != null)
            user.setAddress(request.getAddress());
        if (request.getPreferredName() != null)
            user.setPreferredName(request.getPreferredName());

        userRepository.save(user);
        return mapToProfileResponse(user);
    }

    // ─── UPLOAD PROFILE PICTURE ───────────────────────────────
    public ProfileResponse uploadProfilePicture(String email, MultipartFile file) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // validate file type
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Only image files are allowed.");
        }

        // validate file size (max 5MB)
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException("File size must not exceed 5MB.");
        }

        try {
            // create upload directory if not exists
            File uploadDirectory = new File(uploadDir);
            if (!uploadDirectory.exists()) {
                uploadDirectory.mkdirs();
            }

            // generate unique filename
            String extension = file.getOriginalFilename()
                    .substring(file.getOriginalFilename().lastIndexOf("."));
            String fileName = UUID.randomUUID() + extension;

            // delete old picture if exists
            if (user.getProfilePicture() != null) {
                Path oldFile = Paths.get(user.getProfilePicture());
                Files.deleteIfExists(oldFile);
            }

            // save new picture
            Path filePath = Paths.get(uploadDir, fileName);
            Files.write(filePath, file.getBytes());

            // update user
            user.setProfilePicture(filePath.toString());
            userRepository.save(user);

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload profile picture.");
        }

        return mapToProfileResponse(user);
    }

    // ─── HELPER ───────────────────────────────────────────────
    private ProfileResponse mapToProfileResponse(User user) {
        String pictureUrl = user.getProfilePicture() != null
                ? "/api/profile/picture/" + user.getId()
                : null;

        return new ProfileResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getTelephone(),
                user.getAddress(),
                user.getPreferredName(),
                user.getRole().name(),
                user.getDivision() != null ? user.getDivision().getName() : "N/A",
                pictureUrl);
    }
}