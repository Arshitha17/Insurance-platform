package com.insurenext360.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(unique = true)
    private String email;

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = true;

    @Builder.Default
    @Column(nullable = false)
    private boolean accountNonLocked = true;

    /**
     * When true, user is forced to change password on next login.
     * Set to true for all staff accounts created by Admin.
     * Set to false after successful password change.
     */
    @Builder.Default
    @Column(nullable = false)
    private boolean mustChangePassword = false;

    /**
     * Account activation status.
     * PENDING_PASSWORD_CHANGE — newly created by Admin, temp password assigned.
     * ACTIVE                  — password changed, full access granted.
     * DISABLED                — toggled off by Admin.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AccountStatus accountStatus = AccountStatus.ACTIVE;

    /**
     * Expiry time for the temporary password.
     * After this time the temp password is invalid and Admin must regenerate.
     */
    private LocalDateTime tempPasswordExpiresAt;

    private String phone;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum Role {
        ADMIN, AGENT, POLICYHOLDER, CLAIMS_ADJUSTER, UNDERWRITER, COMPLIANCE_OFFICER
    }

    public enum AccountStatus {
        PENDING_PASSWORD_CHANGE, ACTIVE, DISABLED
    }
}
