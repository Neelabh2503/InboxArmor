package com.InboxArmorr.InboxArmor.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
@AllArgsConstructor
public class dashBoardDto
{
    private Long safe;
    private Long lowRisk;
    private Long mediumRisk;
    private Long highRisk;

}
