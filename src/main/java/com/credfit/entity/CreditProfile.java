package com.credfit.entity;
import java.math.BigDecimal;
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
@Table(name = "credit_profiles")
public class CreditProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "profile_id")
    private Long profileId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "report_id", nullable = true)
    private BureauReport bureauReport;

    @Column(name = "credfit_score")
    private Integer credfitScore;

    @Column(name = "score_max")
    private Integer scoreMax;

    @Column(name = "assessment_status", length = 30)
    private String assessmentStatus;

    @Column(name = "utilization_percent", precision = 5, scale = 2)
    private BigDecimal utilizationPercent;

    @Column(name = "payment_history_status", length = 30)
    private String paymentHistoryStatus;

    @Column(name = "recommendation_summary", columnDefinition = "TEXT")
    private String recommendationSummary;

    @Column(name = "model_version", length = 30)
    private String modelVersion;

    @CreationTimestamp
    @Column(name = "generated_at", updatable = false)
    private Timestamp generatedAt;

    public CreditProfile() {
    }

    public Long getProfileId() {
        return profileId;
    }

    public void setProfileId(Long profileId) {
        this.profileId = profileId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public BureauReport getBureauReport() {
        return bureauReport;
    }

    public void setBureauReport(BureauReport bureauReport) {
        this.bureauReport = bureauReport;
    }

    public Integer getCredfitScore() {
        return credfitScore;
    }

    public void setCredfitScore(Integer credfitScore) {
        this.credfitScore = credfitScore;
    }

    public Integer getScoreMax() {
        return scoreMax;
    }

    public void setScoreMax(Integer scoreMax) {
        this.scoreMax = scoreMax;
    }

    public String getAssessmentStatus() {
        return assessmentStatus;
    }

    public void setAssessmentStatus(String assessmentStatus) {
        this.assessmentStatus = assessmentStatus;
    }

    public BigDecimal getUtilizationPercent() {
        return utilizationPercent;
    }

    public void setUtilizationPercent(BigDecimal utilizationPercent) {
        this.utilizationPercent = utilizationPercent;
    }

    public String getPaymentHistoryStatus() {
        return paymentHistoryStatus;
    }

    public void setPaymentHistoryStatus(String paymentHistoryStatus) {
        this.paymentHistoryStatus = paymentHistoryStatus;
    }

    public String getRecommendationSummary() {
        return recommendationSummary;
    }

    public void setRecommendationSummary(String recommendationSummary) {
        this.recommendationSummary = recommendationSummary;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }

    public Timestamp getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Timestamp generatedAt) {
        this.generatedAt = generatedAt;
    }
}
