package com.credfit.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.credfit.dto.ConsentRequest;
import com.credfit.entity.ConsentRecord;
import com.credfit.service.ConsentService;

@RestController
@RequestMapping("/api/consent")
public class ConsentController {

    @Autowired
    private ConsentService consentService;

    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveConsent(
            @RequestBody ConsentRequest request) {

        Map<String, Object> response = new HashMap<String, Object>();

        try {

            ConsentRecord consent =
                    consentService.saveConsent(request);

            response.put("status", "SUCCESS");
            response.put("message", "Consent saved successfully.");
            response.put("consentId", consent.getConsentId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put("status", "ERROR");
            response.put("message", e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }
}
