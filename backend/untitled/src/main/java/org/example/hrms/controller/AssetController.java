package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.AssetDTOs.*;
import org.example.hrms.service.AssetService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AssetController {

    private final AssetService assetService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. My assigned assets (all employees)
    @GetMapping("/my-assets")
    public ApiResponse<List<AssetItemDTO>> getMyAssets() {
        List<AssetItemDTO> assets = assetService.getMyAssets(getLoggedInEmail());
        return new ApiResponse<>("success", "Assigned assets retrieved", assets);
    }

    // 2. All company assets (HR & ADMIN ONLY)
    @GetMapping
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<List<AssetItemDTO>> getAllAssets(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status
    ) {
        List<AssetItemDTO> assets = assetService.getAllAssets(category, status);
        return new ApiResponse<>("success", "Inventory retrieved successfully", assets);
    }

    // 3. Create Asset (HR & ADMIN ONLY)
    @PostMapping
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<AssetItemDTO> createAsset(@RequestBody CreateAssetRequest request) {
        AssetItemDTO asset = assetService.createAsset(request);
        return new ApiResponse<>("success", "Asset created successfully", asset);
    }

    // 4. Allocate Asset to Employee (HR & ADMIN ONLY)
    @PostMapping("/allocate")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<AssetItemDTO> allocateAsset(@RequestBody AllocateAssetRequest request) {
        AssetItemDTO asset = assetService.allocateAsset(request);
        return new ApiResponse<>("success", "Asset allocated successfully", asset);
    }

    // 5. Return Asset (HR & ADMIN ONLY)
    @PostMapping("/return")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<AssetItemDTO> returnAsset(@RequestBody ReturnAssetRequest request) {
        AssetItemDTO asset = assetService.returnAsset(request);
        return new ApiResponse<>("success", "Asset marked as returned", asset);
    }

    // 6. Delete Asset
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<Void> deleteAsset(@PathVariable Long id) {
        assetService.deleteAsset(id);
        return new ApiResponse<>("success", "Asset removed from inventory", null);
    }
}
