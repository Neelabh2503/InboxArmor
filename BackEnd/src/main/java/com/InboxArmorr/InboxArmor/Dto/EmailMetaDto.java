package com.InboxArmorr.InboxArmor.Dto;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;


import java.time.Instant;

@Data
@Getter
@Setter
public class EmailMetaDto
{

    private String gmailId;
    private String threadId;
    private String fromAddress;
    private String toAddress;
    private Instant date;
    private String subject;
    private String snippet;
    private Double confidenceScore;

    private Boolean isRead = false;
    private Boolean isStarred = false;
}
