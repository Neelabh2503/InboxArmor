package com.InboxArmorr.InboxArmor.Entity;

import com.InboxArmorr.InboxArmor.Enum.OAuthProvider;
import com.InboxArmorr.InboxArmor.Enum.OAuthStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;


@Entity
@Table(name = "oauth_tokens", uniqueConstraints = {@UniqueConstraint(columnNames = {"provider", "email","user_id"})})
@Getter
@Setter
public class OauthTokens {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OAuthProvider provider;


    @Email
    @Column(nullable = false)
    private String email;

    @Column(name = "access_token", nullable = false, length = 2048)
    private String accessToken;

    @Column(name = "refresh_token", nullable = false, length = 2048)
    private String refreshToken;


    @Column(name = "access_token_expiry", nullable = false)
    @JsonIgnore
    private Instant accessTokenExpiry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OAuthStatus status = OAuthStatus.ACTIVE;

    @CreationTimestamp
    @JsonIgnore
    private Instant createdAt;

    @UpdateTimestamp
    @JsonIgnore
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
}

