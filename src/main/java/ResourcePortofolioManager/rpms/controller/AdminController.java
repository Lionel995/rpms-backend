package ResourcePortofolioManager.rpms.controller;

import ResourcePortofolioManager.rpms.models.dto.request.*;
import ResourcePortofolioManager.rpms.models.dto.response.*;
import ResourcePortofolioManager.rpms.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
// @PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    // ─── DIVISION ────────────────────────────────────────────

    @PostMapping("/divisions")
    public ResponseEntity<DivisionResponse> createDivision(@Valid @RequestBody CreateDivisionRequest request) {
        return ResponseEntity.ok(adminService.createDivision(request));
    }

    @GetMapping("/divisions")
    public ResponseEntity<List<DivisionResponse>> getAllDivisions() {
        return ResponseEntity.ok(adminService.getAllDivisions());
    }

    // ─── USER ────────────────────────────────────────────────

    @PostMapping("/users")

    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(adminService.createUser(request));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String divisionId) {
        return ResponseEntity.ok(adminService.getAllUsers(role, divisionId));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.getUserById(id));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(adminService.updateUser(id, request));
    }
}