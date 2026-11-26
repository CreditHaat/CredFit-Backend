package com.credfit.service;

import java.sql.Timestamp;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.credfit.dto.ConsentRequest;
import com.credfit.entity.ConsentRecord;
import com.credfit.entity.User;
import com.credfit.repository.UserRepository;
import com.credfit.repository.ConsentRecordRepository;

@Service
public class ConsentService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ConsentRecordRepository consentRecordRepository;

    @Transactional
    public ConsentRecord saveConsent(ConsentRequest request) {

        // Validate mobile number
        if (request.getMobileNumber() == null
                || request.getMobileNumber().trim().isEmpty()) {
            throw new RuntimeException("Mobile number is required.");
        }

        // Find user using mobile number
        Optional<User> userOptional =
                userRepository.findByMobileNumber(
                        request.getMobileNumber());

        if (!userOptional.isPresent()) {
            throw new RuntimeException("User not found.");
        }

        User user = userOptional.get();

        // Create consent record
        ConsentRecord consent = new ConsentRecord();

        consent.setUser(user);
        consent.setConsentType("BUREAU_ACCESS");
        consent.setConsentStatus("GRANTED");
        consent.setCapturedAt(new Timestamp(System.currentTimeMillis()));

        // Save consent
        return consentRecordRepository.save(consent);
    }
}
