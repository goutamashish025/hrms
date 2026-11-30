package org.example.hrms.repository;

import org.example.hrms.model.CompanyAnnouncement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyAnnouncementRepository extends JpaRepository<CompanyAnnouncement, Long> {

    List<CompanyAnnouncement> findAllByOrderByPinnedDescPublishedAtDesc();

    List<CompanyAnnouncement> findByCategoryOrderByPublishedAtDesc(String category);
}
