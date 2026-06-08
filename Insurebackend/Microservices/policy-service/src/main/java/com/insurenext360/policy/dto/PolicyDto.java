package com.insurenext360.policy.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.insurenext360.policy.entity.Policy;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PolicyDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreatePolicyRequest {

        @NotNull
        private Long customerId;

        private Long agentId;

        /**
         * The userId of the logged-in Agent or Admin creating this policy.
         * Injected by the controller from JWT — do NOT send in request body.
         * Stored on the Policy entity for Four-Eyes enforcement at approval time.
         */
        private Long createdByUserId;

        @NotNull
        @Schema(
                description = "Select policy type",
                allowableValues = {
                        "HEALTH_INSURANCE",
                        "LIFE_INSURANCE",
                        "VEHICLE_INSURANCE",
                        "TRAVEL_INSURANCE"
                },
                example = "HEALTH_INSURANCE"
        )
        private Policy.PolicyType policyType;

        @Schema(
                description = "Premium frequency",
                allowableValues = {
                        "MONTHLY", "QUARTERLY", "HALF_YEARLY", "ANNUALLY"
                },
                example = "ANNUALLY"
        )
        private Policy.PremiumFrequency premiumFrequency;

        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd")
        @Schema(
                description = "Policy start date — end date auto set to 1 year later",
                example = "2026-06-01"
        )
        private LocalDate startDate;

        private String description;
        private String termsAndConditions;

        // Coverage amount from the slider — if null, defaults to policyType default
        private BigDecimal coverageAmount;

        // For email notification — not stored in DB
        private String customerEmail;
        private String customerName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdatePolicyRequest {
        /**
         * General status update.
         * NOTE: Setting status = ACTIVE via this DTO is BLOCKED in the service layer.
         * Use UnderwriterApprovalRequest to move a policy to ACTIVE.
         */
        private Policy.PolicyStatus status;
        private String description;
    }

    /**
     * Dedicated request DTO for the Underwriter approval endpoint.
     * This is the ONLY way to move a policy to ACTIVE status.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UnderwriterApprovalRequest {

        @Schema(description = "UserId of the Underwriter approving this policy — injected from JWT by server")
        private Long underwriterUserId;

        @NotNull(message = "Risk assessment notes are required")
        @Schema(description = "Risk assessment notes from the Underwriter")
        private String riskAssessmentNotes;
        private String customerEmail;
        private String customerName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PolicyResponse {
        private Long id;
        private String policyNumber;
        private Long customerId;
        private Long agentId;
        private Long createdByUserId;
        private String policyType;
        private String policyTypeDisplay;
        private BigDecimal coverageAmount;
        private BigDecimal premiumAmount;
        private String premiumFrequency;
        private String startDate;
        private String endDate;
        private String status;
        private String description;
        private String underwriterApprovalSignature;
        private Long approvedByUnderwriterId;
        private String rejectionReason;
        private String createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PolicyTypeOption {
        private String value;
        private String label;
        private BigDecimal premiumAmount;
        private BigDecimal coverageAmount;
    }

    public static List<PolicyTypeOption> getPolicyTypeOptions() {
        return Arrays.stream(Policy.PolicyType.values())
                .map(pt -> new PolicyTypeOption(
                        pt.name(),
                        pt.getDisplayName(),
                        pt.getDefaultPremium(),
                        pt.getDefaultCoverage()))
                .collect(Collectors.toList());
    }
}