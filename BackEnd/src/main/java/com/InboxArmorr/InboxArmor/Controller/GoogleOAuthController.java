package com.InboxArmorr.InboxArmor.Controller;

import com.InboxArmorr.InboxArmor.Dto.OauthResultDto;
import com.InboxArmorr.InboxArmor.Service.GoogleOAuthService;
import com.InboxArmorr.InboxArmor.Service.WatchService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.io.IOException;

@RestController
@RequestMapping("/oauth/google")
@RequiredArgsConstructor
public class GoogleOAuthController
{
    private final GoogleOAuthService googleOAuthService;
    private final WatchService watchService;
    @GetMapping
    public ResponseEntity<String> redirectToGoogle(HttpServletRequest request,HttpServletResponse response) throws IOException
    {
//        System.
        return ResponseEntity.status(HttpStatus.OK).body(googleOAuthService.redirection(request,response));
    }


//
//        @GetMapping("/callback")
//        public void callback(@RequestParam("code") String code,
//                             @RequestParam("state") String state,
//                             HttpServletResponse response) throws IOException
//        {
//            try {
//                OauthResultDto result = googleOAuthService.callback(code, state);
//                watchService.getWatch(result);
//
//                response.sendRedirect("http://localhost:3000/accounts?status=success");
//
//            } catch (Exception e) {
//
//                response.sendRedirect("http://localhost:3000/accounts?status=failed");
//            }
//        }


    @GetMapping("/callback")
    public void callback(
            @RequestParam("code") String code,
            @RequestParam("state") String state,
            HttpServletResponse response) throws IOException
    {
        try {
            OauthResultDto result = googleOAuthService.callback(code, state);
            watchService.getWatch(result);

            response.setContentType("text/html");

            response.getWriter().write("""
        <html>
        <body>
        <script>
            window.opener.postMessage({ type: "OAUTH_SUCCESS" }, "*");
            window.close();
        </script>
        Gmail connected successfully. You can close this window.
        </body>
        </html>
        """);

        } catch (Exception e) {

            response.setContentType("text/html");

            response.getWriter().write("""
        <html>
        <body>
        <script>
            window.opener.postMessage({ type: "OAUTH_FAILED" }, "*");
            window.close();
        </script>
        OAuth failed.
        </body>
        </html>
        """);
        }
    }

    @PostMapping("/gmailNotify")
    public void notifyBackendAboutChange(@RequestBody(required=false) JsonNode root)
    {
        try
        {
            JsonNode message=root.get("message");
            googleOAuthService.notifyBackend(message);
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

}
