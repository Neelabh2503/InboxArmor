package com.InboxArmorr.InboxArmor.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"gmail_id", "watch_id"})})
public class EmailMetaData
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "gmail_id")
    private String gmailId;

    private String threadId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "watch_id", nullable = false)
    private OauthWatch watch;

    @Column(name = "from_address")
    private String fromAddress;

    @Column(name = "to_address")
    private String toAddress;

    private Instant date;
    private String subject;
    private String snippet;


    private Boolean isRead = false;
    private Boolean isStarred = false;


    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Emails email;
}