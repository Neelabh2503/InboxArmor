package com.InboxArmorr.InboxArmor.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@Setter
@Getter
@AllArgsConstructor
public class connectedAccountsDto
{
    private List<String> accounts;
}
