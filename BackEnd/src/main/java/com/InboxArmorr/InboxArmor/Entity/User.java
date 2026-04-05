package com.InboxArmorr.InboxArmor.Entity;

import jakarta.persistence.*;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(name = "users",indexes ={@Index( name = "idx_users_email", columnList = "email")})
public class User
{

    @Id
    @GeneratedValue
    private Long userId;

    @Column(length = 50)
    private String username;

    @Column(unique = true,length = 100)
    private String registeredEmail;

    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant lastUpdatedAt;

    @Column(nullable = false)
    @Size(min = 6,max = 100)
    private String passwordHash;

    @Column(nullable = false,name="is_verified")
    private Boolean isVerified=false;


    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OauthWatch> oauthWatches = new ArrayList<>();


    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    private VerificationToken verificationToken;


    @Column(name = "profile_photo_url", length = 500)
    private String profilePhotoUrl;
}
