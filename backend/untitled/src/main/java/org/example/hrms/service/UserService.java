package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.EmployeeDirectoryDTO;
import org.example.hrms.dto.UpdateEmployeeDTO;
import org.example.hrms.enums.Role;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Page<EmployeeDirectoryDTO> getDirectory(
            String search,
            String department,
            String roleStr,
            Boolean active,
            int page,
            int size,
            User currentUser
    ) {
        Role role = null;
        if (roleStr != null && !roleStr.isBlank()) {
            try {
                role = Role.valueOf(roleStr.trim().toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by("firstName").ascending());
        Page<User> usersPage = userRepository.searchEmployees(
                (search != null && !search.isBlank()) ? search.trim() : null,
                (department != null && !department.isBlank()) ? department.trim() : null,
                role,
                active,
                pageable
        );

        boolean isHrOrAdmin = currentUser != null &&
                (currentUser.getRole() == Role.HR_MANAGER || currentUser.getRole() == Role.ADMIN);

        return usersPage.map(u -> mapToDirectoryDTO(u, isHrOrAdmin));
    }

    @Transactional(readOnly = true)
    public EmployeeDirectoryDTO getProfile(Long id, User currentUser) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        boolean isHrOrAdmin = currentUser != null &&
                (currentUser.getRole() == Role.HR_MANAGER || currentUser.getRole() == Role.ADMIN || currentUser.getId().equals(id));

        return mapToDirectoryDTO(user, isHrOrAdmin);
    }

    @Transactional
    public EmployeeDirectoryDTO updateEmployee(Long id, UpdateEmployeeDTO dto, User currentUser) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        if (dto.getFirstName() != null) user.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) user.setLastName(dto.getLastName());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getDesignation() != null) user.setDesignation(dto.getDesignation());
        if (dto.getDepartment() != null) user.setDepartment(dto.getDepartment());
        if (dto.getRole() != null) user.setRole(dto.getRole());
        if (dto.getActive() != null) user.setActive(dto.getActive());
        if (dto.getDateOfJoining() != null) user.setDateOfJoining(dto.getDateOfJoining());
        if (dto.getDateOfBirth() != null) user.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getSalary() != null) user.setSalary(dto.getSalary());

        if (dto.getManagerId() != null) {
            if (dto.getManagerId() <= 0) {
                user.setManager(null);
            } else {
                User manager = userRepository.findById(dto.getManagerId())
                        .orElseThrow(() -> new ResourceNotFoundException("Manager not found with id: " + dto.getManagerId()));
                user.setManager(manager);
            }
        }

        User saved = userRepository.save(user);
        return mapToDirectoryDTO(saved, true);
    }

    @Transactional
    public boolean toggleActiveStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        boolean newStatus = user.getActive() == null || !user.getActive();
        user.setActive(newStatus);
        userRepository.save(user);
        return newStatus;
    }

    @Transactional(readOnly = true)
    public List<String> getDepartments() {
        return userRepository.findDistinctDepartments();
    }

    public User saveUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    private EmployeeDirectoryDTO mapToDirectoryDTO(User u, boolean includeSalary) {
        String fullName = ((u.getFirstName() != null ? u.getFirstName() : "") + " " +
                (u.getLastName() != null ? u.getLastName() : "")).trim();

        String managerName = null;
        String managerEmail = null;
        Long managerId = null;
        if (u.getManager() != null) {
            managerId = u.getManager().getId();
            managerName = ((u.getManager().getFirstName() != null ? u.getManager().getFirstName() : "") + " " +
                    (u.getManager().getLastName() != null ? u.getManager().getLastName() : "")).trim();
            managerEmail = u.getManager().getEmail();
        }

        String avatarUrl = "https://ui-avatars.com/api/?name=" +
                URLEncoder.encode(!fullName.isBlank() ? fullName : "User", StandardCharsets.UTF_8) +
                "&background=6366f1&color=fff";

        return EmployeeDirectoryDTO.builder()
                .id(u.getId())
                .employeeCode(u.getEmployeeCode())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .fullName(fullName)
                .email(u.getEmail())
                .phone(u.getPhone())
                .designation(u.getDesignation())
                .department(u.getDepartment())
                .role(u.getRole())
                .active(u.getActive() != null ? u.getActive() : true)
                .dateOfJoining(u.getDateOfJoining())
                .dateOfBirth(u.getDateOfBirth())
                .managerId(managerId)
                .managerName(managerName)
                .managerEmail(managerEmail)
                .salary(includeSalary ? u.getSalary() : null)
                .avatarUrl(avatarUrl)
                .build();
    }
}
