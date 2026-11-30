package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.LmsDTOs.*;
import org.example.hrms.model.Course;
import org.example.hrms.model.CourseEnrollment;
import org.example.hrms.model.User;
import org.example.hrms.repository.CourseEnrollmentRepository;
import org.example.hrms.repository.CourseRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LmsService {

    private final CourseRepository courseRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public List<CourseDTO> getAllCourses(String category) {
        List<Course> list = (category != null && !category.isBlank() && !category.equalsIgnoreCase("ALL"))
                ? courseRepository.findByCategoryOrderByTitleAsc(category)
                : courseRepository.findAllByOrderByCreatedAtDesc();

        return list.stream().map(this::mapToCourseDTO).collect(Collectors.toList());
    }

    @Transactional
    public CourseDTO createCourse(CreateCourseRequest req) {
        Course course = Course.builder()
                .title(req.getTitle())
                .category(req.getCategory())
                .description(req.getDescription())
                .durationMinutes(req.getDurationMinutes())
                .mandatory(req.isMandatory())
                .targetDepartment(req.getTargetDepartment() != null ? req.getTargetDepartment() : "ALL")
                .syllabus(req.getSyllabus())
                .instructorName(req.getInstructorName() != null ? req.getInstructorName() : "Enterprise Academy")
                .build();
        course = courseRepository.save(course);
        return mapToCourseDTO(course);
    }

    public List<EnrollmentDTO> getMyEnrollments(String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeEmail));

        return enrollmentRepository.findByEmployeeIdOrderByEnrolledAtDesc(employee.getId())
                .stream()
                .map(this::mapToEnrollmentDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public EnrollmentDTO enrollSelf(Long courseId, String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeEmail));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));

        CourseEnrollment enrollment = enrollmentRepository.findByCourseIdAndEmployeeId(courseId, employee.getId())
                .orElseGet(() -> CourseEnrollment.builder()
                        .course(course)
                        .employee(employee)
                        .status("ENROLLED")
                        .progressPercentage(0)
                        .deadline(LocalDate.now().plusDays(30))
                        .build());

        enrollment = enrollmentRepository.save(enrollment);

        notificationService.notify(
                employee,
                "Enrolled in Course",
                "You have successfully enrolled in '" + course.getTitle() + "'. Happy learning!",
                "LMS",
                "/lms"
        );

        return mapToEnrollmentDTO(enrollment);
    }

    @Transactional
    public EnrollmentDTO assignCourse(AssignCourseRequest req, String assignerEmail) {
        User assigner = userRepository.findByEmail(assignerEmail)
                .orElseThrow(() -> new RuntimeException("Assigner not found: " + assignerEmail));
        User employee = userRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found: " + req.getEmployeeId()));
        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found: " + req.getCourseId()));

        CourseEnrollment enrollment = enrollmentRepository.findByCourseIdAndEmployeeId(course.getId(), employee.getId())
                .orElseGet(() -> CourseEnrollment.builder()
                        .course(course)
                        .employee(employee)
                        .assignedBy(assigner)
                        .status("ENROLLED")
                        .progressPercentage(0)
                        .deadline(req.getDeadline() != null ? req.getDeadline() : LocalDate.now().plusDays(21))
                        .build());

        enrollment.setAssignedBy(assigner);
        if (req.getDeadline() != null) {
            enrollment.setDeadline(req.getDeadline());
        }
        enrollment = enrollmentRepository.save(enrollment);

        notificationService.notify(
                employee,
                "Mandatory Training Assigned",
                assigner.getFirstName() + " assigned you the course '" + course.getTitle() + "' with deadline " + enrollment.getDeadline() + ".",
                "LMS",
                "/lms"
        );

        return mapToEnrollmentDTO(enrollment);
    }

    @Transactional
    public EnrollmentDTO updateProgress(Long enrollmentId, UpdateProgressRequest req, String employeeEmail) {
        CourseEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found: " + enrollmentId));

        int newProgress = req.getProgressPercentage() != null ? Math.min(100, Math.max(0, req.getProgressPercentage())) : enrollment.getProgressPercentage();
        enrollment.setProgressPercentage(newProgress);

        if (req.getScore() != null) {
            enrollment.setScore(req.getScore());
        }

        if (newProgress >= 100) {
            enrollment.setStatus("COMPLETED");
            enrollment.setCompletedAt(LocalDateTime.now());
            if (enrollment.getCertificateId() == null) {
                enrollment.setCertificateId("CERT-2026-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            }

            notificationService.notify(
                    enrollment.getEmployee(),
                    "Course Completed! Certificate Issued",
                    "Congratulations! You completed '" + enrollment.getCourse().getTitle() + "'. Certificate ID: " + enrollment.getCertificateId(),
                    "LMS",
                    "/lms"
            );
        } else if (newProgress > 0) {
            enrollment.setStatus("IN_PROGRESS");
        }

        enrollment = enrollmentRepository.save(enrollment);
        return mapToEnrollmentDTO(enrollment);
    }

    public LmsStatsDTO getStats() {
        long totalCourses = courseRepository.count();
        long totalEnrollments = enrollmentRepository.count();
        long completed = enrollmentRepository.countByStatus("COMPLETED");
        long inProgress = enrollmentRepository.countByStatus("IN_PROGRESS");
        double rate = totalEnrollments > 0 ? (completed * 100.0 / totalEnrollments) : 0.0;

        return LmsStatsDTO.builder()
                .totalCourses(totalCourses)
                .totalEnrollments(totalEnrollments)
                .completedCount(completed)
                .inProgressCount(inProgress)
                .overallCompletionRate(Math.round(rate * 10.0) / 10.0)
                .build();
    }

    @PostConstruct
    public void seedDefaultCourses() {
        if (courseRepository.count() > 0) return;

        Course c1 = Course.builder()
                .title("POSH: Prevention of Sexual Harassment 2026")
                .category("COMPLIANCE")
                .description("Mandatory annual corporate compliance course on workplace dignity, legal frameworks, ICC guidelines, and reporting mechanisms.")
                .durationMinutes(45)
                .mandatory(true)
                .targetDepartment("ALL")
                .instructorName("Dr. Anita Roy, Legal & Compliance")
                .syllabus("1. Overview of POSH Act 2013\n2. Identifying Unacceptable Behaviors\n3. Internal Complaints Committee (ICC) Functioning\n4. Case Studies & Final Assessment")
                .build();

        Course c2 = Course.builder()
                .title("Information Security & ISO 27001 Awareness")
                .category("COMPLIANCE")
                .description("Essential infosec protocols covering phishing defense, password management, clean desk policy, and SOC2 data handling.")
                .durationMinutes(60)
                .mandatory(true)
                .targetDepartment("ALL")
                .instructorName("Vikram Singhania, CISO Office")
                .syllabus("1. Social Engineering & Zero-Day Phishing\n2. Device Encryption & VPN Standards\n3. Incident Reporting Protocols\n4. Data Classification & Privacy")
                .build();

        Course c3 = Course.builder()
                .title("Microservices Architecture with Spring Boot & Docker")
                .category("TECHNICAL")
                .description("In-depth engineering curriculum on distributed systems, RESTful API design, Docker containerization, and resilience patterns.")
                .durationMinutes(180)
                .mandatory(false)
                .targetDepartment("Engineering")
                .instructorName("Karan Mehta, Principal Architect")
                .syllabus("1. Domain-Driven Design (DDD)\n2. RESTful APIs & Spring Data JPA\n3. Containerization with Docker\n4. Observability & Distributed Tracing")
                .build();

        Course c4 = Course.builder()
                .title("Agile Leadership, OKRs & High-Performance Teams")
                .category("LEADERSHIP")
                .description("Executive training for managers and leads on setting quarterly OKRs, sprint retrospectives, feedback calibration, and mentoring.")
                .durationMinutes(90)
                .mandatory(false)
                .targetDepartment("Product")
                .instructorName("Sunita Rao, VP People & Talent")
                .syllabus("1. Strategic OKR Alignment\n2. Psychological Safety in Teams\n3. Constructive Feedback & 1-on-1s\n4. Talent Calibration")
                .build();

        courseRepository.saveAll(List.of(c1, c2, c3, c4));

        // Seed sample enrollment for employee
        List<User> users = userRepository.findAll();
        if (!users.isEmpty()) {
            User emp = users.get(0);
            CourseEnrollment e1 = CourseEnrollment.builder()
                    .course(c1)
                    .employee(emp)
                    .status("IN_PROGRESS")
                    .progressPercentage(65)
                    .deadline(LocalDate.now().plusDays(14))
                    .build();

            CourseEnrollment e2 = CourseEnrollment.builder()
                    .course(c2)
                    .employee(emp)
                    .status("COMPLETED")
                    .progressPercentage(100)
                    .score(95)
                    .certificateId("CERT-2026-E8B4C9")
                    .completedAt(LocalDateTime.now().minusDays(3))
                    .deadline(LocalDate.now().plusDays(20))
                    .build();

            enrollmentRepository.saveAll(List.of(e1, e2));
        }

        log.info("Seeded initial corporate LMS courses and enrollments.");
    }

    private CourseDTO mapToCourseDTO(Course c) {
        return CourseDTO.builder()
                .id(c.getId())
                .title(c.getTitle())
                .category(c.getCategory())
                .description(c.getDescription())
                .durationMinutes(c.getDurationMinutes())
                .mandatory(c.isMandatory())
                .targetDepartment(c.getTargetDepartment())
                .thumbnailUrl(c.getThumbnailUrl())
                .syllabus(c.getSyllabus())
                .instructorName(c.getInstructorName())
                .createdAt(c.getCreatedAt())
                .build();
    }

    private EnrollmentDTO mapToEnrollmentDTO(CourseEnrollment e) {
        return EnrollmentDTO.builder()
                .id(e.getId())
                .courseId(e.getCourse().getId())
                .courseTitle(e.getCourse().getTitle())
                .category(e.getCourse().getCategory())
                .durationMinutes(e.getCourse().getDurationMinutes())
                .mandatory(e.getCourse().isMandatory())
                .instructorName(e.getCourse().getInstructorName())
                .employeeId(e.getEmployee().getId())
                .employeeName(e.getEmployee().getFirstName() + " " + e.getEmployee().getLastName())
                .status(e.getStatus())
                .progressPercentage(e.getProgressPercentage())
                .deadline(e.getDeadline())
                .score(e.getScore())
                .certificateId(e.getCertificateId())
                .enrolledAt(e.getEnrolledAt())
                .completedAt(e.getCompletedAt())
                .build();
    }
}
