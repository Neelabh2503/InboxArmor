package com.InboxArmorr.InboxArmor.Dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserDto
{
    @NotEmpty(message = "Name cannot be empty")
    private String name;
    @Email(message = "Invalid Email format")
    @NotEmpty(message = "Email cannot be empty")
    private String email;

    @NotEmpty(message = "Password cannot be empty")
    @Size(min=6,max=30,message = "Password must be of  maximum length 30 and minimum length 6")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[_@$*]).+$",
            message = "Password Requirements Not satisfied"
    )
    private String password;

}
