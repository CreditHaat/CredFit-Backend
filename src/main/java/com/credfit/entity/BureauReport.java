package com.credfit.entity;
import java.sql.Timestamp;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "bureau_reports")
public class BureauReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long reportId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "consent_id", nullable = false)
    private ConsentRecord consentRecord;

    @Column(name = "bureau_name", nullable = false, length = 30)
    private String bureauName;

    @Column(name = "bureau_reference", length = 150)
    private String bureauReference;

    @Column(name = "bureau_score")
    private Integer bureauScore;

    @Column(name = "report_status", nullable = false, length = 30)
    private String reportStatus;

    @Column(name = "fetched_at")
    private Timestamp fetchedAt;

    @Column(name = "report_storage_key", length = 500)
    private String reportStorageKey;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Timestamp createdAt;

    public BureauReport() {
    }

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ConsentRecord getConsentRecord() {
        return consentRecord;
    }

    public void setConsentRecord(ConsentRecord consentRecord) {
        this.consentRecord = consentRecord;
    }

    public String getBureauName() {
        return bureauName;
    }

    public void setBureauName(String bureauName) {
        this.bureauName = bureauName;
    }

    public String getBureauReference() {
        return bureauReference;
    }

    public void setBureauReference(String bureauReference) {
        this.bureauReference = bureauReference;
    }

    public Integer getBureauScore() {
        return bureauScore;
    }

    public void setBureauScore(Integer bureauScore) {
        this.bureauScore = bureauScore;
    }

    public String getReportStatus() {
        return reportStatus;
    }

    public void setReportStatus(String reportStatus) {
        this.reportStatus = reportStatus;
    }

    public Timestamp getFetchedAt() {
        return fetchedAt;
    }

    public void setFetchedAt(Timestamp fetchedAt) {
        this.fetchedAt = fetchedAt;
    }

    public String getReportStorageKey() {
        return reportStorageKey;
    }

    public void setReportStorageKey(String reportStorageKey) {
        this.reportStorageKey = reportStorageKey;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
