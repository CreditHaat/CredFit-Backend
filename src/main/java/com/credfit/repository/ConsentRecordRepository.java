//package com.credfit.repository;
//import java.util.List;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//import com.credfit.entity.ConsentRecord;
//
//@Repository
//public interface ConsentRecordRepository
//        extends JpaRepository<ConsentRecord, Long> {
//
//    List<ConsentRecord> findByUser_UserId(Long userId);
//
//}

package com.credfit.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.credfit.entity.ConsentRecord;

@Repository
public interface ConsentRecordRepository
        extends JpaRepository<ConsentRecord, Long> {

    List<ConsentRecord> findByUser_UserId(Long userId);

    Optional<ConsentRecord>
    findFirstByUser_UserIdAndConsentTypeOrderByCapturedAtDesc(
            Long userId, String consentType);
}

