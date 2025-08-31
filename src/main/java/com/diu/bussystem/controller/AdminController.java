package com.diu.bussystem.controller;

import com.diu.bussystem.model.Admin;
import com.diu.bussystem.model.Bus;
import com.diu.bussystem.model.Ticket;
import com.diu.bussystem.model.User;
import com.diu.bussystem.repository.AdminRepository;
import com.diu.bussystem.repository.BusRepository;
import com.diu.bussystem.repository.TicketRepository;
import com.diu.bussystem.repository.UserRepository;
import com.diu.bussystem.util.PDFGenerator;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private BusRepository busRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @GetMapping("/login")
    public String loginPage() {
        return "admin-login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        Admin admin = adminRepository.findByUsernameAndPassword(username, password);
        if (admin != null) {
            session.setAttribute("admin", admin);
            return "redirect:/admin/dashboard";
        } else {
               model.addAttribute("error", "Invalid username or password");
            return "admin-login";
        }
    }

    @GetMapping("/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
          if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        long totalUsers = userRepository.count();
         long totalBuses = busRepository.count();
          model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalBuses", totalBuses);
         return "admin-dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
         return "redirect:/admin/login";
    }

    @GetMapping("/bus/add")
    public String showAddBusForm(HttpSession session, Model model) {
          if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
          model.addAttribute("bus", new Bus());
        return "add-bus";
    }

    @PostMapping("/bus/add")
    public String addBus(@ModelAttribute("bus") Bus bus, HttpSession session) {
          if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        busRepository.save(bus);
        return "redirect:/admin/buses";
    }

    @GetMapping("/buses")
    public String showAllBuses(Model model, HttpSession session) {
          if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("buses", busRepository.findAll());
        return "bus-list";
    }

    @GetMapping("/bus/edit/{id}")
      public String editBusForm(@PathVariable Long id, Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
         Bus bus = busRepository.findById(id).orElse(null);
          model.addAttribute("bus", bus);
        return "edit-bus";
    }

    @PostMapping("/bus/update")
    public String updateBus(@ModelAttribute("bus") Bus bus, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        busRepository.save(bus);
        return "redirect:/admin/buses";
    }

    @GetMapping("/bus/delete/{id}")
    public String deleteBus(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        busRepository.deleteById(id);
        return "redirect:/admin/buses";
    }

    @GetMapping("/users")
    public String showAllUsers(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("users", userRepository.findAll());
        return "user-list";
    }

    @GetMapping("/user/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        User user = userRepository.findById(id).orElse(null);
        model.addAttribute("user", user);
        return "edit-user";
    }

    @PostMapping("/user/update")
    public String updateUser(@ModelAttribute("user") User user, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        userRepository.save(user);
        return "redirect:/admin/users";
    }

    @GetMapping("/user/delete/{id}")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/bus/status/{id}")
    public String toggleBusStatus(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        Bus bus = busRepository.findById(id).orElse(null);
        if (bus != null) {
            bus.setActive(!bus.isActive());
            busRepository.save(bus);
        }
        return "redirect:/admin/buses";
    }

    @GetMapping("/user/status/{id}")
    public String toggleUserStatus(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            user.setActive(!user.isActive());
            userRepository.save(user);
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/users/search")
    public String searchUsers(@RequestParam(required = false) String keyword,
                              Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        List<User> users;
        if (keyword != null && !keyword.isEmpty()) {
            users = userRepository.searchByKeyword(keyword);
        } else {
            users = userRepository.findAll();
        }
        model.addAttribute("users", users);
        return "user-list";
    }

    @GetMapping("/bookings")
    public String viewAllBookings(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        List<Ticket> bookings = ticketRepository.findAll();
        model.addAttribute("bookings", bookings); // name is bookings
        return "booking-list"; // bookings.html or booking-list.html must match
    }




    @GetMapping("/transactions")
    public String viewAllTransactions(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        List<Ticket> tickets = ticketRepository.findAll();
        model.addAttribute("tickets", tickets);
        return "transactions"; // Make sure transactions.html exists
    }

}
