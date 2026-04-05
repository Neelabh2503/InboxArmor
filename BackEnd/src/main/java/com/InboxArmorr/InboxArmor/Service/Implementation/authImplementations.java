package com.InboxArmorr.InboxArmor.Service.Implementation;

import com.InboxArmorr.InboxArmor.Dto.*;
import com.InboxArmorr.InboxArmor.Entity.PasswordResetToken;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Entity.VerificationToken;
import com.InboxArmorr.InboxArmor.Exceptions.ResourceNotFoundException;
import com.InboxArmorr.InboxArmor.Exceptions.invalidCredentialException;
import com.InboxArmorr.InboxArmor.Repository.emailVerificationRepository;
import com.InboxArmorr.InboxArmor.Repository.passwordResetRepository;
import com.InboxArmorr.InboxArmor.Repository.userRepository;
import com.InboxArmorr.InboxArmor.Utils.EmailServiceUtils;
import com.InboxArmorr.InboxArmor.Utils.JwtUtil;
import com.InboxArmorr.InboxArmor.Utils.emailVerificationUtil;
import com.InboxArmorr.InboxArmor.Utils.refreshTokenUtil;
import com.InboxArmorr.InboxArmor.Service.authService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class authImplementations implements authService
{
    final userRepository userRepository;
    final refreshTokenUtil refreshTokenUtil;
    final emailVerificationUtil emailVerificationUtil;
    final emailVerificationRepository verificationRepository;
    final EmailServiceUtils emailServiceUtils;
    final passwordResetRepository passwordresetRepository;
    private final PasswordEncoder passwordEncoder;
    final JwtUtil jwtUtil;
    @Value("${email.verification.expiration}")
    private Long expirationTime;
    @Override
    public String getRefreshToken(loginDto userloginDto)
    {
        User user = userRepository.findByRegisteredEmail(userloginDto.getEmail()).orElseThrow(() -> new invalidCredentialException("Invalid credentials"));
        return refreshTokenUtil.generaterefreshToken(user.getUserId());
    }

    @Override
    @Transactional
    public void sendPasswordResetLink(String email)
    {
        User user = userRepository.findByRegisteredEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setToken(token);
        resetToken.setExpiresAt(Instant.now().plusSeconds(600)); // 10 minutes

        passwordresetRepository.save(resetToken);

        emailServiceUtils.sendResetPasswordEmail(email, token);
    }

    @Override
    @Transactional
    public void updatePassword(String token,String password,String confirmPassword)
    {
        if(!password.equals(confirmPassword))
            throw new RuntimeException("Passwords do not match");

        PasswordResetToken resetToken = passwordresetRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if(Instant.now().isAfter(resetToken.getExpiresAt()))
            throw new RuntimeException("Token expired");

        User user = resetToken.getUser();

        user.setPasswordHash(passwordEncoder.encode(password));

        passwordresetRepository.delete(resetToken);
    }


    @Override
    public TokenPair refreshAccessToken(refreshRequestDto oldAccessToken)
    {
        return refreshTokenUtil.rotaterefreshToken(oldAccessToken.getOldRefreshToken());
    }

    @Override
    @Transactional
    public String getEmailVerificationToken(emailVerificationDto dto) {

        User user = userRepository.findByRegisteredEmail(dto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("No user found"));

        if (user.getIsVerified()) {
            throw new IllegalStateException("Email already verified");
        }

        VerificationToken vft = verificationRepository.findByUser_UserId(user.getUserId()).orElseGet(() -> {
                    VerificationToken t = new VerificationToken();
                    t.setUser(user);
                    return t;});

        String token = emailVerificationUtil.generateVerificationToken();
        vft.setToken(token);
        vft.setExpiresAt(Instant.now().plusMillis(expirationTime));
        verificationRepository.save(vft);
        emailServiceUtils.sendVerificationEmail(dto.getEmail(), token);
        return token;
    }

    @Override
    @Transactional
    public boolean verifyEmailToken(String token) {

        VerificationToken vt = verificationRepository.findByToken(token)
                .orElseThrow(() -> new invalidCredentialException("Invalid token"));

        if (Instant.now().isAfter(vt.getExpiresAt())) {
            throw new invalidCredentialException("Token expired");
        }
        User user = vt.getUser();
        user.setIsVerified(true);
        verificationRepository.deleteByToken(token);
        return true;
    }

}
