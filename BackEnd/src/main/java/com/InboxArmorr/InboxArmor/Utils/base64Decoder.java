package com.InboxArmorr.InboxArmor.Utils;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class base64Decoder
{
    public String  decode(String base64Input)
    {
        byte[] decoded= Base64.getUrlDecoder().decode(base64Input);
        return new String(decoded, StandardCharsets.UTF_8);
    }
}
