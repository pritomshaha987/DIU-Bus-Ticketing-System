package com.diu.bussystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ContactUsController {

    // "/contact-us" ইউআরএলে GET রিকোয়েস্ট এ কন্টাক্ট আস পেজ রেন্ডার করবে
    @GetMapping("/contact-us")
    public String showContactPage() {
        // Thymeleaf টেমপ্লেট রেন্ডার করবে "contact-us.html"
        return "contact-us";
    }
}
