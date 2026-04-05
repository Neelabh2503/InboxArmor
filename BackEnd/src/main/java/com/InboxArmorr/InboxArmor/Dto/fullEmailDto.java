package com.InboxArmorr.InboxArmor.Dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class fullEmailDto
{
    private String gmailId;
    private String body;
    private String highlightedText;
    private String suggestions;
    private String reasoning;
    private String verdict;
    private Double confidenceScore;
}
