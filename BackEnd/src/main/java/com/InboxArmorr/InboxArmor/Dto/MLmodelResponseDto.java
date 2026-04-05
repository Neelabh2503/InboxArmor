package com.InboxArmorr.InboxArmor.Dto;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class MLmodelResponseDto {

    private String final_decision;
    private String highlighted_text;
    private String suggestion;
    private String reasoning;
    private Double confidence;
}