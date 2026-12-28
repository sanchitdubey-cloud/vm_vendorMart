package com.vendormart.controller;

import com.vendormart.dto.SignupRequest;
import com.vendormart.model.Role;
import com.vendormart.model.User;
import com.vendormart.service.UserService;
import com.vendormart.util.IndiaConstants;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final com.vendormart.service.SiteSettingService siteSettingService;
    private final com.vendormart.service.EmailService emailService;

    @Value("${app.base-url:http://localhost:8080}")
    private String appBaseUrl;

    public AuthController(UserService userService,
                          com.vendormart.service.SiteSettingService siteSettingService,
                          com.vendormart.service.EmailService emailService) {
        this.userService = userService;
        this.siteSettingService = siteSettingService;
        this.emailService = emailService;
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/dashboard";
        }
        return "auth/login";
    }

    @GetMapping("/signup")
    public String signupPage(@RequestParam(required = false, defaultValue = "CUSTOMER") String role,
                             Model model) {
        SignupRequest req = new SignupRequest();
        try {
            req.setRole(Role.valueOf(role.toUpperCase()));
        } catch (IllegalArgumentException ignored) {
            req.setRole(Role.CUSTOMER);
        }
        populateSignupLookups(model);
        model.addAttribute("signupRequest", req);
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String handleSignup(@Valid @ModelAttribute("signupRequest") SignupRequest signupRequest,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateSignupLookups(model);
            return "auth/signup";
        }
        if (signupRequest.getRole() == Role.ADMIN) {
            populateSignupLookups(model);
            model.addAttribute("errorMessage", "Admin accounts cannot be created via public signup.");
            return "auth/signup";
        }
        String toggleKey = switch (signupRequest.getRole()) {
            case ORGANIZER -> "allow_organizer_signup";
            case VENDOR -> "allow_vendor_signup";
            default -> "allow_customer_signup";
        };
        if (!siteSettingService.getBoolean(toggleKey, true)) {
            populateSignupLookups(model);
            model.addAttribute("errorMessage",
                    "Public signup for " + signupRequest.getRole().getDisplayName()
                            + " accounts is currently paused by the administrator.");
            return "auth/signup";
        }
        try {
            User created = userService.registerUser(signupRequest);
            emailService.sendWelcomeEmail(
                    created.getEmail(), created.getFullName(),
                    created.getRole().getDisplayName(), created.getUniqueUserCode()
            );
            redirectAttributes.addFlashAttribute("successMessage",
                    "Welcome to MelaMitra, " + created.getFullName() + "! Your " + created.getRole().getDisplayName()
                            + " account (" + created.getUniqueUserCode() + ") is ready. Please sign in.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            populateSignupLookups(model);
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/signup";
        }
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String handleForgotPassword(@RequestParam("email") String email, Model model) {
        try {
            UserService.ResetChallenge challenge = userService.createPasswordResetChallenge(email);
            String resetPath = "/reset-password?token=" + challenge.rawToken();
            String fullUrl = appBaseUrl + resetPath;
            boolean emailed = emailService.sendPasswordResetEmail(email.trim(), fullUrl, challenge.rawOtp());
            if (emailed) {
                model.addAttribute("emailSent", true);
                model.addAttribute("successMessage",
                        "A 6-digit OTP and password reset link have been sent to " + email.trim()
                                + " (valid for 30 minutes). You can use either option below.");
            } else {
                model.addAttribute("resetLink", resetPath);
                model.addAttribute("fullResetUrl", fullUrl);
                model.addAttribute("demoOtp", challenge.rawOtp());
                model.addAttribute("successMessage",
                        "A secure reset link and 6-digit OTP have been generated (valid for 30 minutes).");
            }
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
        }
        model.addAttribute("submittedEmail", email);
        return "auth/forgot-password";
    }

    @PostMapping("/reset-password-otp")
    public String handleResetPasswordWithOtp(@RequestParam("email") String email,
                                             @RequestParam("otp") String otp,
                                             @RequestParam("newPassword") String newPassword,
                                             @RequestParam("confirmPassword") String confirmPassword,
                                             Model model,
                                             RedirectAttributes redirectAttributes) {
        try {
            userService.resetPasswordWithOtp(email, otp, newPassword, confirmPassword);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your password has been updated successfully via OTP! You can now sign in.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("emailSent", true);
            model.addAttribute("submittedEmail", email);
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam("token") String token, Model model) {
        try {
            userService.validateResetToken(token);
            model.addAttribute("token", token);
            model.addAttribute("validToken", true);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("validToken", false);
            model.addAttribute("errorMessage", ex.getMessage());
        }
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String handleResetPassword(@RequestParam("token") String token,
                                      @RequestParam("newPassword") String newPassword,
                                      @RequestParam("confirmPassword") String confirmPassword,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        try {
            userService.resetPassword(token, newPassword, confirmPassword);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your password has been updated successfully! You can now sign in.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("token", token);
            model.addAttribute("validToken", true);
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/reset-password";
        }
    }

    @GetMapping("/profile")
    public String profilePage(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("states", IndiaConstants.STATES_AND_UTS);
        model.addAttribute("businessCategories", IndiaConstants.BUSINESS_CATEGORIES);
        model.addAttribute("organizationTypes", IndiaConstants.ORGANIZATION_TYPES);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication,
                                @RequestParam String fullName,
                                @RequestParam String phone,
                                @RequestParam String addressLine,
                                @RequestParam String city,
                                @RequestParam String state,
                                @RequestParam String pincode,
                                @RequestParam(required = false) String bio,
                                @RequestParam(required = false) String orgOrBizName,
                                @RequestParam(required = false) String categoryOrType,
                                @RequestParam(required = false) String otherCategoryOrType,
                                @RequestParam(required = false) String gstOrUdyam,
                                @RequestParam(required = false) String websiteUrl,
                                @RequestParam(required = false) String productDescription,
                                @RequestParam(required = false) String interests,
                                RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        String resolvedCategory = ("Other".equalsIgnoreCase(categoryOrType != null ? categoryOrType.trim() : "")
                && otherCategoryOrType != null && !otherCategoryOrType.isBlank())
                ? otherCategoryOrType.trim() : categoryOrType;
        userService.updateProfile(user, fullName, phone, addressLine, city, state, pincode,
                bio, orgOrBizName, resolvedCategory, gstOrUdyam, websiteUrl, productDescription, interests);
        redirectAttributes.addFlashAttribute("successMessage", "Your profile details have been updated.");
        return "redirect:/profile";
    }

    private void populateSignupLookups(Model model) {
        model.addAttribute("states", IndiaConstants.STATES_AND_UTS);
        model.addAttribute("businessCategories", IndiaConstants.BUSINESS_CATEGORIES);
        model.addAttribute("organizationTypes", IndiaConstants.ORGANIZATION_TYPES);
    }
}
