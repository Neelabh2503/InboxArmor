package com.InboxArmorr.InboxArmor.Dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
public class emailVerificationDto {

    @Valid
    @Email
    @NotNull
    private String email;
}
