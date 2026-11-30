package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.LmsDTOs.*;
import org.example.hrms.service.LmsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lms")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class LmsController {

    private final LmsService lmsService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Get Course Catalog (All employees)
    @GetMapping("/courses")
    public ApiResponse<List<CourseDTO>> getAllCourses(@RequestParam(required = false) String category) {
        List<CourseDTO> list = lmsService.getAllCourses(category);
        return new ApiResponse<>("success", "Courses retrieved", list);
    }

    // 2. Create Course (HR/Admin)
    @PostMapping("/courses")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<CourseDTO> createCourse(@RequestBody CreateCourseRequest request) {
        CourseDTO course = lmsService.createCourse(request);
        return new ApiResponse<>("success", "Course created successfully", course);
    }

    // 3. Get My Enrolled Courses (All employees)
    @GetMapping("/my-courses")
    public ApiResponse<List<EnrollmentDTO>> getMyEnrollments() {
        List<EnrollmentDTO> list = lmsService.getMyEnrollments(getLoggedInEmail());
        return new ApiResponse<>("success", "My enrollments retrieved", list);
    }

    // 4. Enroll Self in Course (All employees)
    @PostMapping("/enroll/{courseId}")
    public ApiResponse<EnrollmentDTO> enrollSelf(@PathVariable Long courseId) {
        EnrollmentDTO enrollment = lmsService.enrollSelf(courseId, getLoggedInEmail());
        return new ApiResponse<>("success", "Enrolled in course successfully", enrollment);
    }

    // 5. Assign Course to Employee (Manager / HR / Admin)
    @PostMapping("/assign")
    @PreAuthorize("hasAnyRole('MANAGER','HR_MANAGER','ADMIN')")
    public ApiResponse<EnrollmentDTO> assignCourse(@RequestBody AssignCourseRequest request) {
        EnrollmentDTO enrollment = lmsService.assignCourse(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Course assigned successfully to employee", enrollment);
    }

    // 6. Update Course Progress & Complete Quiz (All employees)
    @PutMapping("/progress/{enrollmentId}")
    public ApiResponse<EnrollmentDTO> updateProgress(@PathVariable Long enrollmentId, @RequestBody UpdateProgressRequest request) {
        EnrollmentDTO enrollment = lmsService.updateProgress(enrollmentId, request, getLoggedInEmail());
        return new ApiResponse<>("success", "Course progress updated", enrollment);
    }

    // 7. Get LMS Statistics (All employees)
    @GetMapping("/stats")
    public ApiResponse<LmsStatsDTO> getStats() {
        LmsStatsDTO stats = lmsService.getStats();
        return new ApiResponse<>("success", "LMS statistics retrieved", stats);
    }
}
