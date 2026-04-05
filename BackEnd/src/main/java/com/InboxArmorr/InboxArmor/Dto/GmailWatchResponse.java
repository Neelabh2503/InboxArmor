package com.InboxArmorr.InboxArmor.Dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
public class GmailWatchResponse
{
    private String historyId;
    private String expiration;
}
