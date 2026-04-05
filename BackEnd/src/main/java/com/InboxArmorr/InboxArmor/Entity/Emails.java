package com.InboxArmorr.InboxArmor.Entity;

import com.InboxArmorr.InboxArmor.Enum.MailContentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.checkerframework.checker.initialization.qual.Initialized;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Boolean.FALSE;

@Entity
@Getter
@Setter
public class Emails
{
    @Id
    private String gmailId;


    @Column(columnDefinition = "TEXT")
    private String body;
    @Column(columnDefinition = "TEXT")
    private String highlightedText;

    @Column(columnDefinition = "TEXT")
    private String suggestions;

    @Column(columnDefinition = "TEXT")
    private String reasoning;

    @Enumerated(EnumType.STRING)
    private MailContentType contentType;

    private Boolean isProcessed=FALSE;
    private String verdict;

    private Double confidenceScore;
    @OneToMany(mappedBy = "email", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmailMetaData> metaDataList = new ArrayList<>();
}
