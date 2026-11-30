package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.AssetDTOs.*;
import org.example.hrms.model.CompanyAsset;
import org.example.hrms.model.User;
import org.example.hrms.repository.CompanyAssetRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssetService {

    private final CompanyAssetRepository assetRepository;
    private final UserRepository userRepository;

    @PostConstruct
    public void init() {
        if (assetRepository.count() == 0) {
            seedSampleAssets();
        }
    }

    private void seedSampleAssets() {
        try {
            List<User> users = userRepository.findAll();
            if (users.isEmpty()) return;

            List<CompanyAsset> inventory = List.of(
                    CompanyAsset.builder()
                            .assetTag("AST-LPT-001")
                            .name("MacBook Pro 16\" (M3 Max)")
                            .category("LAPTOP")
                            .serialNumber("C02GF89PQ6V7")
                            .assignedTo(users.get(0)) // Goutam or first admin
                            .allocatedDate(LocalDate.now().minusMonths(6))
                            .status("ALLOCATED")
                            .conditionState("GOOD")
                            .specifications("Apple M3 Max 16-Core, 64GB RAM, 1TB SSD")
                            .notes("Primary developer workstation")
                            .createdAt(LocalDateTime.now().minusMonths(6))
                            .build(),
                    CompanyAsset.builder()
                            .assetTag("AST-LPT-002")
                            .name("Dell Precision 5680 Workstation")
                            .category("LAPTOP")
                            .serialNumber("DELL-SN-99812")
                            .assignedTo(users.size() > 1 ? users.get(1) : null)
                            .allocatedDate(LocalDate.now().minusMonths(4))
                            .status("ALLOCATED")
                            .conditionState("GOOD")
                            .specifications("Intel Core i9-13900H, 32GB RAM, RTX 4000 Ada")
                            .notes("Cloud & Infrastructure lead laptop")
                            .createdAt(LocalDateTime.now().minusMonths(4))
                            .build(),
                    CompanyAsset.builder()
                            .assetTag("AST-LPT-003")
                            .name("Lenovo ThinkPad X1 Carbon Gen 11")
                            .category("LAPTOP")
                            .serialNumber("LNV-X1-44120")
                            .assignedTo(users.size() > 2 ? users.get(2) : null)
                            .allocatedDate(LocalDate.now().minusMonths(2))
                            .status("ALLOCATED")
                            .conditionState("NEW")
                            .specifications("Intel Core i7-1365U, 32GB LPDDR5, 512GB SSD")
                            .notes("Engineering Lead laptop")
                            .createdAt(LocalDateTime.now().minusMonths(2))
                            .build(),
                    CompanyAsset.builder()
                            .assetTag("AST-MON-010")
                            .name("Dell UltraSharp 27\" 4K (U2723QE)")
                            .category("MONITOR")
                            .serialNumber("CN-0M3F98-72872")
                            .assignedTo(users.get(0))
                            .allocatedDate(LocalDate.now().minusMonths(5))
                            .status("ALLOCATED")
                            .conditionState("GOOD")
                            .specifications("IPS Black, 4K UHD 3840x2160, USB-C Hub 90W")
                            .notes("Desk monitor with USB-C hub")
                            .createdAt(LocalDateTime.now().minusMonths(5))
                            .build(),
                    CompanyAsset.builder()
                            .assetTag("AST-MON-011")
                            .name("LG 34\" UltraWide Curved Monitor")
                            .category("MONITOR")
                            .serialNumber("LG-34WN-11234")
                            .assignedTo(null)
                            .status("AVAILABLE")
                            .conditionState("GOOD")
                            .specifications("3440x1440 WQHD, HDR10, USB-C")
                            .notes("Available in IT staging room")
                            .createdAt(LocalDateTime.now().minusMonths(1))
                            .build(),
                    CompanyAsset.builder()
                            .assetTag("AST-MOB-005")
                            .name("iPhone 15 Pro (QA Testing)")
                            .category("MOBILE")
                            .serialNumber("F17LM290PN11")
                            .assignedTo(users.size() > 3 ? users.get(3) : null)
                            .allocatedDate(LocalDate.now().minusMonths(1))
                            .status("ALLOCATED")
                            .conditionState("NEW")
                            .specifications("256GB Natural Titanium, iOS 18")
                            .notes("Dedicated for mobile QA test bench")
                            .createdAt(LocalDateTime.now().minusMonths(1))
                            .build(),
                    CompanyAsset.builder()
                            .assetTag("AST-KEY-021")
                            .name("YubiKey 5C NFC Security Key")
                            .category("ACCESS_KEY")
                            .serialNumber("YUBI-889104")
                            .assignedTo(users.get(0))
                            .allocatedDate(LocalDate.now().minusMonths(6))
                            .status("ALLOCATED")
                            .conditionState("NEW")
                            .specifications("FIDO2, WebAuthn, PIV, OpenPGP")
                            .notes("Hardware MFA key")
                            .createdAt(LocalDateTime.now().minusMonths(6))
                            .build(),
                    CompanyAsset.builder()
                            .assetTag("AST-LPT-004")
                            .name("MacBook Air 15\" (M3)")
                            .category("LAPTOP")
                            .serialNumber("C02MA15-44211")
                            .assignedTo(null)
                            .status("AVAILABLE")
                            .conditionState("NEW")
                            .specifications("Apple M3 8-Core, 16GB RAM, 512GB SSD")
                            .notes("Ready for new joiner deployment")
                            .createdAt(LocalDateTime.now().minusDays(15))
                            .build()
            );

            assetRepository.saveAll(inventory);
            log.info("Seeded initial company assets inventory.");
        } catch (Exception e) {
            log.warn("Failed to seed assets: {}", e.getMessage());
        }
    }

    public List<AssetItemDTO> getAllAssets(String category, String status) {
        String catFilter = (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("ALL")) ? null : category.trim();
        String statFilter = (status == null || status.trim().isEmpty() || status.equalsIgnoreCase("ALL")) ? null : status.trim();

        return assetRepository.filterAssets(catFilter, statFilter)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<AssetItemDTO> getMyAssets(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + userEmail));

        return assetRepository.findByAssignedToId(user.getId())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AssetItemDTO createAsset(CreateAssetRequest req) {
        CompanyAsset asset = CompanyAsset.builder()
                .assetTag(req.getAssetTag().toUpperCase().trim())
                .name(req.getName().trim())
                .category(req.getCategory().toUpperCase().trim())
                .serialNumber(req.getSerialNumber().trim())
                .specifications(req.getSpecifications())
                .conditionState(req.getConditionState() != null ? req.getConditionState() : "NEW")
                .status("AVAILABLE")
                .notes(req.getNotes())
                .createdAt(LocalDateTime.now())
                .build();

        CompanyAsset saved = assetRepository.save(asset);
        return mapToDTO(saved);
    }

    @Transactional
    public AssetItemDTO allocateAsset(AllocateAssetRequest req) {
        CompanyAsset asset = assetRepository.findById(req.getAssetId())
                .orElseThrow(() -> new RuntimeException("Asset not found with id: " + req.getAssetId()));
        User employee = userRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + req.getEmployeeId()));

        asset.setAssignedTo(employee);
        asset.setAllocatedDate(req.getAllocatedDate() != null ? req.getAllocatedDate() : LocalDate.now());
        asset.setReturnDate(null);
        asset.setStatus("ALLOCATED");
        if (req.getNotes() != null && !req.getNotes().isEmpty()) {
            asset.setNotes(req.getNotes());
        }

        CompanyAsset saved = assetRepository.save(asset);
        return mapToDTO(saved);
    }

    @Transactional
    public AssetItemDTO returnAsset(ReturnAssetRequest req) {
        CompanyAsset asset = assetRepository.findById(req.getAssetId())
                .orElseThrow(() -> new RuntimeException("Asset not found with id: " + req.getAssetId()));

        asset.setAssignedTo(null);
        asset.setReturnDate(req.getReturnDate() != null ? req.getReturnDate() : LocalDate.now());
        asset.setStatus("AVAILABLE");
        if (req.getConditionState() != null) {
            asset.setConditionState(req.getConditionState());
        }
        if (req.getNotes() != null) {
            asset.setNotes(req.getNotes());
        }

        CompanyAsset saved = assetRepository.save(asset);
        return mapToDTO(saved);
    }

    @Transactional
    public void deleteAsset(Long id) {
        assetRepository.deleteById(id);
    }

    private AssetItemDTO mapToDTO(CompanyAsset a) {
        String assigneeName = a.getAssignedTo() != null ?
                (a.getAssignedTo().getFirstName() + " " + a.getAssignedTo().getLastName()).trim() : null;
        String assigneeCode = a.getAssignedTo() != null ? a.getAssignedTo().getEmployeeCode() : null;
        String assigneeDept = a.getAssignedTo() != null ? a.getAssignedTo().getDepartment() : null;
        Long assigneeId = a.getAssignedTo() != null ? a.getAssignedTo().getId() : null;

        return AssetItemDTO.builder()
                .id(a.getId())
                .assetTag(a.getAssetTag())
                .name(a.getName())
                .category(a.getCategory())
                .serialNumber(a.getSerialNumber())
                .assignedToId(assigneeId)
                .assignedToName(assigneeName)
                .assignedToCode(assigneeCode)
                .assignedToDept(assigneeDept)
                .allocatedDate(a.getAllocatedDate())
                .returnDate(a.getReturnDate())
                .status(a.getStatus())
                .conditionState(a.getConditionState())
                .specifications(a.getSpecifications())
                .notes(a.getNotes())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
