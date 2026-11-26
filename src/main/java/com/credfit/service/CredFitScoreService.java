package com.credfit.service;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.credfit.entity.User;

@Service
public class CredFitScoreService {

	private static final int SCORE_OUT_OF = 800;

    private static final String[] UNSECURED_TYPES = {
        "61", "69", "71", "24", "5"
    };

    private static final String[] CREDIT_CARD_TYPES = {
    	    "10"
    	};

//    public Map<String, Object> calculateCredFitScore(
//            JSONObject experianResponse,
//            User user) {

//        Map<String, Integer> points = new LinkedHashMap<String, Integer>();
//        Map<String, Object> result = new LinkedHashMap<String, Object>();
//
//        if (experianResponse == null || user == null) {
//            result.put("credFitScore", 0);
//            result.put("scoreOutOf", SCORE_OUT_OF);
//            result.put("rawScore", 0);
//            result.put("scorePercentage", 0.0);
//            result.put("points", points);
//            return result;
//        }
//
//        JSONObject profile =
//                experianResponse.optJSONObject("INProfileResponse");
//
//        if (profile == null) {
//            profile = experianResponse;
//        }
//
//        JSONObject caisAccount =
//                profile.optJSONObject("CAIS_Account");
//
//        if (caisAccount == null) {
//            caisAccount = new JSONObject();
//        }
//
//        JSONObject caisSummary =
//                caisAccount.optJSONObject("CAIS_Summary");
//
//        JSONObject creditAccount = caisSummary == null
//                ? new JSONObject()
//                : caisSummary.optJSONObject("Credit_Account");
//
//        JSONArray accounts = getAccounts(profile);
//
//        // 1. Experian Bureau Score
//        calculateExperianScorePoints(profile, points);
//
//        // 2. Monthly Income
//        calculateIncomePoints(user, points);
//
//        // 3. Profession
//        calculateProfessionPoints(user, points);
//
//        // 4. Age
//        calculateAgePoints(user, points);
//        
//     // Gender
//        calculateGenderPoints(user, points);
//
//        // Marital Status
//        calculateMaritalStatusPoints(user, points);
//
//        // Payment Type
//        calculatePaymentTypePoints(user, points);
//
//        // Married-Age combined scoring
//        calculateMarriedAgePoints(user, points);
//
//        // 5. Active Accounts
//        int activeAccounts = countActiveAccounts(accounts);
//
//        points.put(
//                "ActiveAccounts",
//                calculateActiveAccountsPoints(activeAccounts));
//
//        // 6. Active Unsecured Loans
//        int activeUnsecuredLoans =
//                countActiveUnsecuredLoans(accounts);
//
//        points.put(
//                "ActiveUnsecuredLoans",
//                calculateActiveUnsecuredPoints(activeUnsecuredLoans));
//
//        // 7. New unsecured loans in 30 days
//        Date reportDate = parseReportDate(profile);
//
//        int unsecured30Days =
//                countNewUnsecuredLoans(accounts, 30, reportDate);
//
//        points.put(
//                "UnsecuredLoans_30D",
//                calculateUnsecured30DaysPoints(unsecured30Days));
//
//        // 8. New unsecured loans below Rs. 10,000 in 30 days
//        int smallLoans30Days =
//                countNewSmallUnsecuredLoans(accounts, 30, reportDate);
//
//        points.put(
//                "Under10KUnsecuredLoans_30D",
//                calculateUnder10k30DaysPoints(smallLoans30Days));
//
//        // 9. New unsecured loans below Rs. 10,000 in 90 days
//        int smallLoans90Days =
//                countNewSmallUnsecuredLoans(accounts, 90, reportDate);
//
//        points.put(
//                "Under10KUnsecuredLoans_90D",
//                calculateUnder10k90DaysPoints(smallLoans90Days));
//
//        // 10. DPD calculations
//        calculateDpdPoints(profile, points);
//
//        // 11. Credit History Vintage
//        calculateCreditVintagePoints(accounts,reportDate,points);
//
//        // 12. Total Overdue Amount
//        double totalOverdue = calculateTotalOverdue(accounts);
//
//        points.put(
//                "TotalOverdueAmount",
//                calculateOverduePoints(totalOverdue));
//
//        // 13. Credit Card Utilization
//        double ccUtilization =
//                calculateCreditCardUtilization(accounts);
//
//        points.put(
//                "CCUtilization",
//                calculateCCUtilizationPoints(ccUtilization));
//
//        // 14. Overall Credit Utilization
//        double overallUtilization =
//                calculateOverallUtilization(accounts);
//
//        points.put(
//                "OverallUtilization",
//                calculateOverallUtilizationPoints(
//                        overallUtilization));
//
//        // 15. Suit Filed / Written Off
//        points.put(
//                "SuitOrWriteOff",
//                calculateSuitOrWriteOffPoints(accounts));
//
//        // 16. Credit Enquiries
//        calculateEnquiryPoints(profile, points);
//
//        // Final raw score
//     long rawScore = 0;
//
//     for (Integer point : points.values()) {
//         rawScore += point;
//     }
//
//     // Calculate CredFit score percentage
//     double scorePercentage = Math.round(
//             (rawScore * 10000.0) / SCORE_OUT_OF
//     ) / 100.0;
//
//     result.put("rawScore", rawScore);
//     result.put("credFitScore", rawScore);
//     result.put("scoreOutOf", SCORE_OUT_OF);
//     result.put("scorePercentage", scorePercentage);
//     result.put("points", points);
//
//     return result;
    	
//    }
    
    // ---------------------------------------------------------
    // 1. CALCULATE EXPERIAN POINTS ONLY
    // ---------------------------------------------------------

    public Map<String, Integer> calculateExperianPoints(
            JSONObject experianResponse) {

        Map<String, Integer> points =
                new LinkedHashMap<String, Integer>();

        if (experianResponse == null) {
            return points;
        }

        JSONObject profile =
                experianResponse.optJSONObject("INProfileResponse");

        if (profile == null) {
            profile = experianResponse;
        }

        JSONArray accounts = getAccounts(profile);

        // 1. Experian Bureau Score
        calculateExperianScorePoints(profile, points);

        // 2. Active Accounts
        int activeAccounts = countActiveAccounts(accounts);

        points.put(
                "ActiveAccounts",
                calculateActiveAccountsPoints(activeAccounts));

        // 3. Active Unsecured Loans
        int activeUnsecuredLoans =
                countActiveUnsecuredLoans(accounts);

        points.put(
                "ActiveUnsecuredLoans",
                calculateActiveUnsecuredPoints(activeUnsecuredLoans));

        // 4. Report Date
        Date reportDate = parseReportDate(profile);

        // 5. New unsecured loans in 30 days
        int unsecured30Days =
                countNewUnsecuredLoans(accounts, 30, reportDate);

        points.put(
                "UnsecuredLoans_30D",
                calculateUnsecured30DaysPoints(unsecured30Days));

        // 6. Small unsecured loans in 30 days
        int smallLoans30Days =
                countNewSmallUnsecuredLoans(accounts, 30, reportDate);

        points.put(
                "Under10KUnsecuredLoans_30D",
                calculateUnder10k30DaysPoints(smallLoans30Days));

        // 7. Small unsecured loans in 90 days
        int smallLoans90Days =
                countNewSmallUnsecuredLoans(accounts, 90, reportDate);

        points.put(
                "Under10KUnsecuredLoans_90D",
                calculateUnder10k90DaysPoints(smallLoans90Days));

        // 8. DPD calculations
        calculateDpdPoints(profile, points);

        // 9. Credit History Vintage
        calculateCreditVintagePoints(
                accounts, reportDate, points);

        // 10. Total Overdue Amount
        double totalOverdue =
                calculateTotalOverdue(accounts);

        points.put(
                "TotalOverdueAmount",
                calculateOverduePoints(totalOverdue));

        // 11. Credit Card Utilization
        double ccUtilization =
                calculateCreditCardUtilization(accounts);

        points.put(
                "CCUtilization",
                calculateCCUtilizationPoints(ccUtilization));

        // 12. Overall Utilization
        double overallUtilization =
                calculateOverallUtilization(accounts);

        points.put(
                "OverallUtilization",
                calculateOverallUtilizationPoints(overallUtilization));

        // 13. Suit Filed / Written Off
        points.put(
                "SuitOrWriteOff",
                calculateSuitOrWriteOffPoints(accounts));

        // 14. Credit Enquiries
        calculateEnquiryPoints(profile, points);

        return points;
    }


    // ---------------------------------------------------------
    // 2. CALCULATE PERSONAL DETAILS POINTS ONLY
    // ---------------------------------------------------------

    public Map<String, Integer> calculatePersonalDetailsPoints(
            User user) {

        Map<String, Integer> points =
                new LinkedHashMap<String, Integer>();

        if (user == null) {
            return points;
        }

        // 1. Monthly Income
        calculateIncomePoints(user, points);

        // 2. Profession
        calculateProfessionPoints(user, points);

        // 3. Age
        calculateAgePoints(user, points);

        // 4. Gender
        calculateGenderPoints(user, points);

        // 5. Marital Status
        calculateMaritalStatusPoints(user, points);

        // 6. Payment Type
        calculatePaymentTypePoints(user, points);

        // 7. Married Age
        calculateMarriedAgePoints(user, points);

        return points;
    }


    // ---------------------------------------------------------
    // 3. BUILD FINAL CREDFIT SCORE
    // ---------------------------------------------------------

    public Map<String, Object> buildFinalCredFitScore(
            int experianPointsTotal,
            User user) {

        Map<String, Integer> personalPoints =
                calculatePersonalDetailsPoints(user);

        Map<String, Integer> finalPoints =
                new LinkedHashMap<String, Integer>();

        // Add total Experian points
        finalPoints.put(
                "ExperianPoints",
                experianPointsTotal);

        // Add personal details points
        finalPoints.putAll(personalPoints);

        // Calculate final score
        long rawScore = 0;

        for (Integer point : finalPoints.values()) {
            rawScore += point;
        }

        // Calculate percentage out of 800
//        double scorePercentage = Math.round(
//                (rawScore * 10000.0) / SCORE_OUT_OF
//        ) / 100.0;
        double scorePercentage = ((double) rawScore / SCORE_OUT_OF) * 100;

        Map<String, Object> result =
                new LinkedHashMap<String, Object>();

        result.put("rawScore", rawScore);
        result.put("credFitScore", rawScore);
        result.put("scoreOutOf", SCORE_OUT_OF);
        result.put("scorePercentage", scorePercentage);
        result.put("points", finalPoints);

        return result;
    }


    // ---------------------------------------------------------
    // EXPERIAN SCORE
    // ---------------------------------------------------------

private void calculateExperianScorePoints(
        JSONObject profile,
        Map<String, Integer> points) {

    JSONObject scoreObject =
            profile.optJSONObject("SCORE");

    int bureauScore = getInt(
            scoreObject, "BureauScore");

    // Missing or invalid Experian score = 800
    if (bureauScore < 0) {
        bureauScore = 800;
    }

    int value;

    if (bureauScore <= 0) {
        value = 70;
    } else if (bureauScore > 780) {
        value = 150;
    } else if (bureauScore > 720) {
        value = 135;
    } else if (bureauScore >= 700) {
        value = 120;
    } else if (bureauScore >= 670) {
        value = 105;
    } else if (bureauScore >= 650) {
        value = 90;
    } else {
        value = 75;
    }

    points.put("ExperianScore", value);
}


    // ---------------------------------------------------------
    // INCOME
    // ---------------------------------------------------------

    private void calculateIncomePoints(
            User user,
            Map<String, Integer> points) {

        BigDecimal salary = user.getSalary();

        double income = salary == null
                ? 0
                : salary.doubleValue();

        int value;

        if (income >= 100000) {
            value = 90;
        } else if (income >= 50000) {
            value = 60;
        } else if (income >= 25000) {
            value = 40;
        } else if (income >= 18000) {
            value = 20;
        } else {
            value = 10;
        }

        points.put("MonthlyIncome", value);
    }

    // ---------------------------------------------------------
    // PROFESSION
    // ---------------------------------------------------------

    private void calculateProfessionPoints(
            User user,
            Map<String, Integer> points) {

        String profession = user.getProfession();

        int value = 0;

        if (profession != null) {

            String normalized =
                    profession.trim().toLowerCase(Locale.ENGLISH);

            if (normalized.contains("salaried")) {
                value = 50;
            } else if (normalized.contains("self")
                    || normalized.contains("business")) {
                value = 30;
            }
        }

        points.put("Profession", value);
    }

    // ---------------------------------------------------------
    // AGE
    // ---------------------------------------------------------

    private void calculateAgePoints(
            User user,
            Map<String, Integer> points) {

        Date dob = user.getDob();

        int age = calculateAge(dob);

        int value = 0;

        if (age >= 26 && age <= 45) {
            value = 25;
        } else if ((age >= 18 && age <= 25)
                || (age >= 46 && age <= 60)) {
            value = 10;
        }

        points.put("Age", value);
    }

    private int calculateAge(Date dob) {

        if (dob == null) {
            return 0;
        }

        Calendar birth = Calendar.getInstance();
        birth.setTime(dob);

        Calendar today = Calendar.getInstance();

        int age = today.get(Calendar.YEAR)
                - birth.get(Calendar.YEAR);

        if (today.get(Calendar.DAY_OF_YEAR)
                < birth.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }

        return age;
    }

    // ---------------------------------------------------------
    // ACCOUNT EXTRACTION
    // ---------------------------------------------------------

    private JSONArray getAccounts(JSONObject profile) {

        JSONObject caisAccount =
                profile.optJSONObject("CAIS_Account");

        if (caisAccount == null) {
            return new JSONArray();
        }

        Object accountObject =
                caisAccount.opt("CAIS_Account_DETAILS");

        if (accountObject instanceof JSONArray) {
            return (JSONArray) accountObject;
        }

        if (accountObject instanceof JSONObject) {
            JSONArray array = new JSONArray();
            array.put(accountObject);
            return array;
        }

        return new JSONArray();
    }

    private int countActiveAccounts(JSONArray accounts) {

        int count = 0;

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account != null && isActiveAccount(account)) {
                count++;
            }
        }

        return count;
    }

    private int countActiveUnsecuredLoans(JSONArray accounts) {

        int count = 0;

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null || !isActiveAccount(account)) {
                continue;
            }

            String type = getString(account, "Account_Type");

            if (isUnsecuredType(type)) {
                count++;
            }
        }

        return count;
    }

    private boolean isActiveAccount(JSONObject account) {

        String closedDate = getString(account, "Date_Closed");

        // Account is active if Date_Closed is blank or null
        return closedDate == null;
    }

    private boolean isUnsecuredType(String type) {

        if (type == null) {
            return false;
        }

        for (String value : UNSECURED_TYPES) {
            if (value.equals(type.trim())) {
                return true;
            }
        }

        return false;
    }

    // ---------------------------------------------------------
    // ACTIVE ACCOUNT POINTS
    // ---------------------------------------------------------
    private int calculateActiveAccountsPoints(int count) {

        if (count >= 1 && count <= 4) {
            return 20;
        } else if (count >= 5 && count <= 8) {
            return 15;
        } else if (count >= 9 && count <= 10) {
            return 10;
        }

        return 5;
    }

    private int calculateActiveUnsecuredPoints(int count) {

        if (count == 0) {
            return 20;
        } else if (count <= 3) {
            return 15;
        } else if (count <= 7) {
            return 10;
        } else if (count <= 10) {
            return 5;
        }

        return 0;
    }

    // ---------------------------------------------------------
    // NEW UNSECURED LOANS
    // ---------------------------------------------------------
    private int countNewUnsecuredLoans(
            JSONArray accounts,
            int days,
            Date reportDate) {

        int count = 0;

        Date cutoff = getCutoffDate(days, reportDate);

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null) {
                continue;
            }

            if (!isUnsecuredType(
                    getString(account, "Account_Type"))) {
                continue;
            }

            Date openDate = parseExperianDate(
                    getString(account, "Open_Date"));

            if (openDate != null
                    && !openDate.before(cutoff)
                    && !openDate.after(reportDate)) {
                count++;
            }
        }

        return count;
    }

    private int countNewSmallUnsecuredLoans(
            JSONArray accounts,
            int days,
            Date reportDate) {

        int count = 0;

        Date cutoff = getCutoffDate(days, reportDate);

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null) {
                continue;
            }

            if (!isUnsecuredType(
                    getString(account, "Account_Type"))) {
                continue;
            }

            Date openDate = parseExperianDate(
                    getString(account, "Open_Date"));

            double amount = getNumber(
                    account,
                    "Highest_Credit_or_Original_Loan_Amount",
                    "Credit_Limit_Amount");

            if (openDate != null
                    && !openDate.before(cutoff)
                    && !openDate.after(reportDate)
                    && amount > 0
                    && amount < 10000) {
                count++;
            }
        }

        return count;
    }

    private Date getCutoffDate(int days, Date reportDate) {

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(reportDate);
        calendar.add(Calendar.DAY_OF_YEAR, -days);

        return calendar.getTime();
    }

    private int calculateUnsecured30DaysPoints(int count) {

        if (count == 0) {
            return 10;
        } else if (count <= 2) {
            return 7;
        } else if (count == 3) {
            return 5;
        }

        return 0;
    }

    private int calculateUnder10k30DaysPoints(int count) {

        if (count == 0) {
            return 10;
        } else if (count <= 2) {
            return 5;
        }

        return 0;
    }

    private int calculateUnder10k90DaysPoints(int count) {

        if (count == 0) {
            return 25;
        } else if (count <= 2) {
            return 20;
        } else if (count <= 4) {
            return 15;
        }

        return 0;
    }

    // ---------------------------------------------------------
    // DPD CALCULATIONS
    // ---------------------------------------------------------
    private void calculateDpdPoints(
            JSONObject profile,
            Map<String, Integer> points) {

        JSONArray accounts = getAccounts(profile);

        Date reportDate = parseReportDate(profile);

        Calendar reportCalendar = Calendar.getInstance();
        reportCalendar.setTime(reportDate);

        int reportYear = reportCalendar.get(Calendar.YEAR);
        int reportMonth = reportCalendar.get(Calendar.MONTH) + 1;

        int[] windows = {3, 6, 12, 24, 36};

        for (int window : windows) {

            int maxDpd = 0;
            int delayedMonths = 0;

            for (int i = 0; i < accounts.length(); i++) {

                JSONObject account = accounts.optJSONObject(i);

                if (account == null) {
                    continue;
                }

                JSONArray history = getHistory(account);

                for (int j = 0; j < history.length(); j++) {

                    JSONObject item = history.optJSONObject(j);

                    if (item == null) {
                        continue;
                    }

                    int month = getInt(item, "Month");
                    int year = getInt(item, "Year");
                    int dpd = getInt(item, "Days_Past_Due");

                    // Ignore invalid or missing history values
                    if (month < 1 || month > 12
                            || year <= 0 || dpd < 0) {
                        continue;
                    }

                    // Calculate difference in calendar months
                    int monthDifference =
                            (reportYear - year) * 12
                            + (reportMonth - month);

                    // Include current report month and requested window
                    if (monthDifference < 0
                            || monthDifference > window) {
                        continue;
                    }

                    if (dpd > maxDpd) {
                        maxDpd = dpd;
                    }

                    if (dpd > 0) {
                        delayedMonths++;
                    }
                }
            }

            points.put(
                    "MaxDPD_" + window + "M",
                    calculateMaxDpdPoints(maxDpd, window));

            if (window != 24) {
                points.put(
                        "DelayedMonths_" + window + "M",
                        calculateDelayedMonthsPoints(
                                delayedMonths, window));
            }
        }
    }

    private JSONArray getHistory(JSONObject account) {

        Object historyObject =
                account.opt("CAIS_Account_History");

        if (historyObject instanceof JSONArray) {
            return (JSONArray) historyObject;
        }

        if (historyObject instanceof JSONObject) {
            JSONArray array = new JSONArray();
            array.put(historyObject);
            return array;
        }

        return new JSONArray();
    }
    private int calculateMaxDpdPoints(int maxDpd, int months) {

        // 3 Months and 6 Months
        if (months == 3 || months == 6 || months == 12) {

            if (maxDpd == 0) {
                return 20;
            } else if (maxDpd <= 5) {
                return 10;
            } else if (maxDpd <= 10) {
                return 5;
            }

            return 0;
        }

        // 24 Months
        if (months == 24) {

            if (maxDpd == 0) {
                return 20;
            } else if (maxDpd <= 30) {
                return 10;
            } else if (maxDpd <= 60) {
                return 5;
            }

            return 0;
        }

        // 36 Months
        if (months == 36) {

            if (maxDpd == 0) {
                return 20;
            } else if (maxDpd <= 30) {
                return 15;
            } else if (maxDpd <= 60) {
                return 10;
            } else if (maxDpd <= 90) {
                return 5;
            }
        }

        return 0;
    }

    private int calculateDelayedMonthsPoints(
            int count,
            int months) {

        if (count == 0) {
            return 15;
        }

        if (months == 3) {
            return count == 1 ? 10 : 5;
        }

        if (months == 6) {
            return count <= 2 ? 10 : 5;
        }

        if (months == 12) {
            return count <= 3 ? 10 : 5;
        }

        if (months == 36) {
            return count <= 3 ? 10 : 5;
        }

        return 0;
    }

    // ---------------------------------------------------------
    // CREDIT HISTORY VINTAGE
    // ---------------------------------------------------------
    private void calculateCreditVintagePoints(
            JSONArray accounts,
            Date reportDate,
            Map<String, Integer> points) {

        Date oldestDate = null;

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null) {
                continue;
            }

            Date openDate = parseExperianDate(
                    getString(account, "Open_Date"));

            if (openDate != null
                    && !openDate.after(reportDate)
                    && (oldestDate == null
                    || openDate.before(oldestDate))) {

                oldestDate = openDate;
            }
        }

        int months = 0;

        if (oldestDate != null) {

            Calendar start = Calendar.getInstance();
            start.setTime(oldestDate);

            Calendar end = Calendar.getInstance();
            end.setTime(reportDate);

            months = (end.get(Calendar.YEAR)
                    - start.get(Calendar.YEAR)) * 12;

            months += end.get(Calendar.MONTH)
                    - start.get(Calendar.MONTH);

            // Count only completed months
            if (end.get(Calendar.DAY_OF_MONTH)
                    < start.get(Calendar.DAY_OF_MONTH)) {
                months--;
            }

            if (months < 0) {
                months = 0;
            }
        }

        int value;

        if (months > 24) {
            value = 20;
        } else if (months >= 12) {
            value = 15;
        } else if (months >= 6) {
            value = 10;
        } else {
            value = 0;
        }

        points.put("CreditHistoryVintage", value);
    }

    // ---------------------------------------------------------
    // OVERDUE AMOUNT
    // ---------------------------------------------------------

    private double calculateTotalOverdue(JSONArray accounts) {

        double total = 0;

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null || !isActiveAccount(account)) {
                continue;
            }

            total += getNumber(
                    account, "Amount_Past_Due");
        }

        return total;
    }

    private int calculateOverduePoints(double overdue) {

        if (overdue <= 0) {
            return 20;
        } else if (overdue <= 2000) {
            return 15;
        } else if (overdue <= 5000) {
            return 10;
        }

        return -10;
    }

    // ---------------------------------------------------------
    // CREDIT UTILIZATION
    // ---------------------------------------------------------
    private double calculateCreditCardUtilization(
            JSONArray accounts) {

        double balance = 0;
        double limit = 0;

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null || !isActiveAccount(account)) {
                continue;
            }

            String type = getString(account, "Account_Type");

            if (!isCreditCardType(type)) {
                continue;
            }

            balance += getNumber(
                    account, "Current_Balance");

            double accountLimit = getNumber(
                    account, "Credit_Limit_Amount");

            if (accountLimit > 0) {
                limit += accountLimit;
            }
        }

        if (limit <= 0) {
            return 0;
        }

        return (balance / limit) * 100;
    }
    private double calculateOverallUtilization(
            JSONArray accounts) {

        double balance = 0;
        double limit = 0;

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null || !isActiveAccount(account)) {
                continue;
            }

            double accountBalance = getNumber(
                    account, "Current_Balance");

            double accountLimit = getNumber(
                    account,
                    "Credit_Limit_Amount",
                    "Highest_Credit_or_Original_Loan_Amount");

            // Add balance of every active account
            balance += accountBalance;

            if (accountLimit > 0) {
                limit += accountLimit;
            }
        }

        if (limit <= 0) {
            return 0;
        }

        return (balance / limit) * 100;
    }

    private boolean isCreditCardType(String type) {

        if (type == null) {
            return false;
        }

        for (String value : CREDIT_CARD_TYPES) {
            if (value.equals(type.trim())) {
                return true;
            }
        }

        return false;
    }

    private int calculateCCUtilizationPoints(double utilization) {

        if (utilization < 50) {
            return 10;
        } else if (utilization <= 75) {
            return 7;
        } else if (utilization <= 90) {
            return 5;
        }

        return 0;
    }

    private int calculateOverallUtilizationPoints(
            double utilization) {

        if (utilization < 30) {
            return 30;
        } else if (utilization <= 50) {
            return 25;
        } else if (utilization <= 70) {
            return 20;
        } else if (utilization <= 90) {
            return 10;
        }

        return 0;
    }

    // ---------------------------------------------------------
    // SUIT FILED / WRITTEN OFF
    // ---------------------------------------------------------
    private int calculateSuitOrWriteOffPoints(JSONArray accounts) {

        if (accounts == null || accounts.length() == 0) {
            return 0;
        }

        boolean hasUnknownStatus = false;

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null) {
                hasUnknownStatus = true;
                continue;
            }

            String status = getString(
                    account, "Written_off_Settled_Status");

            String suitStatus = getString(
                    account, "SuitFiled_WilfulDefault");

            // Written-off status
            if (status == null) {

                hasUnknownStatus = true;

            } else {

                try {
                    int writtenOffStatus = Integer.parseInt(status);

                    if (writtenOffStatus != 0
                            && writtenOffStatus != 99
                            && writtenOffStatus != 11
                            && writtenOffStatus != 12) {
                        return -50;
                    }

                } catch (NumberFormatException e) {
                    hasUnknownStatus = true;
                }
            }

            // Suit filed status
            if (suitStatus == null) {

                hasUnknownStatus = true;

            } else if (!"00".equals(suitStatus)) {
                return -50;
            }
        }

        if (hasUnknownStatus) {
            return 0;
        }

        return 50;
    }
    private boolean isNegativeStatus(String status) {

        if (status == null || status.trim().isEmpty()) {
            return false;
        }

        String value = status.trim();

        return !("00".equals(value)
                || "0".equals(value)
                || "NA".equalsIgnoreCase(value)
                || "N/A".equalsIgnoreCase(value));
    }

    private boolean hasPositiveAmount(String value) {

        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        try {
            return Double.parseDouble(value.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // ---------------------------------------------------------
    // ENQUIRIES
    // ---------------------------------------------------------
    private void calculateEnquiryPoints(
            JSONObject profile,
            Map<String, Integer> points) {

        JSONObject summary =
                profile.optJSONObject("TotalCAPS_Summary");

        if (summary == null) {
            summary = new JSONObject();
        }

        int enquiries30 = getInt(
                summary, "TotalCAPSLast30Days");

        int enquiries90 = getInt(
                summary, "TotalCAPSLast90Days");

        // Missing or invalid values should be treated as zero
        if (enquiries30 < 0) {
            enquiries30 = 0;
        }

        if (enquiries90 < 0) {
            enquiries90 = 0;
        }

        points.put(
                "Enquiries_30D",
                calculateEnquiry30Points(enquiries30));

        points.put(
                "Enquiries_90D",
                calculateEnquiry90Points(enquiries90));
    }

    private int calculateEnquiry30Points(int count) {

        if (count == 0) {
            return 25;
        } else if (count <= 5) {
            return 20;
        } else if (count <= 8) {
            return 0;
        }

        return -10;
    }

    private int calculateEnquiry90Points(int count) {

        if (count == 0) {
            return 25;
        } else if (count <= 8) {
            return 20;
        } else if (count <= 10) {
            return 0;
        }

        return -10;
    }

    // ---------------------------------------------------------
    // JSON HELPERS
    // ---------------------------------------------------------

    private String getString(
            JSONObject object,
            String key) {

        if (object == null || key == null
                || !object.has(key)
                || object.isNull(key)) {
            return null;
        }

        String value = String.valueOf(object.opt(key));

        if ("null".equalsIgnoreCase(value)
                || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    private int getInt(
            JSONObject object,
            String key) {

        if (object == null || key == null
                || !object.has(key)
                || object.isNull(key)) {
            return -1;
        }

        Object value = object.opt(key);

        try {
            return Integer.parseInt(
                    String.valueOf(value).trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private double getNumber(
            JSONObject object,
            String... keys) {

        if (object == null || keys == null) {
            return 0;
        }

        for (String key : keys) {

            if (!object.has(key) || object.isNull(key)) {
                continue;
            }

            Object value = object.opt(key);

            try {
                String number = String.valueOf(value)
                        .replace(",", "")
                        .trim();

                if (!number.isEmpty()
                        && !"null".equalsIgnoreCase(number)) {
                    return Double.parseDouble(number);
                }
            } catch (Exception e) {
                // Try the next available field.
            }
        }

        return 0;
    }

    private Date parseReportDate(JSONObject profile) {

        JSONObject header =
                profile.optJSONObject("Header");

        if (header == null) {
            return new Date();
        }

        String reportDate =
                getString(header, "ReportDate");

        Date parsed = parseExperianDate(reportDate);

        return parsed == null ? new Date() : parsed;
    }

    private Date parseExperianDate(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String[] formats = {
            "yyyyMMdd",
            "ddMMyyyy",
            "yyyy-MM-dd",
            "dd-MM-yyyy",
            "yyyy/MM/dd"
        };

        for (String format : formats) {

            SimpleDateFormat sdf =
                    new SimpleDateFormat(format);

            sdf.setLenient(false);

            try {
                return sdf.parse(value.trim());
            } catch (ParseException e) {
                // Try the next format.
            }
        }

        return null;
    }
    
    private void calculateGenderPoints(
            User user,
            Map<String, Integer> points) {

        int gender = getGenderCode(user.getGender());

        int value = 0;

        if (gender == 2) {
            value = 10;
        } else if (gender == 1) {
            value = 8;
        }

        points.put("Gender", value);
    }

    private void calculateMaritalStatusPoints(
            User user,
            Map<String, Integer> points) {

        int maritalStatus =
                getMaritalStatusCode(user.getMaritalStatus());

        int value;

        if (maritalStatus == 1) {
            value = 10;
        } else if (maritalStatus == 2) {
            value = 5;
        } else {
            value = 2;
        }

        points.put("MaritalStatus", value);
    }
    private int getGenderCode(String gender) {

        if (gender == null) {
            return 0;
        }

        String value = gender.trim().toLowerCase(Locale.ENGLISH);

        if ("1".equals(value) || "male".equals(value)) {
            return 1;
        }

        if ("2".equals(value) || "female".equals(value)) {
            return 2;
        }

        return 0;
    }

    private int getMaritalStatusCode(String maritalStatus) {

        if (maritalStatus == null) {
            return 0;
        }

        String value = maritalStatus.trim().toLowerCase(Locale.ENGLISH);

        if ("1".equals(value) || "married".equals(value)) {
            return 1;
        }

        if ("2".equals(value) || "single".equals(value)) {
            return 2;
        }

        return 0;
    }

    private void calculatePaymentTypePoints(
            User user,
            Map<String, Integer> points) {

        Integer paymentType = user.getPaymentType();

        int value = 0;

        if (paymentType != null) {
            if (paymentType == 0) {
                value = 30;
            } else if (paymentType == 1) {
                value = 10;
            } else if (paymentType == 2) {
                value = 0;
            }
        }

        points.put("PaymentType", value);
    }

    private void calculateMarriedAgePoints(
            User user,
            Map<String, Integer> points) {

    	int maritalStatus =
    	        getMaritalStatusCode(user.getMaritalStatus());

    	int gender =
    	        getGenderCode(user.getGender());

        int age = calculateAge(user.getDob());

        int value = 0;

        if (maritalStatus == 1) {

            if (gender == 1) {

                if (age < 23) {
                    value = -10;
                } else if (age <= 25) {
                    value = 5;
                } else {
                    value = 10;
                }

            } else if (gender == 2) {

                if (age < 21) {
                    value = -10;
                } else if (age <= 25) {
                    value = 5;
                } else {
                    value = 10;
                }
            }
        }

        points.put("MarriedAge", value);
    }

    private int parseInteger(String value) {

        if (value == null || value.trim().isEmpty()) {
            return 0;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
}

