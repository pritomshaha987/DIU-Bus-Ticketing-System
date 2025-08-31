package com.diu.bussystem.controller;

import com.diu.bussystem.model.Staff;
import com.diu.bussystem.model.Ticket;
import com.diu.bussystem.repository.StaffRepository;
import com.diu.bussystem.repository.TicketRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StaffController {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private StaffRepository staffRepository;


    @GetMapping("/staff-login")
    public String staffLoginPage() {
        return "staff-login";
    }


    @PostMapping("/staff-login")
    public String staffLogin(String username, String password, HttpSession session) {

        Staff staff = staffRepository.findByUsername(username);

        if (staff != null && staff.getPassword().equals(password)) {
            session.setAttribute("staff", staff);
            return "redirect:/staff-dashboard";
        }
        return "redirect:/staff-login";
    }


    @GetMapping("/staff-dashboard")
    public String staffDashboard(HttpSession session) {

        if (session.getAttribute("staff") == null) {
            return "redirect:/staff-login";
        }
        return "staff-dashboard";
    }


    @PostMapping("/verify-ticket")
    public String verifyTicket(@RequestParam("ticketNumber") String ticketNumber) {
        Ticket ticket = ticketRepository.findByTicketNumber(ticketNumber);

        if (ticket != null) {
            return "redirect:/staff-dashboard?status=valid";
        } else {
            return "redirect:/staff-dashboard?status=invalid";
        }
    }


    @GetMapping("/staff-logout")
    public String staffLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/staff-login";
    }
}
