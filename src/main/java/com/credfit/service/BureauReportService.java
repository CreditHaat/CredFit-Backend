package com.credfit.service;

import java.sql.Timestamp;
import java.util.Map;
import java.util.Optional;

import org.json.JSONArray;
import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.credfit.dto.BureauFetchRequest;
import com.credfit.entity.BureauReport;
import com.credfit.entity.ConsentRecord;
import com.credfit.entity.User;
import com.credfit.repository.BureauReportRepository;
import com.credfit.repository.ConsentRecordRepository;
import com.credfit.repository.UserRepository;
import com.credfit.entity.CreditProfile;
import com.credfit.repository.CreditProfileRepository;

@Service
public class BureauReportService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ConsentRecordRepository consentRecordRepository;

    @Autowired
    private BureauReportRepository bureauReportRepository;
    
    @Autowired
    private CreditProfileRepository creditProfileRepository;
    
    @Autowired
    private CredFitScoreService credFitScoreService;

    private static final String HICREDIT_EXPERIAN_URL =
            "http://localhost/d2c/bearuefetchcredfit";


    // Validate bureau-fetch consent
    public ConsentRecord validateBureauConsent(Long userId) {

        Optional<ConsentRecord> consentOptional =
                consentRecordRepository
                .findFirstByUser_UserIdAndConsentTypeOrderByCapturedAtDesc(
                        userId, "BUREAU_ACCESS");

        if (!consentOptional.isPresent()) {
            throw new RuntimeException(
                    "Bureau fetch consent not found.");
        }

        ConsentRecord consent = consentOptional.get();

        if (!"GRANTED".equalsIgnoreCase(
                consent.getConsentStatus())) {

            throw new RuntimeException(
                    "User has not granted bureau fetch consent.");
        }

        if (consent.getWithdrawnAt() != null) {
            throw new RuntimeException(
                    "Bureau fetch consent has been withdrawn.");
        }

        return consent;
    }


    // Call HiCredit Experian API and calculate report summary
    public JSONObject fetchExperianReport(
            Long userId,
            BureauFetchRequest request,
            String ipAddress,
            Integer agentId,
            String agent,
            String token) {

        try {

            // Step 1: Validate consent
            ConsentRecord consent =
                    validateBureauConsent(userId);


            // Step 2: Get user
            User user = userRepository.findById(userId)
                    .orElseThrow(() ->
                            new RuntimeException("User not found."));


            // Step 3: Prepare HiCredit request
            JSONObject requestBody = new JSONObject();

//            requestBody.put(
//                    "Mobilenumber", request.getMobileNumber());
//
//            requestBody.put(
//                    "Firstname", request.getFirstName());
//
//            requestBody.put(
//                    "Lastname", request.getLastName());
//
//            requestBody.put(
//                    "Email", request.getEmail());
//
//            requestBody.put(
//                    "PAN", request.getPan());
            requestBody.put("Mobilenumber", user.getMobileNumber());
            requestBody.put("Firstname", user.getFirstName());
            requestBody.put("Lastname", user.getLastName());
            requestBody.put("Email", user.getEmail());
            requestBody.put("PAN", user.getPan());

            requestBody.put("agent_id", 1679080);
            requestBody.put("agent", "CredFit");
            requestBody.put("ip", ipAddress);


            // Step 4: Prepare headers
            HttpHeaders headers = new HttpHeaders();

            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("token", token);

            HttpEntity<String> entity =
                    new HttpEntity<String>(
                            requestBody.toString(), headers);


            // Step 5: Call HiCredit Experian API
            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<String> response =
                    restTemplate.postForEntity(
                            HICREDIT_EXPERIAN_URL,
                            entity,
                            String.class);


            // Step 6: Parse response
            if (response.getBody() == null
                    || response.getBody().trim().isEmpty()) {

                throw new RuntimeException(
                        "Empty response received from Experian API.");
            }

            JSONObject responseJson =
                    new JSONObject(response.getBody());


            // Step 7: Get INProfileResponse
            JSONObject profile =
                    responseJson.optJSONObject("INProfileResponse");


            // Step 8: Calculate Experian Score
            int experianScore = 0;
            boolean actualScoreFound = false;

            if (profile == null) {

                // Bureau data unavailable
                experianScore = 0;

            } else {

                JSONObject scoreObject =
                        profile.optJSONObject("SCORE");

                if (scoreObject == null
                        || !scoreObject.has("BureauScore")
                        || scoreObject.isNull("BureauScore")
                        || scoreObject.optString(
                                "BureauScore", "").trim().isEmpty()) {

                    // Profile exists but score is missing
//                    experianScore = 1000;
                	experianScore = 0;

                } else {

                    try {

                        experianScore = Integer.parseInt(
                                scoreObject.optString(
                                        "BureauScore").trim());

                        actualScoreFound = true;

                    } catch (NumberFormatException ex) {

//                        experianScore = 1000;
                    	experianScore = 0;
                    }
                }
            }


            // Step 9: Extract account details
            JSONObject caisAccount =
                    profile == null
                    ? null
                    : profile.optJSONObject("CAIS_Account");

            JSONArray accounts = new JSONArray();

            if (caisAccount != null) {

                Object accountData =
                        caisAccount.opt("CAIS_Account_DETAILS");

                if (accountData instanceof JSONArray) {

                    accounts = (JSONArray) accountData;

                } else if (accountData instanceof JSONObject) {

                    // Handle single account object
                    accounts.put(accountData);
                }
            }


            // Step 10: Calculate active accounts and outstanding
            int activeAccounts = 0;

            double totalOutstanding = 0.0;

            for (int i = 0; i < accounts.length(); i++) {

                JSONObject account =
                        accounts.optJSONObject(i);

                if (account == null) {
                    continue;
                }

                String dateClosedText =
                        getString(account, "Date_Closed");

                boolean active =
                        dateClosedText.isEmpty()
                        || "null".equalsIgnoreCase(dateClosedText);

                double currentBalance =
                        getNumber(account, "Current_Balance");

                if (active) {

                    activeAccounts++;

                    totalOutstanding += currentBalance;
                }
            }


            // Step 11: Calculate repayment history
            int repaymentTotalMonths = 0;

            int repaymentDelayedMonths = 0;

            String repaymentScore = "NA";

            for (int i = 0; i < accounts.length(); i++) {

                JSONObject account =
                        accounts.optJSONObject(i);

                if (account == null) {
                    continue;
                }

                Object historyData =
                        account.opt("CAIS_Account_History");

                JSONArray historyArray =
                        toJSONArray(historyData);

                for (int j = 0; j < historyArray.length(); j++) {

                    JSONObject history =
                            historyArray.optJSONObject(j);

                    if (history == null) {
                        continue;
                    }

                    Integer dpd =
                            getNullableInt(
                                    history, "Days_Past_Due");

                    // Ignore null or invalid DPD
                    if (dpd == null) {
                        continue;
                    }

                    repaymentTotalMonths++;

                    if (dpd > 0) {

                        repaymentDelayedMonths++;
                    }
                }
            }


            // Step 12: Calculate repayment percentage
            if (repaymentTotalMonths > 0) {

                int repaymentPercentage = (int) Math.round(
                        ((double) (
                                repaymentTotalMonths
                                - repaymentDelayedMonths)
                                / repaymentTotalMonths) * 100);

                repaymentScore =
                        String.valueOf(repaymentPercentage);
            }


            // Step 13: Prepare calculated summary
            JSONObject experianSummary = new JSONObject();

            experianSummary.put(
                    "experianScore", experianScore);

            experianSummary.put(
                    "activeAccounts", activeAccounts);

            experianSummary.put(
                    "totalOutstanding", totalOutstanding);

            experianSummary.put(
                    "repaymentTotalMonths", repaymentTotalMonths);

            experianSummary.put(
                    "repaymentDelayedMonths", repaymentDelayedMonths);

            experianSummary.put(
                    "repaymentScore", repaymentScore);

            experianSummary.put(
                    "bureauAvailable", profile != null);


            // Add summary to API response
            responseJson.put(
                    "experianSummary", experianSummary);
         // Step 14: Calculate custom CredFit score
//            Map<String, Object> credFitScore =
//                    credFitScoreService.calculateCredFitScore(
//                            responseJson,
//                            user);
//
//            // Add CredFit score and breakdown to API response
//            responseJson.put(
//                    "credFitScore",
//                    new JSONObject(credFitScore));

         // Step 14: Calculate Experian points only
         Map<String, Integer> experianPoints =
                 credFitScoreService.calculateExperianPoints(responseJson);

         // Calculate total Experian points
         int experianPointsTotal = 0;

         for (Integer point : experianPoints.values()) {
             experianPointsTotal += point;
         }



            // Step 14: Save report in CredFit database
            BureauReport bureauReport = new BureauReport();

            bureauReport.setUser(user);

            bureauReport.setConsentRecord(consent);

            bureauReport.setBureauName("EXPERIAN");

            bureauReport.setBureauScore(experianScore);

            // Save original Experian response
            if (actualScoreFound) {

                bureauReport.setReportStatus("FETCHED");

            } else {

                bureauReport.setReportStatus("FALLBACK_SCORE");
            }

            bureauReport.setFetchedAt(
                    new Timestamp(System.currentTimeMillis()));

            bureauReportRepository.save(bureauReport);

         // Step 15: Save Experian points in credit_profiles

         CreditProfile creditProfile =
                 creditProfileRepository
                 .findTopByUser_UserIdOrderByProfileIdDesc(userId)
                 .orElse(new CreditProfile());

         // Set user and bureau report
         creditProfile.setUser(user);
         creditProfile.setBureauReport(bureauReport);

         // Save Experian points total
         creditProfile.setCredfitScore(experianPointsTotal);

         // Maximum score
         creditProfile.setScoreMax(800);

         // Personal details are still pending
         creditProfile.setAssessmentStatus("PENDING_PERSONAL_DETAILS");

         // Save or update existing profile
         creditProfileRepository.save(creditProfile);



            // Step 15: Add credit score to API response
            responseJson.put(
                    "creditProfile", experianScore);

            return responseJson;

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException(
                    "Unable to fetch Experian report: "
                    + e.getMessage(), e);
        }
    }


    // Helper: Convert JSONArray or JSONObject into JSONArray
    private JSONArray toJSONArray(Object data) {

        if (data instanceof JSONArray) {

            return (JSONArray) data;

        } else if (data instanceof JSONObject) {

            JSONArray array = new JSONArray();

            array.put(data);

            return array;
        }

        return new JSONArray();
    }


    // Helper: Get String safely
    private String getString(
            JSONObject object, String key) {

        if (object == null
                || !object.has(key)
                || object.isNull(key)) {

            return "";
        }

        return object.optString(key, "").trim();
    }


    // Helper: Get numeric value safely
    private double getNumber(
            JSONObject object, String key) {

        if (object == null
                || !object.has(key)
                || object.isNull(key)) {

            return 0.0;
        }

        try {

            Object value = object.get(key);

            if (value instanceof Number) {

                return ((Number) value).doubleValue();
            }

            String text = String.valueOf(value).trim();

            if (text.isEmpty()
                    || "null".equalsIgnoreCase(text)) {

                return 0.0;
            }

            return Double.parseDouble(text);

        } catch (Exception e) {

            return 0.0;
        }
    }


    // Helper: Get nullable integer for DPD
    private Integer getNullableInt(
            JSONObject object, String key) {

        if (object == null
                || !object.has(key)
                || object.isNull(key)) {

            return null;
        }

        try {

            Object value = object.get(key);

            if (value instanceof Number) {

                return ((Number) value).intValue();
            }

            String text = String.valueOf(value).trim();

            if (text.isEmpty()
                    || "null".equalsIgnoreCase(text)) {

                return null;
            }

            return (int) Double.parseDouble(text);

        } catch (Exception e) {

            return null;
        }
    }

}

