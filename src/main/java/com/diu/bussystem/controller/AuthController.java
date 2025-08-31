package com.diu.bussystem.controller;

import com.diu.bussystem.model.User;
import com.diu.bussystem.repository.TicketRepository;
import com.diu.bussystem.repository.UserRepository;
import com.diu.bussystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;




@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepo;

    private final TicketRepository ticketRepository;

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@ModelAttribute User user) {
        userRepo.save(user);
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("user", new User());
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@ModelAttribute User formUser, HttpSession session, Model model) {
        User user = userRepo.findByEmail(formUser.getEmail());
        if (user != null && user.getPassword().equals(formUser.getPassword())) {
            session.setAttribute("loggedUser", user);
            return "redirect:/dashboard";
        }
        model.addAttribute("error", "Invalid email or password");
        return "login";
    }



    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }





        // Enter Screen mapping
        @GetMapping("/diubus")
        public String diubusScreen() {
            return "diubus"; // Splash screen page name
        }





    @GetMapping("/profile")
    public String viewProfile(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "profile";
    }


    @GetMapping("/purchased-history")
    public String purchasedHistory(HttpSession session, Model model) {
        User loggedUser = (User) session.getAttribute("loggedUser");

        if (loggedUser == null) {
            return "redirect:/login";
        }


        model.addAttribute("tickets", ticketRepository.findByUserEmailOrderByPaymentDateTimeDesc(loggedUser.getEmail()));
        return "purchased_history";
    }


    @GetMapping("/update-password")
    public String showUpdatePasswordForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/login";
        }
        return "update_password";
    }

    @PostMapping("/update-password")
    public String processUpdatePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
              @RequestParam String confirmPassword,
              HttpSession session,
             Model model) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }


        if (!user.getPassword().equals(oldPassword)) {
                    model.addAttribute("error", "Old password is incorrect!");
                    return "update_password";
        }


        if (!newPassword.equals(confirmPassword)) {
                model.addAttribute("error", "New passwords do not match!");
               return "update_password";
        }


        user.setPassword(newPassword);
        userRepo.save(user);

        model.addAttribute("success", "Password updated successfully!");
        return "update_password";
    }




}
