package com.lms.controller;

import com.lms.dto.AssignRoleRequest;
import com.lms.dto.AssignmentRequest;
import com.lms.dto.AssignmentResponse;
import com.lms.dto.TeacherRequest;
import com.lms.entity.User;
import com.lms.service.AdminService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
 
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
 
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/teachers")
    public ResponseEntity<User> createTeacher(
            @Valid @RequestBody TeacherRequest request) {

        User teacher =
                adminService.createTeacher(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(teacher);
    }

    @GetMapping("/dashboard")
    public String dashboard() {

        return "Welcome to Admin Dashboard";
    }
    @PostMapping("/assignments")
    public ResponseEntity<AssignmentResponse> createAssignment(
            @Valid @RequestBody AssignmentRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        AssignmentResponse response =
                adminService.createAssignment(request, email);

        return ResponseEntity.ok(response);
    }
    
 // Update assignment
    @PutMapping("/assignments/{id}")
    public ResponseEntity<AssignmentResponse> updateAssignment(
            @PathVariable Long id,
            @RequestBody AssignmentRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        AssignmentResponse response =
                adminService.updateAssignment(id, request, email);

        return ResponseEntity.ok(response);
    }

@DeleteMapping("/assignments/{id}")
public ResponseEntity<String> deleteAssignment(
        @PathVariable Long id,
        Authentication authentication) {

    String email = authentication.getName();

    adminService.deleteAssignment(id, email);

    return ResponseEntity.ok(
            "Assignment deleted successfully");
}

@PutMapping("/users/role")
public ResponseEntity<Map<String, Object>> assignUserRole(
        @Valid @RequestBody AssignRoleRequest request) {

    User user = adminService.assignUserRole(
            request.getEmail(),
            request.getRole()
    );

    Map<String, Object> response = Map.of(
            "message", "User role updated successfully",
            "id", user.getId(),
            "name", user.getName(),
            "email", user.getEmail(),
            "role", user.getRole()
    );

    return ResponseEntity.ok(response);
}

}