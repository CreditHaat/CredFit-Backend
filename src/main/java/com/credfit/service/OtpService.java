package com.credfit.service;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Optional;
import java.util.Random;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.credfit.entity.User;
import com.credfit.entity.OtpVerification;
import com.credfit.repository.UserRepository;
import com.credfit.repository.OtpVerificationRepository;

@Service
public class OtpService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OtpVerificationRepository otpVerificationRepository;


    // MAIN FUNCTION: CHECK USER AND SEND OTP
    @Transactional
    public JSONObject sendOtp(String phone) {

        try {

            // Step 1: Check whether mobile number exists
            Optional<User> existingUser = userRepository.findByMobileNumber(phone);

            User user;
            String purpose;

            if (existingUser.isPresent()) {

                user = existingUser.get();
                purpose = "LOGIN";

            } else {

                // Step 2: Create new user
                user = new User();
                user.setMobileNumber(phone);

                user = userRepository.save(user);

                purpose = "SIGNUP";
            }

            // Step 3: Generate OTP and send SMS
            String otp = generateAndSendOtp(phone);

            // Step 4: Save OTP in database
            saveOtpVerification(user, phone, otp, purpose);

            // Step 5: Prepare frontend response
            JSONObject result = new JSONObject();

            result.put("status", "SUCCESS");
            result.put("message", "OTP sent successfully.");
            result.put("purpose", purpose);

            return result;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to send OTP: " + e.getMessage(), e
            );
        }
    }


    // FUNCTION 1: GENERATE OTP AND SEND SMS
    private String generateAndSendOtp(String phone) {

        try {

            // Generate OTP (same as CreditHaat/AryseFin)
            Random random = new Random();

            String otp =
                    random.nextInt(90000) + 100000 + "";

            // SMS API URL
            String url = "https://bulksmsapi.vispl.in";

            HttpClient httpClient = HttpClients.createDefault();

            HttpPost httpPost = new HttpPost(url);

            // Create JSON request body
            JSONObject jsonBody = new JSONObject();

            jsonBody.put("username", "vibhuotp");
            jsonBody.put("password", "vib@1234");
            jsonBody.put("senderId", "CCSAVE");
            jsonBody.put("messageType", "text");
            jsonBody.put("ContentID", "1107174012303431109");
            jsonBody.put("EntityID", "1201161304403738311");

            JSONArray messages = new JSONArray();

            JSONObject messageObj = new JSONObject();

            messageObj.put("msisdn", phone);

//            messageObj.put(
//                    "messageText",
//                    "Dear Customer, OTP for your CredFit application is "
//                    + otp
//                    + ". Please don't share this OTP with anyone "
//                    + "for security reasons. -CredFit"
//            );
            messageObj.put("messageText", "Dear Customer, Your OTP is "+otp+". Please don't share this OTP with anyone for security reasons. -CreditHaat @app.credithaat.com #"+otp);

            messages.put(messageObj);

            jsonBody.put("message", messages);

            // Set JSON request body
            StringEntity entity = new StringEntity(jsonBody.toString());

            httpPost.setEntity(entity);

            httpPost.setHeader("Content-Type","application/json");

            // Execute HTTP request
            HttpResponse response = httpClient.execute(httpPost);

            String responseBody = EntityUtils.toString(response.getEntity());

            int statusCode = response.getStatusLine().getStatusCode();

            // Check HTTP response
            if (statusCode < 200 || statusCode >= 300) {

                throw new RuntimeException(
                        "SMS API HTTP error: " + statusCode
                );
            }

            return otp;

        } catch (Exception e) {

            throw new RuntimeException(
                    "OTP generation or SMS sending failed: "
                    + e.getMessage(), e
            );
        }
    }


    // FUNCTION 2: SAVE OTP IN DATABASE
    private void saveOtpVerification(
            User user,
            String phone,
            String otp,
            String purpose) {

        OtpVerification otpVerification = new OtpVerification();

        otpVerification.setUser(user);
        otpVerification.setMobileNumber(phone);
        otpVerification.setOtp(otp);
        otpVerification.setPurpose(purpose);
        otpVerification.setAttemptCount(0);

        // Set OTP expiry time to 10 minutes
        Calendar calendar = Calendar.getInstance();

        calendar.add(Calendar.MINUTE, 10);

        otpVerification.setExpiresAt(new Timestamp(calendar.getTimeInMillis()));

        // Save OTP record
        otpVerificationRepository.save(otpVerification);
    }
}
