package com.credfit.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.credfit.entity.OtpVerification;

@Repository
public interface OtpVerificationRepository
        extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findFirstByMobileNumberAndPurposeOrderByCreatedAtDesc(
            String mobileNumber, String purpose);
    
    Optional<OtpVerification> findFirstByMobileNumberOrderByCreatedAtDesc(
            String mobileNumber);

}
