package com.InboxArmorr.InboxArmor.Entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@Table(name="Email_Verification_Token")
public class VerificationToken
{
    @Id
    @GeneratedValue()
    private Long id;

    @Column(nullable = false)
    private String token;


    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private Instant expiresAt;
}
