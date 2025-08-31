package com.diu.bussystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AboutUsController {


    @GetMapping("/about-us")
    public String showAboutUsPage(Model model) {

        model.addAttribute("teamLeader", "John Doe");
        model.addAttribute("teamMembers", new String[]{"Jane Smith", "Mike Johnson", "Emily Clark", "David Lee"});
        return "about-us";
    }
}
