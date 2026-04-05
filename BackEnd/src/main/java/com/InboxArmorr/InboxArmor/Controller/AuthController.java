package com.InboxArmorr.InboxArmor.Controller;

import com.InboxArmorr.InboxArmor.Dto.*;
import com.InboxArmorr.InboxArmor.Service.authService;
import com.InboxArmorr.InboxArmor.Service.userService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController
{
    final authService authService;
    final userService userService;
    @PostMapping("/refresh")
    public ResponseEntity<TokenPair> getRefresh(@Valid @RequestBody refreshRequestDto oldRefreshToken)
    {
//        System.out.println("TRESFRESH TOKEN RECIEVED: "+oldRefreshToken);
        return ResponseEntity.status(HttpStatus.OK).body(authService.refreshAccessToken(oldRefreshToken));
    }

    @PostMapping("/registerUser")
    public ResponseEntity<String> AddUser(@Valid @RequestBody UserDto userDto)
    {
        userService.RegisterUser(userDto);
        System.out.println("USER REGISTERED: "+userDto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Registration successful. Please verify your email.");
    }

    @PostMapping("/login")
    public ResponseEntity<TokenPair> Login(@Valid @RequestBody loginDto userloginDto)
    {
        System.out.println("LOGIN CONTROLLER HIT!!!!");
        System.out.println(userloginDto);
        return ResponseEntity.status(HttpStatus.OK).body(userService.Login(userloginDto));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> Logout(HttpServletRequest request, HttpServletResponse response, @RequestBody logoutDto logoutDto)
    {
        return ResponseEntity.status(HttpStatus.OK).body(userService.Logout(request,response,logoutDto));
    }

    //this endpoint is for verifying the token
    @GetMapping("/emailVerification")
    public ResponseEntity<?>  EmailVerification(@RequestParam String token,@RequestHeader (value = "Accept",required = false) String Accept) {
//        System.out.println("emailVerification CONTROLLER HIT!!!!");
        authService.verifyEmailToken(token);

        if (Accept != null && Accept.contains("application/json")) {
            return ResponseEntity.ok(
                    Map.of("status", "VERIFIED")
            );
        }
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body("""
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Email Verified</title>

<style>

body{
    margin:0;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Arial;
    background: linear-gradient(135deg,#eef2f7,#f9fbfd);
    display:flex;
    justify-content:center;
    align-items:center;
    height:100vh;
}

.card{
    background:white;
    padding:60px 70px;
    border-radius:18px;
    box-shadow:0 15px 40px rgba(0,0,0,0.12);
    text-align:center;
}

.circle{
    width:110px;
    height:110px;
    border-radius:50%;
    background:#22c55e;
    display:flex;
    align-items:center;
    justify-content:center;
    margin:0 auto 30px auto;
}

.check{
    width:55px;
    height:55px;
}

h1{
    color:#16a34a;
    margin-bottom:15px;
    font-size:34px;
}

p{
    color:#555;
    font-size:17px;
    margin:8px 0;
}

.footer{
    margin-top:30px;
    font-size:13px;
    color:#888;
}

</style>
</head>

<body>

<div class="card">

<div class="circle">

<svg class="check" viewBox="0 0 52 52">
<path fill="none" stroke="white" stroke-width="6"
d="M14 27l7 7 17-17"/>
</svg>

</div>

<h1>Email Verified Successfully</h1>

<p>Your InboxArmor account is now activated.</p>
<p>You can safely return to the application.</p>

<div class="footer">
Protected by InboxArmor Security
</div>

</div>

</body>
</html>
""");
    }


    @PostMapping("/forgotPassword")
    public ResponseEntity<?> forgotPassword(@RequestParam String email)
    {
        authService.sendPasswordResetLink(email);
        return ResponseEntity.ok(
                Map.of("status","RESET_LINK_SENT")
        );
    }

    @GetMapping("/resetPassword")
    public ResponseEntity<?> resetPasswordPage(@RequestParam String token)
    {
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body("""
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Reset Password</title>

<style>

body{
font-family:Arial;
background:#f4f6f8;
display:flex;
justify-content:center;
align-items:center;
height:100vh;
margin:0;
}

.card{
background:white;
padding:40px;
border-radius:14px;
box-shadow:0 10px 30px rgba(0,0,0,0.12);
width:420px;
text-align:center;
}

h2{
margin-bottom:15px;
}

input{
width:100%%;
padding:12px;
margin-top:10px;
border-radius:8px;
border:1px solid #ddd;
font-size:14px;
}

button{
margin-top:20px;
padding:12px;
width:100%%;
background:#2563eb;
color:white;
border:none;
border-radius:8px;
cursor:pointer;
font-weight:bold;
}

button:disabled{
background:#9ca3af;
cursor:not-allowed;
}

.strength{
display:flex;
gap:4px;
margin-top:10px;
}

.bar{
flex:1;
height:6px;
border-radius:4px;
background:#e5e7eb;
}

.bar.active{
background:#22c55e;
}

.requirements{
text-align:left;
font-size:13px;
margin-top:12px;
color:#6b7280;
}

.requirements li.valid{
color:#16a34a;
font-weight:600;
}

.error{
color:red;
font-size:13px;
margin-top:8px;
}

.eye{
position:absolute;
right:12px;
top:50%%;
transform:translateY(-50%%);
cursor:pointer;
}

.input-wrapper{
position:relative;
}

</style>
</head>

<body>

<div class="card">

<h2>Reset Password</h2>

<form method="POST" action="/auth/updatePassword" onsubmit="return validateForm()">

<input type="hidden" name="token" value="%s"/>

<div class="input-wrapper">
<input id="password" type="password" name="password" placeholder="New Password" oninput="checkStrength()" required>
<span class="eye" onclick="togglePassword()">👁</span>
</div>

<div class="strength">
<div class="bar"></div>
<div class="bar"></div>
<div class="bar"></div>
<div class="bar"></div>
<div class="bar"></div>
</div>

<div class="requirements">
<p>Password must contain:</p>
<ul>
<li id="len">• At least 8 characters</li>
<li id="upper">• One uppercase letter</li>
<li id="num">• One number</li>
<li id="special">• One special character</li>
</ul>
</div>

<input id="confirmPassword" type="password" name="confirmPassword" placeholder="Confirm Password" oninput="checkMatch()" required>

<div id="error" class="error"></div>

<button id="submitBtn" disabled>Update Password</button>

</form>

</div>

<script>

const password = document.getElementById("password");
const confirmPassword = document.getElementById("confirmPassword");
const bars = document.querySelectorAll(".bar");
const error = document.getElementById("error");
const submitBtn = document.getElementById("submitBtn");

function togglePassword(){
password.type = password.type === "password" ? "text" : "password";
}

function checkStrength(){

const val = password.value;

let score = 0;

if(val.length >= 8){
score++;
document.getElementById("len").classList.add("valid");
}else{
document.getElementById("len").classList.remove("valid");
}

if(/[A-Z]/.test(val)){
score++;
document.getElementById("upper").classList.add("valid");
}else{
document.getElementById("upper").classList.remove("valid");
}

if(/[0-9]/.test(val)){
score++;
document.getElementById("num").classList.add("valid");
}else{
document.getElementById("num").classList.remove("valid");
}

if(/[^A-Za-z0-9]/.test(val)){
score++;
document.getElementById("special").classList.add("valid");
}else{
document.getElementById("special").classList.remove("valid");
}

bars.forEach((bar,i)=>{
bar.classList.toggle("active", i < score);
});

checkMatch();
}

function checkMatch(){

if(confirmPassword.value === ""){
error.textContent = "";
submitBtn.disabled = true;
return;
}

if(password.value !== confirmPassword.value){
error.textContent = "Passwords do not match";
submitBtn.disabled = true;
}else{
error.textContent = "";
submitBtn.disabled = false;
}
}

function validateForm(){

if(password.value !== confirmPassword.value){
error.textContent = "Passwords do not match";
return false;
}

return true;
}

</script>

</body>
</html>
""".formatted(token));
    }



    @PostMapping("/updatePassword")
    public ResponseEntity<?> updatePassword(@RequestParam String token, @RequestParam String password, @RequestParam String confirmPassword)
    {
        authService.updatePassword(token,password,confirmPassword);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body("""
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Email Verified</title>

<style>

body{
    margin:0;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Arial;
    background: linear-gradient(135deg,#eef2f7,#f9fbfd);
    display:flex;
    justify-content:center;
    align-items:center;
    height:100vh;
}

.card{
    background:white;
    padding:60px 70px;
    border-radius:18px;
    box-shadow:0 15px 40px rgba(0,0,0,0.12);
    text-align:center;
}

.circle{
    width:110px;
    height:110px;
    border-radius:50%;
    background:#22c55e;
    display:flex;
    align-items:center;
    justify-content:center;
    margin:0 auto 30px auto;
}

.check{
    width:55px;
    height:55px;
}

h1{
    color:#16a34a;
    margin-bottom:15px;
    font-size:34px;
}

p{
    color:#555;
    font-size:17px;
    margin:8px 0;
}

.footer{
    margin-top:30px;
    font-size:13px;
    color:#888;
}

</style>
</head>

<body>

<div class="card">

<div class="circle">

<svg class="check" viewBox="0 0 52 52">
<path fill="none" stroke="white" stroke-width="6"
d="M14 27l7 7 17-17"/>
</svg>

</div>

<h1>Password Changed Successfully</h1>

<p>Your InboxArmor account is now recovered.</p>
<p>You can safely return to the application.</p>

<div class="footer">
Protected by InboxArmor Security
</div>

</div>

</body>
</html>
""");
    }

    @PostMapping("/verifyEmail")
    public ResponseEntity<String>  VerifyEmail(@Valid @RequestBody emailVerificationDto emailVerificationDto)
    {
        System.out.println("VERIFY EMAIL CONTROLLER HIT!!!!");
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.getEmailVerificationToken(emailVerificationDto));
    }
}
