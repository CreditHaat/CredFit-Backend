//package com.lsp.web.ONDCService;
//
//import java.lang.reflect.Field;
//import com.lsp.web.entity.CompanyMaster;
//import com.lsp.web.repository.CompanyMasterRepository;
//
//import java.util.Optional;
//import java.lang.reflect.Method;
//import java.text.NumberFormat;
//import java.time.LocalDate;
//import java.time.YearMonth;
//import java.time.Period;
//import java.time.format.DateTimeFormatter;
//import java.time.format.DateTimeParseException;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Locale;
//import java.util.Map;
//import java.util.Set;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.lsp.web.entity.UserBureauData;
//import com.lsp.web.entity.UserInfo;
//
//
//
//
//
//@Service
//
//
//public class CreditReportCalculationService {
//	
//	@Autowired
//	private CompanyMasterRepository companyMasterRepository;
//
//
//    private static final Set<Integer> UNSECURED_ACCOUNT_TYPES =
//            new HashSet<>(Arrays.asList(61, 69, 71, 24, 5));
//
//    private static final int CREDIT_CARD_ACCOUNT_TYPE = 10;
//
//    public Map<String, Object> calculateReport(
//            UserInfo userInfo,
//            UserBureauData bureauData) {
//    	
//    	
//
//        Map<String, Object> result = new LinkedHashMap<>();
//        Map<String, Integer> points = new LinkedHashMap<>();
//
//        try {
//            // --------------------------------------------------
//            // USER DETAILS
//            // --------------------------------------------------
//
//            String firstName = userInfo == null
//                    ? ""
//                    : safeString(userInfo.getFirstName());
//
//            String lastName = userInfo == null
//                    ? ""
//                    : safeString(userInfo.getLastName());
//
//            String fullName = (firstName + " " + lastName).trim();
//
//            result.put("userName", fullName);
//            result.put("mobileNumber",
//                    userInfo == null ? "" : safeString(userInfo.getMobileNumber()));
//            result.put("email",
//                    userInfo == null ? "" : safeString(userInfo.getEmail()));
//            result.put("dob",
//                    userInfo == null ? "" : safeString(userInfo.getDob()));
//            result.put("gender",
//                    userInfo == null ? null : userInfo.getGender());
//            result.put("employmentType",
//                    userInfo == null ? null : userInfo.getEmploymentType());
//            result.put("monthlyIncome",
//                    userInfo == null ? 0 : number(userInfo.getMonthlyIncome()));
//            result.put("loanAmount",
//                    userInfo == null ? 0 : number(userInfo.getLoanAmount()));
//            result.put("yoe",
//                    userInfo == null ? "" : safeString(userInfo.getYOE()));
////            result.put("reportDate", LocalDate.now().toString());
//
//            result.put("reportDate",
//                    LocalDate.now().format(
//                            DateTimeFormatter.ofPattern("dd-MM-yyyy")
//                    ));
//        	
//            JSONObject rootJson = extractExperianJson(bureauData);
//            
//            boolean bureauAvailable = rootJson != null
//                    && rootJson.optJSONObject("INProfileResponse") != null;
//            result.put("bureauAvailable", bureauAvailable);
//
//            JSONObject profile = rootJson == null
//                    ? null
//                    : rootJson.optJSONObject("INProfileResponse");
//
//            JSONObject scoreObject = profile == null
//                    ? null
//                    : profile.optJSONObject("SCORE");
//            
//            //--------------code added to give ntc points and fallback score if score is missing in bre data ----
//            int experianScore;
//
//            if (profile == null) {
//                // Experian data unavailable: NTC
//                experianScore = 0;
//            } else if (scoreObject == null
//                    || scoreObject.isNull("BureauScore")
//                    || !scoreObject.has("BureauScore")) {
//                // Profile available, but score missing/null
//                experianScore = 800;
//            } else {
//                // Actual Experian score
//                experianScore = scoreObject.optInt("BureauScore", 800);
//            }
//
//            result.put("experianScore", experianScore);
//            //--------code end here ---------------
//
////            int experianScore = scoreObject == null
////                    ? 0
////                    : scoreObject.optInt("BureauScore", 0);
//            
//
//
//            JSONObject caisAccount = profile == null
//                    ? null
//                    : profile.optJSONObject("CAIS_Account");
//
//            JSONArray accounts = caisAccount == null
//                    ? new JSONArray()
//                    : toJSONArray(caisAccount.opt("CAIS_Account_DETAILS"));
//            
//            JSONObject header = profile == null
//                    ? null
//                    : profile.optJSONObject("Header");
//
//            int reportDateValue = header == null
//                    ? 0
//                    : header.optInt("ReportDate", 0);
//
//            LocalDate reportDate = null;
//
//            if (reportDateValue > 0) {
//                try {
//                    reportDate = LocalDate.parse(
//                            String.format("%08d", reportDateValue),
//                            DateTimeFormatter.BASIC_ISO_DATE
//                    );
//                } catch (DateTimeParseException e) {
//                    reportDate = null;
//                }
//            }
//
//         // fall back for calculations 
//            
//            LocalDate calculationDate = reportDate != null
//                    ? reportDate
//                    : LocalDate.now();
//            
//            
//           // result.put("experianScore", experianScore);
//
//
//            // --------------------------------------------------
//            // ACCOUNT SUMMARY
//            // --------------------------------------------------
//
//            List<Map<String, Object>> activeTradelines = new ArrayList<>();
//            List<Map<String, Object>> inactiveTradelines = new ArrayList<>();
//
//            int activeAccounts = 0;
//            int activeUnsecuredLoans = 0;
//            int activeCreditCards = 0;
//            int totalAccounts = accounts.length();
//
//            int unsecuredLoansOpened30Days = 0;
//            int unsecuredLoansOpened90Days = 0;
//            int unsecuredLoansUnder10k30Days = 0;
//            int unsecuredLoansUnder10k90Days = 0;
//
//            double totalOutstanding = 0;
//            double totalAmountOverdue = 0;
//            double totalCreditLimit = 0;
//            double totalCCBalance = 0;
//            double totalCCLimit = 0;
//            double totalLoanOutstanding = 0;
//            double totalLoanOriginalAmount = 0;
//
////            LocalDate today = LocalDate.now();
//            LocalDate today = calculationDate; //----used for dpd calculations
//
//            // DPD summary
//            int maxDpd3M = 0;
//            int maxDpd6M = 0;
//            int maxDpd12M = 0;
//            int maxDpd24M = 0;
//            int maxDpd36M = 0;
//
//            int dpdCount3M = 0;
//            int dpdCount6M = 0;
//            int dpdCount12M = 0;
//            int dpdCount36M = 0;
//
//            boolean dpdHistoryAvailable = false;
//            LocalDate oldestAccountDate = null;
//
//            int writtenOffOrSettledAccounts = 0;
//            int suitFiledAccounts = 0;
//            double totalWrittenOffAmount = 0;
//            double totalSettlementAmount = 0;
//            
//            int repaymentTotalMonths = 0;
//            int repaymentDelayedMonths = 0;
//
//            for (int i = 0; i < accounts.length(); i++) {
//
//                JSONObject account = accounts.optJSONObject(i);
//
//                if (account == null) {
//                    continue;
//                }
//
//                int accountType = getInt(account, "Account_Type");
//                String accountTypeName = getAccountTypeName(accountType);
//
//                String dateOpenedText = getString(account, "Open_Date");
//                String dateClosedText = getString(account, "Date_Closed");
//
//                LocalDate dateOpened = parseDate(dateOpenedText);
//                boolean active = dateClosedText.isEmpty()
//                        || "null".equalsIgnoreCase(dateClosedText);
//
//                double currentBalance = getNumber(
//                        account, "Current_Balance");
//
//                double amountOverdue = getNumber(
//                        account, "Amount_Past_Due");
//
//                double creditLimit = getNumber(
//                        account,
//                        "Credit_Limit_Amount",
//                        "Highest_Credit_or_Original_Loan_Amount");
//
//                double originalAmount = getNumber(
//                        account,
//                        "Highest_Credit_or_Original_Loan_Amount",
//                        "Credit_Limit_Amount");
//
//                boolean unsecured =
//                        UNSECURED_ACCOUNT_TYPES.contains(accountType);
//
//                boolean creditCard =
//                        accountType == CREDIT_CARD_ACCOUNT_TYPE;
////                		CREDIT_CARD_ACCOUNT_TYPE.contains(accountType);
//
//                Map<String, Object> tradeline = new LinkedHashMap<>();
//                tradeline.put("accountType", accountType);
//                tradeline.put("accountTypeName", accountTypeName);
//                tradeline.put("securedStatus",
//                        unsecured ? "Unsecured" : "Secured/Other");
//                tradeline.put("active", active);
//                tradeline.put("dateOpened", dateOpenedText);
//                tradeline.put("dateClosed", dateClosedText);
//                tradeline.put("currentBalance", currentBalance);
//                tradeline.put("amountOverdue", amountOverdue);
//                tradeline.put("creditLimit", creditLimit);
//                tradeline.put("originalAmount", originalAmount);
//             // Formatted fields for Thymeleaf report display
//                tradeline.put("dateOpenedFormatted",
//                        formatDateDisplay(dateOpenedText));
//
//                tradeline.put("dateClosedFormatted",
//                        formatDateDisplay(dateClosedText));
//
//                tradeline.put("currentBalanceFormatted",
//                        formatIndianAmount(currentBalance));
//
//                tradeline.put("amountOverdueFormatted",
//                        formatIndianAmount(amountOverdue));
//
//                tradeline.put("creditLimitFormatted",
//                        formatIndianAmount(creditLimit));
//
//                tradeline.put("originalAmountFormatted",
//                        formatIndianAmount(originalAmount));
//                
//                tradeline.put("unsecured", unsecured);
//                tradeline.put("creditCard", creditCard);
//                tradeline.put("subscriberName",
//                        getString(account, "Subscriber_Name"));
//
//                if (active) {
//                    activeTradelines.add(tradeline);
//                    activeAccounts++;
//
//                    totalOutstanding += currentBalance;
//                    totalAmountOverdue += amountOverdue;
//                    totalCreditLimit += creditLimit;
//
//                    if (unsecured) {
//                        activeUnsecuredLoans++;
//                        totalLoanOutstanding += currentBalance;
//                        totalLoanOriginalAmount += originalAmount;
//                    }
//
//                    if (creditCard) {
//                        activeCreditCards++;
//                        totalCCBalance += currentBalance;
//                        totalCCLimit += creditLimit;
//                    }
//                } else {
//                    inactiveTradelines.add(tradeline);
//                }
//
//                if (dateOpened != null) {
//
//                    if (oldestAccountDate == null
//                            || dateOpened.isBefore(oldestAccountDate)) {
//                        oldestAccountDate = dateOpened;
//                    }
//
//                    long ageDays = java.time.temporal.ChronoUnit.DAYS
//                            .between(dateOpened, today);
//
//                    if (unsecured && ageDays >= 0 && ageDays <= 30) {
//                        unsecuredLoansOpened30Days++;
//
//                        if (originalAmount > 0 && originalAmount < 10000) {
//                            unsecuredLoansUnder10k30Days++;
//                        }
//                    }
//
//                    if (unsecured && ageDays >= 0 && ageDays <= 90) {
//                        unsecuredLoansOpened90Days++;
//
//                        if (originalAmount > 0 && originalAmount < 10000) {
//                            unsecuredLoansUnder10k90Days++;
//                        }
//                    }
//                }
//                
//
//                // Written-off / settled status
//                String writtenOffStatus = getString(
//                        account, "Written_off_Settled_Status");
//
//                String suitFiledStatus = getString(
//                        account, "SuitFiled_WilfulDefault");
//
//                double writtenOffAmount = getNumber(
//                        account,
//                        "Written_Off_Amt_Total",
//                        "Written_Off_Amt_Principal",
//                        "Original_Charge_Off_Amount");
//
//                double settlementAmount = getNumber(
//                        account, "Settlement_Amount");
//
//                totalWrittenOffAmount += writtenOffAmount;
//                totalSettlementAmount += settlementAmount;
//
//                if (isPositiveStatus(writtenOffStatus)
//                        || writtenOffAmount > 0
//                        || settlementAmount > 0) {
//                    writtenOffOrSettledAccounts++;
//                }
//
//                if (isPositiveStatus(suitFiledStatus)) {
//                    suitFiledAccounts++;
//                }
//
//                // DPD payment history
//                JSONArray history = toJSONArray(
//                        account.opt("CAIS_Account_History"));
//
//                for (int h = 0; h < history.length(); h++) {
//
//                    JSONObject historyRow = history.optJSONObject(h);
//
//                    if (historyRow == null) {
//                        continue;
//                    }
//
//                    Integer dpd = getNullableInt(
//                            historyRow, "Days_Past_Due");
//
//                    if (dpd == null) {
//                        continue;
//                    }
//                    
//                    //------------added code to count repayment ---------
//                    repaymentTotalMonths++;
//
//                    if (dpd > 0) {
//                        repaymentDelayedMonths++;
//                    }
//                    //------------------------------------------------
//
//                    LocalDate historyDate = parseHistoryDate(historyRow);
//
//                    if (historyDate == null) {
//                        continue;
//                    }
//
//                    dpdHistoryAvailable = true;
//
//                    long monthsAgo = java.time.temporal.ChronoUnit.MONTHS
//                            .between(
//                                    YearMonth.from(historyDate),
//                                    YearMonth.from(today));
//
//                    if (monthsAgo < 0) {
//                        continue;
//                    }
//
//                    if (monthsAgo <= 3) {
//                        maxDpd3M = Math.max(maxDpd3M, dpd);
//                        if (dpd > 0) dpdCount3M++;
//                    }
//
//                    if (monthsAgo <= 6) {
//                        maxDpd6M = Math.max(maxDpd6M, dpd);
//                        if (dpd > 0) dpdCount6M++;
//                    }
//
//                    if (monthsAgo <= 12) {
//                        maxDpd12M = Math.max(maxDpd12M, dpd);
//                        if (dpd > 0) dpdCount12M++;
//                    }
//
//                    if (monthsAgo <= 24) {
//                        maxDpd24M = Math.max(maxDpd24M, dpd);
//                    }
//
//                    if (monthsAgo <= 36) {
//                        maxDpd36M = Math.max(maxDpd36M, dpd);
//                        if (dpd > 0) dpdCount36M++;
//                    }
//                }
//            }
//            
//            
//         // --------------------------------------------------
//         // REPAYMENT SCORE
//         // --------------------------------------------------
//
//         String repaymentScoreStr = "NA";
//
//         if (repaymentTotalMonths > 0) {
//
//             int repaymentScore = (int) Math.round(
//                     ((double) (repaymentTotalMonths - repaymentDelayedMonths)
//                             / repaymentTotalMonths) * 100
//             );
//
//             repaymentScoreStr = String.valueOf(repaymentScore);
//         }
//
//         result.put("repaymentScore", repaymentScoreStr);
//         result.put("repaymentTotalMonths", repaymentTotalMonths);
//         result.put("repaymentDelayedMonths", repaymentDelayedMonths);
//
//            // --------------------------------------------------
//            // UTILIZATION
//            // --------------------------------------------------
//
//            double ccUtilization = totalCCLimit > 0
//                    ? totalCCBalance / totalCCLimit * 100
//                    : 0;
//
//            double overallUtilization = totalCreditLimit > 0
//                    ? totalOutstanding / totalCreditLimit * 100
//                    : 0;
//
//            double loanUtilization = totalLoanOriginalAmount > 0
//                    ? totalLoanOutstanding / totalLoanOriginalAmount
//                    : 0;
//
//            long bureauVintageMonths = oldestAccountDate == null
//                    ? 0
//                    : Math.max(0, Period.between(
//                            oldestAccountDate, today).toTotalMonths());
//
//            // --------------------------------------------------
//            // ENQUIRIES - TOTAL CAPS COUNTS
//            // --------------------------------------------------
//
//            JSONObject capsSummary = profile == null
//                    ? null
//                    : profile.optJSONObject("TotalCAPS_Summary");
//
//            int totalCAPSLast30Days = capsSummary == null
//                    ? 0
//                    : capsSummary.optInt("TotalCAPSLast30Days", 0);
//
//            int totalCAPSLast90Days = capsSummary == null
//                    ? 0
//                    : capsSummary.optInt("TotalCAPSLast90Days", 0);
//            
//
//            // --------------------------------------------------
//            // BRE POINTS
//            // --------------------------------------------------
//
//            points.put("experianScorePoints",
//                    calculateExperianScorePoints(experianScore));
//
//            points.put("monthlyIncomePoints",
//                    calculateMonthlyIncomePoints(
//                            userInfo == null
//                                    ? 0
//                                    : number(userInfo.getMonthlyIncome())));
//
//            points.put("employmentTypePoints",
//                    calculateEmploymentTypePoints(
//                            userInfo == null
//                                    ? null
//                                    : userInfo.getEmploymentType()));
//
//            int age = userInfo == null
//                    ? -1
//                    : calculateAge(userInfo.getDob());
//
//            points.put("agePoints", calculateAgePoints(age));
//
//           
//
//            int marriedAgePoints = calculateMarriedAgePoints(
//                    userInfo.getGender(),
//                    userInfo.getMaritalStatus(),
//                    age
//            );
//
//            points.put("marriedAgePoints", marriedAgePoints);
//
//            points.put("genderPoints",
//                    calculateGenderPoints(
//                            userInfo == null ? null : userInfo.getGender()));
//
//            points.put("maritalStatusPoints",
//                    calculateMaritalStatusPoints(
//                            userInfo == null
//                                    ? null
//                                    : userInfo.getMaritalStatus()));
//
//            points.put("paymentTypePoints",
//                    calculatePaymentTypePoints(
//                            userInfo == null
//                                    ? null
//                                    : userInfo.getPaymentType()));
//            
//            String companyName = userInfo != null
//                    ? userInfo.getCompanyName()
//                    : null;
//
//            int companyCategoryPoints =
//                    calculateCompanyCategoryPoints(companyName);
//
//            points.put("companyCategoryPoints", companyCategoryPoints);
//            
//
//            result.put("companyName",
//                    companyName != null ? companyName : "");
//
//            result.put("companyCategoryPoints", companyCategoryPoints);
//            
//            
//            int panVerifiedPoints = calculatePanVerifiedPoints(
//                    userInfo == null ? null : userInfo.getDigitapVerified()
//            );
//
//            points.put("panVerifiedPoints", panVerifiedPoints);
//
//            points.put("bureauVintagePoints",
//                    calculateVintagePoints(bureauVintageMonths));
//            
//
//            points.put("dpdMax3MPoints", getDpdMax3MPoints(maxDpd3M));
//            points.put("dpdMax6MPoints", getDpdMax6MPoints(maxDpd6M));
//            points.put("dpdMax12MPoints", getDpdMax12MPoints(maxDpd12M));
//            points.put("dpdMax24MPoints", getDpdMax24MPoints(maxDpd24M));
//            points.put("dpdMax36MPoints", getDpdMax36MPoints(maxDpd36M));
//
//            points.put("dpdCount3MPoints", getDpdCount3MPoints(dpdCount3M));
//            points.put("dpdCount6MPoints", getDpdCount6MPoints(dpdCount6M));
//            points.put("dpdCount12MPoints", getDpdCount12MPoints(dpdCount12M));
//            points.put("dpdCount36MPoints", getDpdCount36MPoints(dpdCount36M));
//
//            points.put("activeAccountsPoints",
//                    calculateActiveAccountsPoints(activeAccounts));
//
//            points.put("activeUnsecuredLoansPoints",
//                    calculateActiveUnsecuredPoints(activeUnsecuredLoans));
//
//            points.put("unsecuredLoans30DaysPoints",
//                    calculateUnsecured30DaysPoints(
//                            unsecuredLoansOpened30Days));
//
//            points.put("unsecuredLoansUnder10k30DaysPoints",
//                    calculateUnder10k30DaysPoints(
//                            unsecuredLoansUnder10k30Days));
//
//            points.put("unsecuredLoansUnder10k90DaysPoints",
//                    calculateUnder10k90DaysPoints(
//                            unsecuredLoansUnder10k90Days));
//
//            points.put("amountOverduePoints",
//                    calculateOverduePoints(totalAmountOverdue));
//
//            points.put("ccUtilizationPoints",
//                    calculateCCUtilizationPoints(ccUtilization));
//
//            points.put("overallUtilizationPoints",
//                    calculateOverallUtilizationPoints(overallUtilization));
//
////            points.put("loanUtilizationPoints",
////                    calculateLoanUtilizationPoints(loanUtilization));
//
//            // Suit filed / written-off: unknown status is not assumed valid.
//            int writtenOffPoints = calculateSuitFiledWrittenOffPoints(rootJson);
//            points.put("suitFiledWrittenOffPoints", writtenOffPoints);
//
//            // These are TOTAL CAPS enquiries, not unsecured-only enquiries.
//            points.put("enquiries30DaysPoints",
//                    getPointsFor30Days(totalCAPSLast30Days));
//
//            points.put("enquiries90DaysPoints",
//                    getPointsFor90Days(totalCAPSLast90Days));
//            
//         // Bureau data nahi hai to bureau-based sab points 0
//            if (!bureauAvailable) {
//                for (String key : Arrays.asList(
//                        "experianScorePoints",
//                        "bureauVintagePoints",
//                        "dpdMax3MPoints", "dpdMax6MPoints", "dpdMax12MPoints",
//                        "dpdMax24MPoints", "dpdMax36MPoints",
//                        "dpdCount3MPoints", "dpdCount6MPoints",
//                        "dpdCount12MPoints", "dpdCount36MPoints",
//                        "activeAccountsPoints", "activeUnsecuredLoansPoints",
//                        "unsecuredLoans30DaysPoints",
//                        "unsecuredLoansUnder10k30DaysPoints",
//                        "unsecuredLoansUnder10k90DaysPoints",
//                        "amountOverduePoints", "ccUtilizationPoints",
//                        "overallUtilizationPoints", 
//                        //"loanUtilizationPoints",
//                        "suitFiledWrittenOffPoints",
//                        "enquiries30DaysPoints", "enquiries90DaysPoints")) {
//                    points.put(key, 0);
//                }
//            }
//
//            // --------------------------------------------------
//            // RESULT FOR THYMELEAF PDF
//            // --------------------------------------------------
//
//            result.put("activeTradelines", activeTradelines);
//            result.put("inactiveTradelines", inactiveTradelines);
//
//            result.put("activeAccounts", activeAccounts);
//            result.put("activeUnsecuredLoans", activeUnsecuredLoans);
//            result.put("activeCreditCards", activeCreditCards);
//            result.put("totalAccounts", totalAccounts);
//
//            result.put("totalOutstanding", totalOutstanding);
//            result.put("totalAmountOverdue", totalAmountOverdue);
//            result.put("totalCreditLimit", totalCreditLimit);
//            result.put("totalCCBalance", totalCCBalance);
//            result.put("totalCCLimit", totalCCLimit);
//            result.put("totalLoanOutstanding", totalLoanOutstanding);
//            result.put("totalLoanOriginalAmount", totalLoanOriginalAmount);
//
//            result.put("unsecuredLoansOpened30Days",
//                    unsecuredLoansOpened30Days);
//            result.put("unsecuredLoansOpened90Days",
//                    unsecuredLoansOpened90Days);
//            result.put("unsecuredLoansUnder10k30Days",
//                    unsecuredLoansUnder10k30Days);
//            result.put("unsecuredLoansUnder10k90Days",
//                    unsecuredLoansUnder10k90Days);
//
//            result.put("ccUtilization", ccUtilization);
//            result.put("overallUtilization", overallUtilization);
//          //  result.put("loanUtilization", loanUtilization);
//            result.put("bureauVintageMonths", bureauVintageMonths);
//
//            result.put("maxDpd3M", maxDpd3M);
//            result.put("maxDpd6M", maxDpd6M);
//            result.put("maxDpd12M", maxDpd12M);
//            result.put("maxDpd24M", maxDpd24M);
//            result.put("maxDpd36M", maxDpd36M);
//
//            result.put("dpdCount3M", dpdCount3M);
//            result.put("dpdCount6M", dpdCount6M);
//            result.put("dpdCount12M", dpdCount12M);
//            result.put("dpdCount36M", dpdCount36M);
//            result.put("dpdHistoryAvailable", dpdHistoryAvailable);
//
//            result.put("writtenOffOrSettledAccounts",
//                    writtenOffOrSettledAccounts);
//            result.put("suitFiledAccounts", suitFiledAccounts);
//            result.put("totalWrittenOffAmount", totalWrittenOffAmount);
//            result.put("totalSettlementAmount", totalSettlementAmount);
//
//            result.put("totalCAPSLast30Days", totalCAPSLast30Days);
//            result.put("totalCAPSLast90Days", totalCAPSLast90Days);
//
//            result.put("experianScorePercentage",
//                    Math.max(0, Math.min(100, experianScore / 900.0 * 100)));
//
//            result.putAll(points);
//            result.put("points", points);
//
//            long finalScore = points.values()
//                    .stream()
//                    .mapToLong(Integer::longValue)
//                    .sum();
//
//            
//         // --------------------------------------------------
//         // LOAN ELIGIBILITY CALCULATION
//         // --------------------------------------------------
//
//         // Maximum possible score based on the current BRE point rules.
//         // Update this value if your scoring rules change.
//            
////            final double MAX_BRE_SCORE = 810.0;
//            final double MAX_BRE_SCORE = 850.0;
//
//
//            double monthlyIncome = userInfo == null
//                    ? 0.0
//                    : number(userInfo.getMonthlyIncome());
//
//            // Prevent invalid negative income
//            monthlyIncome = Math.max(0.0, monthlyIncome);
//
//            // Probability calculation
//            double probabilityPercent =
//                    ((double) finalScore / MAX_BRE_SCORE) * 100.0;
//
//            // Keep probability between 0 and 100
//            probabilityPercent = Math.max(
//                    0.0,
//                    Math.min(probabilityPercent, 100.0)
//            );
//
//            double roundedProbability =
//                    Math.round(probabilityPercent * 100.0) / 100.0;
//
//            // Loan amount based on probability and monthly income
//            double approvedLoanAmount = 0.0;
//
//            if (probabilityPercent > 90) {
//
//                if (monthlyIncome <= 25000) {
//                    approvedLoanAmount = monthlyIncome * 5;
//                } else {
//                    approvedLoanAmount = monthlyIncome * 10;
//                }
//
//            } else if (probabilityPercent > 85) {
//
//                if (monthlyIncome <= 25000) {
//                    approvedLoanAmount = monthlyIncome * 4;
//                } else {
//                    approvedLoanAmount = monthlyIncome * 8;
//                }
//
//            } else if (probabilityPercent > 80) {
//
//                if (monthlyIncome <= 25000) {
//                    approvedLoanAmount = monthlyIncome * 3;
//                } else {
//                    approvedLoanAmount = monthlyIncome * 5;
//                }
//
//            } else {
//
//                approvedLoanAmount = monthlyIncome * 2;
//            }
//
//            long roundedLoanAmount = Math.round(approvedLoanAmount);
//
//            
//            
//            result.put("approvalProbability", roundedProbability);
//
//
////         result.put("approvalProbability", approvalProbability);
//         result.put("approvedLoanAmount", approvedLoanAmount);
//         result.put("monthlyIncome", monthlyIncome);
//         
//            result.put("finalScore", finalScore);
//            result.put("scoreRating", getScoreRating(finalScore));
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            result.put("error", "Unable to calculate credit report: "
//                    + e.getMessage());
//        }
//
//        return result;
//    }
//
//    // ==========================================================
//    // SUIT FILED / WRITTEN-OFF POINTS
//    // ==========================================================
//    
// // ==========================================================
// // SUIT FILED / WRITTEN-OFF POINTS
// // ==========================================================
//
// public int calculateSuitFiledWrittenOffPoints(JSONObject json) {
//
//     try {
//
//         if (json == null) return 0;
//
//         JSONObject profile = json.optJSONObject("INProfileResponse");
//         if (profile == null) return 0;
//
//         JSONObject caisAccount = profile.optJSONObject("CAIS_Account");
//         if (caisAccount == null) return 0;
//
//         JSONArray accountArray = toJSONArray(
//                 caisAccount.opt("CAIS_Account_DETAILS"));
//
//         if (accountArray.length() == 0) return 0;
//
//         Set<Integer> allowedStatuses =
//                 new HashSet<>(Arrays.asList(0, 99, 11, 12));
//
//         boolean unknownStatusFound = false;
//
//         for (int i = 0; i < accountArray.length(); i++) {
//
//             JSONObject account = accountArray.optJSONObject(i);
//
//             if (account == null) {
//                 unknownStatusFound = true;
//                 continue;
//             }
//
//             String writtenOffStatus = getString(
//                     account, "Written_off_Settled_Status");
//
//             String suitFiledStatus = getString(
//                     account, "SuitFiled_WilfulDefault");
//
//             // Written-off status check
//             if (writtenOffStatus.isEmpty()) {
//
//                 unknownStatusFound = true;
//
//             } else {
//
//                 try {
//                     int status = Integer.parseInt(writtenOffStatus);
//
//                     if (!allowedStatuses.contains(status)) {
//                         return -50;
//                     }
//
//                 } catch (NumberFormatException e) {
//                     unknownStatusFound = true;
//                 }
//             }
//
//             // Suit filed status check
//             if (suitFiledStatus.isEmpty()) {
//
//                 unknownStatusFound = true;
//
//             } else if (!"00".equalsIgnoreCase(suitFiledStatus)) {
//
//                 return -50;
//             }
//         }
//
//         // Missing status should not receive positive points
//         if (unknownStatusFound) {
//             return 0;
//         }
//
//         // Both conditions passed for all tradelines
//         return 50;
//
//     } catch (Exception e) {
//         e.printStackTrace();
//         return 0;
//     }
// }
//
//    // ==========================================================
//    // ENQUIRY POINTS
//    // ==========================================================
//
//    private int getPointsFor30Days(int totalCAPSLast30Days) {
//        if (totalCAPSLast30Days == 0) {
////            return 50;
//        	return 25;
//        } else if (totalCAPSLast30Days <= 5) {
//            return 20;
//        } else if (totalCAPSLast30Days <= 8) {
//            return 0;
//        } else {
//            return -10;
//        }
//    }
//
//    private int getPointsFor90Days(int totalCAPSLast90Days) {
//        if (totalCAPSLast90Days == 0) {
////            return 50;
//        	return 25;
//        } else if (totalCAPSLast90Days <= 8) {
//            return 20;
//        } else if (totalCAPSLast90Days <= 10) {
//            return 0;
//        } else {
//            return -10;
//        }
//    }
//
//    // ==========================================================
//    // USER BRE POINTS
//    // ==========================================================
//
//    private int calculateMonthlyIncomePoints(double income) {
////        if (income >= 100000) return 100;
//        if (income >= 100000) return 85;
//        if (income >= 50000) return 55;
//        if (income >= 25000) return 35;
//        if (income >= 18000) return 15;
//        return 5;
//    }
//
//    private int calculateEmploymentTypePoints(Integer type) {
//        if (type == null) return 0;
//
//        // UserInfo mapping: 1 Salaried, 2 Self Employment, 3 Business.
//        switch (type) {
//            case 1:
//                return 50;
//            case 2:
//            case 3:
//                return 30;
//            default:
//                return 0;
//        }
//    }
//
//    private int calculateAge(String dob) {
//        LocalDate birthDate = parseDate(dob);
//        if (birthDate == null) return -1;
//
//        int age = Period.between(birthDate, LocalDate.now()).getYears();
//        return age < 0 ? -1 : age;
//    }
//
//    private int calculateAgePoints(int age) {
//        if (age >= 26 && age <= 45) return 25;
//        if ((age >= 18 && age <= 25) || (age >= 46 && age <= 60)) {
//            return 10;
//        }
//        return 0;
//    }
//
//    private int calculateGenderPoints(Integer gender) {
//        if (gender == null) return 0;
//
//        // UserInfo mapping: 1 Male, 2 Female, 3 Other.
//        if (gender == 2) return 10;
//        if (gender == 1) return 8;
//        return 0;
//    }
//
//    private int calculateMaritalStatusPoints(Integer status) {
//        if (status == null) return 0;
//
//        // IMPORTANT: Verify these numeric codes against your application.
//        // This assumes 1 = Married, 2 = Unmarried.
//        if (status == 1) return 10;
//        if (status == 2) return 5;
//        return 2;
//    }
//
//    private int calculatePaymentTypePoints(Integer paymentType) {
//        if (paymentType == null) return 0;
//
//        // User mapping: 0 Cash, 1 Cheque, 2 Bank Transfer.
//        switch (paymentType) {
//            case 2:
//                return 30;
//            case 1:
//                return 10;
//            default:
//                return 0;
//        }
//    }
//
//    // ==========================================================
//    // EXPERIAN SCORE POINTS
//    // ==========================================================
//    
//    private int calculateExperianScorePoints(int score) {
////        if (score <= 0) return 250; // NTC / unavailable score
////        if (score > 780) return 500;
////        if (score > 720) return 475;
////        if (score >= 700) return 450;
////        if (score >= 670) return 425;
////        if (score >= 650) return 400;
////        return 375;
//    	 if (score <= 0) return 70; // NTC / unavailable score
//         if (score > 780) return 150;
//         if (score > 720) return 135;
//         if (score >= 700) return 120;
//         if (score >= 670) return 105;
//         if (score >= 650) return 90;
//         return 75;
//    }
//
//    
//    private int calculateVintagePoints(long months) {
//        if (months > 24) return 20;
//        if (months >= 12) return 15;
//        if (months >= 6) return 10;
//        return 0;
//    }
//
//    // ==========================================================
//    // DPD POINTS
//    // ==========================================================
//
//    private int getDpdMax3MPoints(int dpd) {
////        if (dpd == 0) return 50;
//        if (dpd == 0) return 20;
//        if (dpd <= 5) return 10;
//        if (dpd <= 10) return 5;
//        return 0;
//    }
//
//    private int getDpdMax6MPoints(int dpd) {
////        if (dpd == 0) return 50;
////        if (dpd == 0) return 30;
////        if (dpd <= 5) return 25;
////        if (dpd <= 10) return 10;
//    	if (dpd == 0) return 20;
//        if (dpd <= 5) return 10;
//        if (dpd <= 10) return 5;
//        return 0;
//    }
//
//    private int getDpdMax12MPoints(int dpd) {
////        if (dpd == 0) return 50;
////    	if (dpd == 0) return 30;
////        if (dpd <= 15) return 25;
////        if (dpd <= 30) return 10;
//    	if (dpd == 0) return 20;
//        if (dpd <= 15) return 10;
//        if (dpd <= 30) return 5;
//        return 0;
//    }
//
//    private int getDpdMax24MPoints(int dpd) {
////        if (dpd == 0) return 50;
////    	if (dpd == 0) return 30;
////        if (dpd <= 30) return 25;
////        if (dpd <= 60) return 10;
//    	if (dpd == 0) return 20;
//        if (dpd <= 30) return 10;
//        if (dpd <= 60) return 5;
//        return 0;
//    }
//
//    private int getDpdMax36MPoints(int dpd) {
////        if (dpd == 0) return 50;
////    	if (dpd == 0) return 30;
////        if (dpd <= 30) return 25;
////        if (dpd <= 60) return 10;
////        if (dpd <= 90) return 5;
//    	if (dpd == 0) return 20;
//    	if (dpd <= 30) return 15;
//        if (dpd <= 60) return 10;
//        if (dpd <= 90) return 5;
//        return 0;
//    }
//
//    private int getDpdCount3MPoints(int count) {
////    	if (count == 0) return 30;
////        if (count == 0) return 50;
//    	if (count == 0) return 15;
//
////        if (count == 1) return 25;
//        if (count == 1) return 10;
//
//        return 5;
//    }
//
//    private int getDpdCount6MPoints(int count) {
//        //if (count == 0) return 50;
////        if (count == 0) return 30;
////        if (count <= 2) return 25;
//    	if (count == 0) return 15;
//        if (count <= 2) return 10;
//        return 5;
//    }
//
//    private int getDpdCount12MPoints(int count) {
//       // if (count == 0) return 50;
////        if (count == 0) return 30;
////        if (count <= 3) return 25;
//    	if (count == 0) return 15;
//        if (count <= 3) return 10;
//        return 5;
//    }
//
//    private int getDpdCount36MPoints(int count) {
//       // if (count == 0) return 50;
////    	if (count == 0) return 30;
////        if (count <= 3) return 25;
//    	if (count == 0) return 15;
//        if (count <= 3) return 10;
//        return 5;
//    }
//
//    // ==========================================================
//    // LOAN / ACCOUNT POINTS
//    // ==========================================================
//
//    private int calculateActiveAccountsPoints(int count) {
////        if (count >= 1 && count <= 4) return 50;
////        if (count >= 1 && count <= 4) return 30;
////        if (count >= 5 && count <= 8) return 20;
////        if (count >= 9 && count <= 10) return 10;
//    	if (count >= 1 && count <= 4) return 20;
//        if (count >= 5 && count <= 8) return 15;
//        if (count >= 9 && count <= 10) return 10;
//        return 5;
//    }
//
//    private int calculateActiveUnsecuredPoints(int count) {
////        if (count == 0) return 50;
////        if (count == 0) return 30;
////
////        if (count >= 1 && count <= 3) return 25;
////        if (count >= 1 && count <= 3) return 25;
////        if (count >= 4 && count <= 7) return 15;
////        if (count >= 8 && count <= 10) return 5;
//    	if (count == 0) return 20;
//        if (count >= 1 && count <= 3) return 15;
//        if (count >= 4 && count <= 7) return 10;
//        if (count >= 8 && count <= 10) return 5;
//        return 0;
//    }
//
//
//    private int calculateUnsecured30DaysPoints(int count) {
////        if (count == 0) return 50;
////        if (count == 0) return 30;
////
////        if (count >= 1 && count <= 2) return 25;
//    	 if (count == 0) return 10;
//
//         if (count >= 1 && count <= 2) return 7;
//        if (count == 3) return 5;
//        return 0;
//    }
//
//    private int calculateUnder10k30DaysPoints(int count) {
////        if (count == 0) return 50;
////        if (count == 0) return 30;
////        if (count >= 1 && count <= 2) return 20;
//    	if (count == 0) return 10;
//        if (count >= 1 && count <= 2) return 5;
//        return 0;
//    }
//
//    private int calculateUnder10k90DaysPoints(int count) {
////        if (count == 0) return 50;
//        if (count == 0) return 25;
////        if (count >= 1 && count <= 2) return 30;
//        if (count >= 1 && count <= 2) return 20;
//        if (count >= 1 && count <= 4) return 15;
//        return 0;
//    }
//
//    private int calculateOverduePoints(double overdue) {
////        if (overdue <= 0) return 50;
////    	if (overdue <= 0) return 30;
////        if (overdue <= 2000) return 20;
////        if (overdue <= 5000) return 0;
//    	if (overdue <= 0) return 20;
//        if (overdue <= 2000) return 15;
//        if (overdue <= 5000) return 10;
//        return -10;
//    }
//
//    private int calculateCCUtilizationPoints(double utilization) {
////        if (utilization < 50) return 50;
////    	 if (utilization < 50) return 30;
////        if (utilization <= 75) return 20;
////        if (utilization <= 90) return 10;
//    	if (utilization < 50) return 10;
//        if (utilization <= 75) return 7;
//        if (utilization <= 90) return 5;
//        return 0;
//    }
//
//    private int calculateOverallUtilizationPoints(double utilization) {
////        if (utilization < 30) return 50;
////        if (utilization < 30) return 40;
////        if (utilization <= 50) return 30;
////        if (utilization <= 70) return 25;
////        if (utilization <= 90) return 10;
//    	if (utilization < 30) return 30;
//        if (utilization <= 50) return 25;
//        if (utilization <= 70) return 20;
//        if (utilization <= 90) return 10;
//        return 0;
//    }
//
//    private int calculateLoanUtilizationPoints(double ratio) {
//        if (ratio < 0) return 0;
//        if (ratio < 0.30) return 5;
//        if (ratio <= 0.50) return 3;
//        return 1;
//    }
//
//    // ==========================================================
//    // SCORE RATING
//    // ==========================================================
//
//    private String getScoreRating(long score) {
//        
//        if (score >= 750) return "Excellent";
//        if (score >= 700) return "Very Good";
//        if (score >= 650) return "Good";
//        if (score >= 600) return "Fair";
//        if (score >= 550) return "Poor";
//        return "Very Poor";
//    }
//
//    
//    
//    // ==========================================================
//    // JSON / REFLECTION HELPERS
//    // ==========================================================
//    
//    private JSONObject extractExperianJson(UserBureauData bureauData) {
//
//        if (bureauData == null) {
//            return null;
//        }
//
//        String responseContent = bureauData.getResponseContent();
//
//        if (responseContent == null || responseContent.trim().isEmpty()) {
//            return null;
//        }
//
//        return parseJson(responseContent);
//    }
//
//    private JSONObject parseJson(String text) {
//        if (text == null || text.trim().isEmpty()) return null;
//
//        try {
//            JSONObject object = new JSONObject(text);
//
//            if (object.has("INProfileResponse")) {
//                return object;
//            }
//
//            return null;
//
//        } catch (Exception e) {
//            return null;
//        }
//    }
//
//    private JSONArray toJSONArray(Object value) {
//        if (value == null || value == JSONObject.NULL) {
//            return new JSONArray();
//        }
//
//        if (value instanceof JSONArray) {
//            return (JSONArray) value;
//        }
//
//        if (value instanceof JSONObject) {
//            return new JSONArray().put(value);
//        }
//
//        return new JSONArray();
//    }
//
//    private String getString(JSONObject object, String... keys) {
//        if (object == null) return "";
//
//        for (String key : keys) {
//            Object value = object.opt(key);
//
//            if (value == null || value == JSONObject.NULL) {
//                continue;
//            }
//
//            String text = String.valueOf(value).trim();
//
//            if (!text.isEmpty() && !"null".equalsIgnoreCase(text)) {
//                return text;
//            }
//        }
//
//        return "";
//    }
//
//    private int getInt(JSONObject object, String... keys) {
//        String value = getString(object, keys);
//
//        if (value.isEmpty()) return 0;
//
//        try {
//            return (int) Double.parseDouble(value.replace(",", ""));
//        } catch (NumberFormatException e) {
//            return 0;
//        }
//    }
//
//    private Integer getNullableInt(JSONObject object, String... keys) {
//        String value = getString(object, keys);
//
//        if (value.isEmpty()) return null;
//
//        try {
//            return (int) Double.parseDouble(value.replace(",", ""));
//        } catch (NumberFormatException e) {
//            return null;
//        }
//    }
//
//    private double getNumber(JSONObject object, String... keys) {
//        String value = getString(object, keys);
//
//        if (value.isEmpty()) return 0;
//
//        try {
//            return Double.parseDouble(value.replace(",", ""));
//        } catch (NumberFormatException e) {
//            return 0;
//        }
//    }
//
//    private double number(Number value) {
//        return value == null ? 0 : value.doubleValue();
//    }
//
//    private String safeString(String value) {
//        return value == null ? "" : value.trim();
//    }
//
//    private boolean isPositiveStatus(String status) {
//        if (status == null || status.trim().isEmpty()) {
//            return false;
//        }
//
//        String value = status.trim().toUpperCase(Locale.ROOT);
//
//        return value.contains("WRITTEN")
//                || value.contains("SETTLED")
//                || value.contains("SUIT FILED")
//                || value.contains("WILFUL DEFAULT")
//                || value.contains("WILLFUL DEFAULT");
//    }
//
//    private LocalDate parseDate(String value) {
//        if (value == null || value.trim().isEmpty()) return null;
//
//        String date = value.trim();
//
//        List<DateTimeFormatter> formats = Arrays.asList(
//                DateTimeFormatter.ofPattern("yyyyMMdd"),
//                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
//                DateTimeFormatter.ofPattern("dd-MM-yyyy"),
//                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
//                DateTimeFormatter.ofPattern("yyyy/MM/dd")
//        );
//
//        for (DateTimeFormatter formatter : formats) {
//            try {
//                return LocalDate.parse(date, formatter);
//            } catch (DateTimeParseException ignored) {
//                // Try next format.
//            }
//        }
//
//        return null;
//    }
//
//    private LocalDate parseHistoryDate(JSONObject historyRow) {
//        int year = getInt(historyRow, "Year");
//        int month = getInt(historyRow, "Month");
//
//        if (year > 0 && month >= 1 && month <= 12) {
//            try {
//                return YearMonth.of(year, month).atDay(1);
//            } catch (Exception ignored) {
//                return null;
//            }
//        }
//
//        return parseDate(getString(historyRow, "Date"));
//    }
//    
//    private static final int[] PL_TYPES = {5,6,37,45,69};
//    private static final int[] AT_TYPES = {1,13,17,32,34,46};
//    private static final int[] BL_TYPES = {51,52,53,54,55,56,57,58,59,61,50};
//    private static final int[] GL_TYPES = {7,70};
//    private static final int[] EDL_TYPES = {8,47};
//    private static final int[] HL_TYPES = {2};
//    private static final int[] MF_TYPES = {40,41,42,43};
//    private static final int[] SSF_TYPES = {4,15};
//    private static final int[] CC_TYPES = {10,16,35,36};
//
//    
//    private String getAccountTypeName(int type) {
//
//        if (java.util.Arrays.stream(PL_TYPES).anyMatch(t -> t == type)) {
//            return "Personal Loan";
//        }
//        if (java.util.Arrays.stream(AT_TYPES).anyMatch(t -> t == type)) {
//            return "Auto Loan(Vehicle Loan)";
//        }
//
//        if (java.util.Arrays.stream(BL_TYPES).anyMatch(t -> t == type)) {
//            return "Business Loan";
//        }
//
//        if (java.util.Arrays.stream(GL_TYPES).anyMatch(t -> t == type)) {
//            return "Gold Loan";
//        }
//
//        if (java.util.Arrays.stream(HL_TYPES).anyMatch(t -> t == type)) {
//            return "Home Loan";
//        }
//        if (java.util.Arrays.stream(EDL_TYPES).anyMatch(t -> t == type)) {
//            return "Education Loan";
//        }
//        if (java.util.Arrays.stream(MF_TYPES).anyMatch(t -> t == type)) {
//            return "Microfinance Loan";
//        }
//        if (java.util.Arrays.stream(SSF_TYPES).anyMatch(t -> t == type)) {
//            return "Loan Against Shares/Securities/FD";
//        }
//        if (java.util.Arrays.stream(CC_TYPES).anyMatch(t -> t == type)) {
//            return "Credit Card";
//        }
//        if (type == 3) {
//            return "Property Loan";
//        }
//        if (type == 9) {
//            return "Professional Loan";
//        }
//        return "Other";
//    }
//    
// // ==========================================================
// // DATE FORMATTING: yyyyMMdd -> dd-MM-yyyy
// // ==========================================================
//
// private String formatDateDisplay(String value) {
//
//     if (value == null
//             || value.trim().isEmpty()
//             || "null".equalsIgnoreCase(value.trim())) {
//         return "-";
//     }
//
//     LocalDate parsedDate = parseDate(value);
//
//     if (parsedDate != null) {
//         return parsedDate.format(
//                 DateTimeFormatter.ofPattern("dd-MM-yyyy")
//         );
//     }
//
//     return value;
// }
//
// // ==========================================================
// // INDIAN AMOUNT FORMATTING
// // Example: 260000.0 -> ₹2,60,000
// // ==========================================================
//
// private String formatIndianAmount(double amount) {
//
//     NumberFormat formatter =
//             NumberFormat.getNumberInstance(new Locale("en", "IN"));
//
//     formatter.setMaximumFractionDigits(0);
//     formatter.setMinimumFractionDigits(0);
//
//     return formatter.format(amount);
// }
// 
// //--------points calculations based on marrital status +gender+age
// private int calculateMarriedAgePoints(
//	        Integer gender,
//	        Integer maritalStatus,
//	        int age) {
//
//	    if (gender == null || maritalStatus == null || age <= 0) {
//	        return 0;
//	    }
//
//	    // Apply the following scoring only to married users
//	    if (maritalStatus != 1) {
//	        return 0;
//	    }
//
//	    // Male + Married
//	    if (gender == 1) {
//	        if (age < 23) {
//	            return -10;
//	        } else if (age <= 25) {
//	            return 5;
//	        } else if (age > 25) {
//	            return 10;
//	        }
//	    }
//
//	    // Female + Married
//	    if (gender == 2) {
//	        if (age < 21) {
//	            return -10;
//	        } else if (age <= 25) {
//	            return 5;
//	        } else if (age > 25) {
//	            return 10;
//	        }
//	    }
//
//	    return 0;
//	}
// 
// //---------------pan verification points on digitap api response 
// private int calculatePanVerifiedPoints(Integer digitabFlag) {
//	    return digitabFlag != null && digitabFlag == 1 ? 20 : 0;
//	}
// 
//
// private int calculateCompanyCategoryPoints(String companyName) {
//
//	    if (companyName == null || companyName.trim().isEmpty()) {
//	        return 5;
//	    }
//
//	    Optional<CompanyMaster> companyOptional =
//	            companyMasterRepository.findByCompanyNameIgnoreCase(
//	                    companyName.trim()
//	            );
//
//	    if (companyOptional.isEmpty()) {
//	        return 5;
//	    }
//
//	    String category = companyOptional.get().getCategory();
//
//	    if (category == null || category.trim().isEmpty()) {
//	        return 5;
//	    }
//
//	    return switch (category) {
//	        case "PREMIUM" -> 50;
//	        case "PRIME"   -> 40;
//	        case "CAT A"   -> 35;
//	        case "CAT B"   -> 30;
//	        case "CAT C"   -> 25;
//	        case "CAT D"   -> 20;
//	        case "CAT E"   -> 15;
//	        default        -> 5;
//	    };
//	}
//
//}