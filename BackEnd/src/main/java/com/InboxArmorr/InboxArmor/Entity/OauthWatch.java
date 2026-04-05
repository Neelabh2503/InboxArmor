package com.InboxArmorr.InboxArmor.Entity;
import com.InboxArmorr.InboxArmor.Enum.WatchStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;


@Getter
@Setter
@Table(name = "oauth_watch",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"email", "user_id"})
        })
@Entity
public class OauthWatch
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name="refresh_token",nullable = false)
    private String refreshToken;

    private Long watchExpiry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WatchStatus status;

    private Long lastHistoryId;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;


    @OneToMany(mappedBy = "watch",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<EmailMetaData> emailMetaDataList;
}
