package com.hcl.smarthospitalmanagment.controller;

import com.hcl.smarthospitalmanagment.dto.UserRegistrationDto;
import com.hcl.smarthospitalmanagment.dto.UserResponse;
import com.hcl.smarthospitalmanagment.service.AuthService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

/**
 * Thymeleaf MVC controller for login, patient registration, and access-denied views.
 */
@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return "redirect:" + homeUrlFor(authentication);
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication, Model model) {
        if (isAuthenticated(authentication)) {
            return "redirect:" + homeUrlFor(authentication);
        }
        if (!model.containsAttribute("userForm")) {
            model.addAttribute("userForm", new UserRegistrationDto());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerPatient(@ModelAttribute("userForm") UserRegistrationDto dto,
                                  RedirectAttributes redirectAttributes) {
        try {
            UserResponse saved = authService.registerUser(dto);
            redirectAttributes.addFlashAttribute("success",
                    "Patient account created for " + saved.getUsername() + ". Please sign in.");
            return "redirect:/login";
        } catch (RuntimeException ex) {
            dto.setPassword(null);
            dto.setConfirmPassword(null);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("userForm", dto);
            return "redirect:/register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDeniedPage(Authentication authentication, Model model) {
        model.addAttribute("homeUrl", isAuthenticated(authentication) ? homeUrlFor(authentication) : "/login");
        return "access-denied";
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private String homeUrlFor(Authentication authentication) {
        Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
        if (roles.contains("ROLE_DOCTOR")) {
            return "/doctor";
        }
        if (roles.contains("ROLE_PATIENT")) {
            return "/appointments";
        }
        return "/";
    }
}
