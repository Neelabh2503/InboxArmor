//package com.InboxArmorr.InboxArmor.Utils;
//
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
//
//
//@Service
//@RequiredArgsConstructor
//public class EmailServiceUtils
//{
//    private final JavaMailSender mailSender;
//
//    public void sendVerificationEmail(String toEmail, String token) {
//
//        String verificationLink =
//                "https://api.inboxarmor.com/auth/emailVerification?token=" + token;
//
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(toEmail);
//        message.setSubject("Verify your InboxArmor account");
//        message.setText("""
//                Welcome to InboxArmor 👋
//
//                Please verify your email by clicking the link below:
//
//                %s
//
//                This link will expire in 10 minutes.
//
//                — InboxArmor Team
//                """.formatted(verificationLink));
//
//        mailSender.send(message);
//    }
//}


package com.InboxArmorr.InboxArmor.Utils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceUtils {

    private final JavaMailSender mailSender;

    @Value("${app.backend.url}")
    private String backendUrl;

    public void sendVerificationEmail(String toEmail, String token) {

        String verificationLink =
                backendUrl + "/auth/emailVerification?token=" + token;

        String htmlContent = """
                <!DOCTYPE html>
                <html>
                <body style="font-family:Arial, sans-serif; background:#f4f6f8; padding:40px;">

                <table width="100%%" cellpadding="0" cellspacing="0">
                <tr>
                <td align="center">

                <table width="500px" style="background:white;border-radius:10px;padding:30px;
                box-shadow:0 4px 12px rgba(0,0,0,0.08);">

                <tr>
                <td align="center">

                <h2 style="color:#333;">Welcome to InboxArmor 🛡️</h2>

                <p style="color:#555;font-size:15px;">
                Thanks for signing up! Please verify your email address to activate your account.
                </p>

                <br>

                <a href="%s"
                style="
                background:#2563eb;
                color:white;
                padding:14px 28px;
                text-decoration:none;
                border-radius:6px;
                font-weight:bold;
                display:inline-block;
                ">
                Verify Email
                </a>

                <br><br>

                <p style="font-size:13px;color:#777;">
                This link will expire in <b>10 minutes</b>.
                </p>

                <p style="font-size:12px;color:#999;">
                If the button doesn't work, copy and paste this link into your browser:
                </p>

                <p style="font-size:12px;color:#2563eb;word-break:break-all;">
                %s
                </p>

                <hr style="margin:25px 0;border:none;border-top:1px solid #eee">

                <p style="font-size:12px;color:#888;">
                — InboxArmor Security Team
                </p>

                </td>
                </tr>

                </table>

                </td>
                </tr>
                </table>

                </body>
                </html>
                """.formatted(verificationLink, verificationLink);

        try {

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("Verify your InboxArmor account");
            helper.setText(htmlContent, true); // TRUE enables HTML

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send verification email", e);
        }
    }


    public void sendResetPasswordEmail(String toEmail, String token) {

        String resetLink =
                backendUrl + "/auth/resetPassword?token=" + token;

        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <body style="font-family:Arial, sans-serif; background:#f4f6f8; padding:40px;">

            <table width="100%%" cellpadding="0" cellspacing="0">
            <tr>
            <td align="center">

            <table width="500px" style="background:white;border-radius:10px;padding:30px;
            box-shadow:0 4px 12px rgba(0,0,0,0.08);">

            <tr>
            <td align="center">

            <h2 style="color:#333;">InboxArmor Password Reset 🔐</h2>

            <p style="color:#555;font-size:15px;">
            We received a request to reset your password.
            </p>

            <p style="color:#555;font-size:15px;">
            Click the button below to set a new password.
            </p>

            <br>

            <a href="%s"
            style="
            background:#ef4444;
            color:white;
            padding:14px 28px;
            text-decoration:none;
            border-radius:6px;
            font-weight:bold;
            display:inline-block;
            ">
            Reset Password
            </a>

            <br><br>

            <p style="font-size:13px;color:#777;">
            This link will expire in <b>10 minutes</b>.
            </p>

            <p style="font-size:12px;color:#999;">
            If you did not request a password reset, you can safely ignore this email.
            </p>

            <p style="font-size:12px;color:#999;">
            If the button doesn't work, copy and paste this link into your browser:
            </p>

            <p style="font-size:12px;color:#2563eb;word-break:break-all;">
            %s
            </p>

            <hr style="margin:25px 0;border:none;border-top:1px solid #eee">

            <p style="font-size:12px;color:#888;">
            — InboxArmor Security Team
            </p>

            </td>
            </tr>

            </table>

            </td>
            </tr>
            </table>

            </body>
            </html>
            """.formatted(resetLink, resetLink);

        try {

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("Reset your InboxArmor password");
            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send reset password email", e);
        }
    }
}