package com.InboxArmorr.InboxArmor.Configuration;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

@Configuration
public class PasswordEncoderDecoderConfig
{
    @Bean
    public Argon2PasswordEncoder passwordEncoder()
    {
        //65536== 64MB
        return new Argon2PasswordEncoder(16,32, 1,65536,3);
    }
}
