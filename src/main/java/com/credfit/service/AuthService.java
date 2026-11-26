package com.credfit.service;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.credfit.entity.OtpVerification;
import com.credfit.entity.User;
import com.credfit.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import com.credfit.repository.OtpVerificationRepository;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private OtpVerificationRepository otpVerificationRepository;

    // Register a new user
    public Long registerUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User details are required");
        }

        if (user.getFirstName() == null
                || user.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }

        if (user.getMobileNumber() == null
                || user.getMobileNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Mobile number is required");
        }

        // Check whether mobile number is already registered
        Optional<User> existingUser =
                userRepository.findByMobileNumber(user.getMobileNumber());

        if (existingUser.isPresent()) {
            throw new IllegalArgumentException(
                    "Mobile number is already registered");
        }

        // Set default account status
        user.setAccountStatus("ACTIVE");

        // Save user details
        User savedUser = userRepository.save(user);

        return savedUser.getUserId();
    }

    // Find user using mobile number
    public User getUserByMobileNumber(String mobileNumber) {

        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Mobile number is required");
        }

        return userRepository.findByMobileNumber(mobileNumber)
                .orElse(null);
    }

    // Find user using user ID
    public User getUserById(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        return userRepository.findById(userId)
                .orElse(null);
    }
    
    @Transactional
    public String verifyOtp(String mobileNumber, String otp) {

        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Mobile number is required");
        }

        if (otp == null || otp.trim().isEmpty()) {
            throw new IllegalArgumentException("OTP is required");
        }

        // Find the latest OTP record
        OtpVerification otpVerification = otpVerificationRepository.findFirstByMobileNumberOrderByCreatedAtDesc(mobileNumber)
                        .orElseThrow(() ->
                                new IllegalArgumentException("OTP not found"));

        // Check whether OTP is already verified
        if (otpVerification.getVerifiedAt() != null) {
            throw new IllegalArgumentException("OTP already verified");
        }

        // Check OTP expiry
        if (otpVerification.getExpiresAt() == null
                || otpVerification.getExpiresAt().getTime()
                        < System.currentTimeMillis()) {

            throw new IllegalArgumentException("OTP has expired");
        }

        // Check OTP correctness
        if (!otpVerification.getOtp().equals(otp)) {

            Integer attempts = otpVerification.getAttemptCount();

            otpVerification.setAttemptCount(
                    attempts == null ? 1 : attempts + 1);

            otpVerificationRepository.save(otpVerification);

            throw new IllegalArgumentException("Invalid OTP");
        }

        // Mark OTP as verified
        otpVerification.setVerifiedAt(
                new java.sql.Timestamp(System.currentTimeMillis()));

        otpVerificationRepository.save(otpVerification);

        return otpVerification.getPurpose();
    }
    
    @Transactional
    public User updateUserProfile(
            String mobileNumber,
            String firstName,
            String lastName,
            String pan,
            String email) {

        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Mobile number is required");
        }

        // Find existing user using verified mobile number
        User user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Update user details
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPan(pan);
        user.setEmail(email);
        user.setAccountStatus("Active");

        // Save updated user
        return userRepository.save(user);
    }
}
