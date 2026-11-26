//package com.credfit.repository;
//import java.util.List;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//import com.credfit.entity.CreditProfile;
//
//@Repository
//public interface CreditProfileRepository
//        extends JpaRepository<CreditProfile, Long> {
//
//	List<CreditProfile> findByUser_UserId(Long userId);
//
//}

package com.credfit.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.credfit.entity.CreditProfile;

@Repository
public interface CreditProfileRepository
        extends JpaRepository<CreditProfile, Long> {

    Optional<CreditProfile> findTopByUser_UserIdOrderByProfileIdDesc(
            Long userId
    );
}

