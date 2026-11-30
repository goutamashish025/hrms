package org.example.hrms.repository;

import org.example.hrms.model.CompanyAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyAssetRepository extends JpaRepository<CompanyAsset, Long> {

    Optional<CompanyAsset> findByAssetTag(String assetTag);

    List<CompanyAsset> findByAssignedToId(Long employeeId);

    List<CompanyAsset> findByStatus(String status);

    @Query("SELECT a FROM CompanyAsset a WHERE " +
           "(:category IS NULL OR :category = '' OR a.category = :category) AND " +
           "(:status IS NULL OR :status = '' OR a.status = :status) " +
           "ORDER BY a.assetTag ASC")
    List<CompanyAsset> filterAssets(@Param("category") String category, @Param("status") String status);
}
