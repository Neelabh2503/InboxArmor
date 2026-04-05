package com.InboxArmorr.InboxArmor.Entity;


import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"gmail_id", "gmail_attachment_id"})})
public class Attachments
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attachmentId;

    @Column(name = "gmail_id", nullable = false)
    private String gmailId;

    @Column(name = "gmail_attachment_id", nullable = false)
    private String gmailAttachmentId;

    private String fileName;

    private String mimeType;

    private Long size;

    private String path;
}