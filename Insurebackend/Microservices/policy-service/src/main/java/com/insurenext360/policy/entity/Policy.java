package com.insurenext360.policy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "policies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String policyNumber;

    @Column(nullable = false)
    private Long customerId;

    private Long agentId;

    /**
     * The userId of the person who created this policy.
     * Used by the Four-Eyes gate: the Underwriter who approves
     * must not be the same user who created the policy.
     */
    @Column(nullable = false)
    private Long createdByUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(50)")
    private PolicyType policyType;

    @Column(nullable = false)
    private BigDecimal coverageAmount;

    @Column(nullable = false)
    private BigDecimal premiumAmount;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "VARCHAR(20)")
    private PremiumFrequency premiumFrequency;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(50)")
    private PolicyStatus status;

    @Column(length = 255)
    private String description;
    @Column(length = 255)
    private String termsAndConditions;

    /**
     * Underwriter approval payload.
     * Must be non-null and non-blank before status can move to ACTIVE.
     * Format: "UW-<underwriterUserId>-<timestamp>" — set by service layer.
     */
    @Column(name = "underwriter_approval_signature", length = 50)
    private String underwriterApprovalSignature;

    /** UserId of the Underwriter who approved this policy. */
    @Column(name = "approved_by_underwriter_id")
    private Long approvedByUnderwriterId;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // Status is set by the service layer (DRAFT or ACTIVE depending on policy type).
        // Only fall back to DRAFT if service forgot to set it.
        if (status == null) status = PolicyStatus.DRAFT;
        if (policyNumber == null) policyNumber = "POL-" + System.currentTimeMillis();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum PolicyType {
        HEALTH_INSURANCE("Health Insurance",  5000, 500000,  true),   // requires UW approval
        LIFE_INSURANCE(  "Life Insurance",    8000, 1000000, true),   // requires UW approval
        VEHICLE_INSURANCE("Vehicle Insurance",3000, 200000,  false),  // auto-activates
        TRAVEL_INSURANCE( "Travel Insurance", 2000, 100000,  false);  // auto-activates

        private final String  displayName;
        private final double  defaultPremium;
        private final double  defaultCoverage;
        private final boolean requiresUnderwriterApproval;

        PolicyType(String displayName, double defaultPremium,
                   double defaultCoverage, boolean requiresUnderwriterApproval) {
            this.displayName                 = displayName;
            this.defaultPremium              = defaultPremium;
            this.defaultCoverage             = defaultCoverage;
            this.requiresUnderwriterApproval = requiresUnderwriterApproval;
        }

        public String  getDisplayName()               { return displayName; }
        public BigDecimal getDefaultPremium()          { return BigDecimal.valueOf(defaultPremium); }
        public BigDecimal getDefaultCoverage()         { return BigDecimal.valueOf(defaultCoverage); }
        /**
         * true  → Health / Life : DRAFT → PENDING_REVIEW → (UW approves) → ACTIVE
         * false → Vehicle / Travel : created directly as ACTIVE (auto-approved)
         */
        public boolean requiresUnderwriterApproval()  { return requiresUnderwriterApproval; }
    }

    public enum PolicyStatus {
        /**
         * DRAFT          — just created by Agent or Admin, awaiting Underwriter review.
         * PENDING_REVIEW — submitted to Underwriter queue for risk assessment.
         * ACTIVE         — approved by Underwriter + premium paid.
         * EXPIRED        — past end date.
         * CANCELLED      — cancelled by Admin or Agent.
         * SUSPENDED      — temporarily suspended.
         * UNDER_REVIEW   — flagged for compliance review.
         */
        DRAFT, PENDING_REVIEW, PENDING_PAYMENT, ACTIVE, EXPIRED, CANCELLED, SUSPENDED, UNDER_REVIEW
    }

    public enum PremiumFrequency {
        MONTHLY, QUARTERLY, HALF_YEARLY, ANNUALLY
    }
}