package com.InboxArmorr.InboxArmor.Entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.checkerframework.common.aliasing.qual.Unique;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name="refreshTokens")
public class refreshToken
{
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String token;

    @Column(nullable = false)
    @Unique
    private Long userId;

    @Column(nullable = false)
    private Instant expiresAt;

    public refreshToken(String token, Long userId, Instant expiresAt)
    {
        this.token=token;
        this.userId = userId;
        this.expiresAt = expiresAt;
    }


}
