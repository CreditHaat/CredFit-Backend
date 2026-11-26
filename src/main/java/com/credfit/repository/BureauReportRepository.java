package com.credfit.repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.credfit.entity.BureauReport;

@Repository
public interface BureauReportRepository
        extends JpaRepository<BureauReport, Long> {

    List<BureauReport> findByUser_UserId(Long userId);
    
    // Get the latest bureau report for a user and bureau
    Optional<BureauReport>
    findFirstByUser_UserIdAndBureauNameOrderByFetchedAtDesc(
            Long userId, String bureauName);

}
