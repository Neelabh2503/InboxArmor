package com.InboxArmorr.InboxArmor.Dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@Getter
@Setter
public class WatchRequestBody
{
    private String topicName;
    private List<String> labelIds;
}
