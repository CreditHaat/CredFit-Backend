package com.credfit.entity;
import java.sql.Timestamp;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import javax.persistence.ManyToOne;
import javax.persistence.JoinColumn;

@Entity
@Table(name = "consent_records")
public class ConsentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "consent_id")
    private Long consentId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "consent_type", nullable = false, length = 50)
    private String consentType;

    @Column(name = "consent_version", length = 30)
    private String consentVersion;

    @Column(name = "consent_status", nullable = false, length = 20)
    private String consentStatus;

    @CreationTimestamp
    @Column(name = "captured_at", updatable = false)
    private Timestamp capturedAt;

    @Column(name = "withdrawn_at")
    private Timestamp withdrawnAt;

    @Column(name = "request_ip", length = 45)
    private String requestIp;

    @Column(name = "terms_hash", length = 255)
    private String termsHash;

    public ConsentRecord() {
    }

    public Long getConsentId() {
        return consentId;
    }

    public void setConsentId(Long consentId) {
        this.consentId = consentId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getConsentType() {
        return consentType;
    }

    public void setConsentType(String consentType) {
        this.consentType = consentType;
    }

    public String getConsentVersion() {
        return consentVersion;
    }

    public void setConsentVersion(String consentVersion) {
        this.consentVersion = consentVersion;
    }

    public String getConsentStatus() {
        return consentStatus;
    }

    public void setConsentStatus(String consentStatus) {
        this.consentStatus = consentStatus;
    }

    public Timestamp getCapturedAt() {
        return capturedAt;
    }

    public void setCapturedAt(Timestamp capturedAt) {
        this.capturedAt = capturedAt;
    }

    public Timestamp getWithdrawnAt() {
        return withdrawnAt;
    }

    public void setWithdrawnAt(Timestamp withdrawnAt) {
        this.withdrawnAt = withdrawnAt;
    }

    public String getRequestIp() {
        return requestIp;
    }

    public void setRequestIp(String requestIp) {
        this.requestIp = requestIp;
    }

    public String getTermsHash() {
        return termsHash;
    }

    public void setTermsHash(String termsHash) {
        this.termsHash = termsHash;
    }
}
