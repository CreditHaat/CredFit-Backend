package com.credfit.entity;
import java.sql.Timestamp;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.util.List;
import javax.persistence.OneToMany;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "mobile_number", nullable = false, unique = true, length = 20)
    private String mobileNumber;

    @Column(name = "email", unique = true, length = 255)
    private String email;

    @Column(name = "pan", length = 10)
    private String pan;

    @Column(name = "account_status", length = 20)
    private String accountStatus;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Timestamp createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Timestamp updatedAt;
    
    @Column(name = "pincode", length = 6)
    private String pincode;

    @Column(name = "salary", precision = 12, scale = 2)
    private BigDecimal salary;

    @Column(name = "profession", length = 50)
    private String profession;
    
    @Column(name = "payment_type")
    private Integer paymentType;

    @Column(name = "marital_status", length = 20)
    private String maritalStatus;

    @Temporal(TemporalType.DATE)
    @Column(name = "dob")
    private Date dob;

    @Column(name = "gender", length = 30)
    private String gender;
    
    @OneToMany(mappedBy = "user")
    private List<OtpVerification> otpVerifications;
    
    @OneToMany(mappedBy = "user")
    private List<ConsentRecord> consentRecords;

    @OneToMany(mappedBy = "user")
    private List<BureauReport> bureauReports;

    @OneToMany(mappedBy = "user")
    private List<CreditProfile> creditProfiles;

    public User() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }
    
    public Integer getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(Integer paymentType) {
        this.paymentType = paymentType;
    }

    public String getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(String maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public List<OtpVerification> getOtpVerifications() {
        return otpVerifications;
    }

    public void setOtpVerifications(List<OtpVerification> otpVerifications) {
        this.otpVerifications = otpVerifications;
    }
    
    public List<ConsentRecord> getConsentRecords() {
        return consentRecords;
    }

    public void setConsentRecords(List<ConsentRecord> consentRecords) {
        this.consentRecords = consentRecords;
    }

    public List<BureauReport> getBureauReports() {
        return bureauReports;
    }

    public void setBureauReports(List<BureauReport> bureauReports) {
        this.bureauReports = bureauReports;
    }

    public List<CreditProfile> getCreditProfiles() {
        return creditProfiles;
    }

    public void setCreditProfiles(List<CreditProfile> creditProfiles) {
        this.creditProfiles = creditProfiles;
    }
}
