package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.EmailService;
import com.example.demo.service.OTPService;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Controller for authentication operations.
 */
@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private OTPService otpService;

    private static final String USER_SESSION_KEY = "userEmail";

    // LOGIN PAGE
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // SEND OTP
    @PostMapping("/register/send-otp")
    @ResponseBody
    public String sendOTP(@RequestParam String email) {

        if (!userService.isEmailValid(email))
            return "INVALID_EMAIL";

        if (userService.existsByEmail(email))
            return "EMAIL_EXISTS";

        String otp = otpService.generateOTP(email);
        emailService.sendOTP(email, otp);

        return "OTP_SENT";
    }

    // VERIFY OTP + signup
    @PostMapping("/register/verify-otp")
    @ResponseBody
    public String verifyOTP(@RequestParam String username,
                            @RequestParam String email,
                            @RequestParam String password,
                            @RequestParam String otp) {

        if (!otpService.verifyOTP(email, otp))
            return "INVALID_OTP";

        userService.register(username, email, password);
        return "SUCCESS";
    }

    // LOGIN
    @PostMapping("/login")
    @ResponseBody
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session) {

        if (!userService.existsByEmail(email))
            return "INVALID_EMAIL";

        if (!userService.login(email, password))
            return "INVALID_PASSWORD";

        // Store user email in session for authentication
        session.setAttribute(USER_SESSION_KEY, email);

        return "SUCCESS";
    }

    // LOGOUT
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}     



