package com.hr_assist.help.feature.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.hr_assist.help.feature.auth.dto.RegisterRequestDto;
import com.hr_assist.help.feature.auth.service.AuthService;

@Controller
public class WebController {
	private final AuthService authService;
	
	public WebController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";  
    }

    @GetMapping("/register")
    public String register(Model model) {
    	model.addAttribute("user", new RegisterRequestDto());
        return "register";
    }
    
    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") RegisterRequestDto user, Model model) {
        try {
            authService.register(user); 
            return "redirect:/login?registered"; 
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "register"; 
        }
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard"; 
    }
}