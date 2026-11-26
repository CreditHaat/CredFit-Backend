package com.credfit.controller;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.credfit.service.OtpService;
import com.credfit.entity.User;
import com.credfit.service.AuthService;
import com.credfit.repository.UserRepository;
import com.credfit.dto.PersonalDetailsRequest;
import java.sql.Date;
import java.util.Map;

import com.credfit.entity.CreditProfile;
import com.credfit.repository.CreditProfileRepository;
import com.credfit.service.CredFitScoreService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private OtpService otpService;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CreditProfileRepository creditProfileRepository;

    @Autowired
    private CredFitScoreService credFitScoreService;

    // API: Send OTP
    @PostMapping("/send-otp")
    public String sendOtp(@RequestBody String requestBody) {

        try {
            JSONObject requestJson = new JSONObject(requestBody);

            String phone = requestJson.getString("mobileNumber");

            JSONObject response = otpService.sendOtp(phone);

            return response.toString();

        } catch (Exception e) {

            JSONObject errorResponse = new JSONObject();

            errorResponse.put("status", "ERROR");
            errorResponse.put("message", e.getMessage());

            return errorResponse.toString();
        }
    }
    
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestBody String requestBody) {

        try {

            JSONObject requestJson = new JSONObject(requestBody);

            String mobileNumber = requestJson.getString("mobileNumber");
            String otp = requestJson.getString("otp");

            String purpose = authService.verifyOtp(mobileNumber, otp);

            JSONObject response = new JSONObject();

            response.put("status", "SUCCESS");
            response.put("message", "OTP verified successfully.");
            response.put("purpose", purpose);

            return response.toString();

        } catch (Exception e) {

            JSONObject errorResponse = new JSONObject();

            errorResponse.put("status", "ERROR");
            errorResponse.put("message", e.getMessage());

            return errorResponse.toString();
        }
    }
    
    @PostMapping("/update-profile")
    public String updateProfile(@RequestBody String requestBody) {

        try {
            JSONObject requestJson = new JSONObject(requestBody);

            String mobileNumber = requestJson.getString("mobileNumber");
            String firstName = requestJson.getString("firstName");
            String lastName = requestJson.optString("lastName", null);
            String pan = requestJson.optString("pan", null);
            String email = requestJson.optString("email", null);

            User user = authService.updateUserProfile(
                    mobileNumber,
                    firstName,
                    lastName,
                    pan,
                    email
            );

            JSONObject response = new JSONObject();
            response.put("status", "SUCCESS");
            response.put("message", "User details saved successfully.");
            response.put("userId", user.getUserId());

            return response.toString();

        } catch (Exception e) {

            JSONObject errorResponse = new JSONObject();
            errorResponse.put("status", "ERROR");
            errorResponse.put("message", e.getMessage());

            return errorResponse.toString();
        }
    }
    
 // API: Get user profile
    @GetMapping("/profile")
    public String getUserProfile(
            @RequestParam("mobileNumber") String mobileNumber) {

        try {

            User user = userRepository.findByMobileNumber(mobileNumber)
                    .orElseThrow(() ->
                            new RuntimeException("User not found."));

            JSONObject response = new JSONObject();

            response.put("status", "SUCCESS");
            response.put("userId", user.getUserId());
            response.put("mobileNumber", user.getMobileNumber());
            response.put("firstName", user.getFirstName());
            response.put("lastName", user.getLastName());
            response.put("pan", user.getPan());
            response.put("email", user.getEmail());

            return response.toString();

        } catch (Exception e) {

            JSONObject errorResponse = new JSONObject();

            errorResponse.put("status", "ERROR");
            errorResponse.put("message", e.getMessage());

            return errorResponse.toString();
        }
    }
    
 // API: Update user's personal details
//    @PostMapping("/update-personal-details")
//    public String updatePersonalDetails(
//            @RequestBody PersonalDetailsRequest request) {
//
//        try {
//
//            // 1. Find existing user using mobile number
//            User user = userRepository.findByMobileNumber(
//                    request.getMobileNumber())
//                    .orElseThrow(() ->
//                            new RuntimeException("User not found."));
//
//            // 2. Update personal details
//            user.setPincode(request.getPincode());
//            user.setSalary(request.getSalary());
//            user.setProfession(request.getProfession());
//            user.setPaymentType(request.getPaymentType());
//            user.setMaritalStatus(request.getMaritalStatus());
//
//            // Convert String DOB into SQL Date
//            user.setDob(Date.valueOf(request.getDob()));
//
//            user.setGender(request.getGender());
//
//            // 3. Save updated user
//            userRepository.save(user);
//
//            // 4. Success response
//            JSONObject response = new JSONObject();
//
//            response.put("status", "SUCCESS");
//            response.put("message", "Personal details saved successfully.");
//            response.put("userId", user.getUserId());
//
//            return response.toString();
//
//        } catch (Exception e) {
//
//            JSONObject errorResponse = new JSONObject();
//
//            errorResponse.put("status", "ERROR");
//            errorResponse.put("message", e.getMessage());
//
//            return errorResponse.toString();
//        }
//    }

@PostMapping("/update-personal-details")
public String updatePersonalDetails(
        @RequestBody PersonalDetailsRequest request) {

    try {

        // 1. Find existing user using mobile number
        User user = userRepository.findByMobileNumber(
                request.getMobileNumber())
                .orElseThrow(() ->
                        new RuntimeException("User not found."));

        // 2. Find existing CreditProfile
        CreditProfile creditProfile =
                creditProfileRepository
                .findTopByUser_UserIdOrderByProfileIdDesc(
                        user.getUserId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Credit profile not found. Please fetch Experian report first."));

        // 3. Check whether Experian points are available
        if (creditProfile.getCredfitScore() == null) {
            throw new RuntimeException(
                    "Experian points are not available.");
        }

        // Prevent adding personal points more than once
        if (!"PENDING_PERSONAL_DETAILS".equalsIgnoreCase(
                creditProfile.getAssessmentStatus())) {

            throw new RuntimeException(
                    "CredFit score has already been calculated or is not pending.");
        }

        // 4. Update personal details
        user.setPincode(request.getPincode());
        user.setSalary(request.getSalary());
        user.setProfession(request.getProfession());
        user.setPaymentType(request.getPaymentType());
        user.setMaritalStatus(request.getMaritalStatus());

        user.setDob(Date.valueOf(request.getDob()));

        user.setGender(request.getGender());

        // 5. Save updated user
        userRepository.save(user);

        // 6. Get previously saved Experian points total
        int experianPointsTotal =
                creditProfile.getCredfitScore();

        // 7. Calculate final CredFit score
        Map<String, Object> finalScoreResult =
                credFitScoreService.buildFinalCredFitScore(
                        experianPointsTotal,
                        user);

        // 8. Extract final score
        int finalScore =
                ((Number) finalScoreResult.get("rawScore"))
                .intValue();

        // 9. Update the SAME CreditProfile row
        creditProfile.setCredfitScore(finalScore);
        creditProfile.setScoreMax(800);
        creditProfile.setAssessmentStatus("COMPLETED");

        creditProfileRepository.save(creditProfile);

        // 10. Prepare response
        JSONObject response = new JSONObject();

        response.put("status", "SUCCESS");
        response.put(
                "message",
                "Personal details saved and CredFit score calculated successfully.");

        response.put("userId", user.getUserId());

        response.put(
                "credFitScore",
                new JSONObject(finalScoreResult));
        
        System.out.println("========== FINAL CRED FIT RESPONSE ==========");
        System.out.println(response.toString());
        System.out.println("==============================================");

        return response.toString();

    } catch (Exception e) {

        e.printStackTrace();

        JSONObject errorResponse = new JSONObject();

        errorResponse.put("status", "ERROR");
        errorResponse.put("message", e.getMessage());

        return errorResponse.toString();
    }
}

}
