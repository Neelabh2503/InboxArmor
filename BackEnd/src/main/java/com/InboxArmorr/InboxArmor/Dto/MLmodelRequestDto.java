package com.InboxArmorr.InboxArmor.Dto;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Data
@Getter
@Setter
public class MLmodelRequestDto
{
//    private Map<String,Object> metaData;
//    private String body;
//    private String contentType;

    private String sender;
    private String subject;
    private String text;
    Map<String,Object> metadata;
}
