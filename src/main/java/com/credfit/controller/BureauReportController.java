package com.credfit.controller;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.credfit.dto.BureauFetchRequest;
import com.credfit.entity.User;
import com.credfit.repository.UserRepository;
import com.credfit.service.BureauReportService;

@RestController
@RequestMapping("/api/bureau")
public class BureauReportController {

    @Autowired
    private BureauReportService bureauReportService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/fetch")
    public ResponseEntity<Map<String, Object>> fetchExperianReport(
            @RequestBody BureauFetchRequest request,
            HttpServletRequest httpRequest) {

        Map<String, Object> response = new HashMap<String, Object>();

        try {

            if (request.getMobileNumber() == null
                    || request.getMobileNumber().trim().isEmpty()) {
                throw new RuntimeException("Mobile number is required.");
            }

            // Find the registered user using mobile number
            User user = userRepository
                    .findByMobileNumber(request.getMobileNumber())
                    .orElseThrow(() ->
                            new RuntimeException("User not found."));

            // Get client IP
            String ipAddress = httpRequest.getRemoteAddr();

            // TODO: Load the actual token from backend configuration.
            String token = "Y3JlZGl0aGFhdHRlc3RzZXJ2ZXI=";

            JSONObject experianResponse =
                    bureauReportService.fetchExperianReport(
                            user.getUserId(),
                            request,
                            ipAddress,
                            1679080,
                            "CredFit",
                            token
                    );

            response.put("status", "SUCCESS");
            response.put("message", "Experian report fetched successfully.");
            response.put("data", experianResponse.toMap());

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            e.printStackTrace();

            response.put("status", "ERROR");
            response.put("message", e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }
}
