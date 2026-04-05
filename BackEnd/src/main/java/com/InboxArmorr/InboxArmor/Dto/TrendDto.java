package com.InboxArmorr.InboxArmor.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@AllArgsConstructor
public class TrendDto {

    private String id;
    private String title;
    private String summary;
    private String severity;
}