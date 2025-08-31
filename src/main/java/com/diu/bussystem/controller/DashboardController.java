package com.diu.bussystem.controller;

import com.diu.bussystem.model.Bus;
import com.diu.bussystem.model.User;
import com.diu.bussystem.repository.BusRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {


    private final BusRepository busRepository;


    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        User loggedUser = (User) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", loggedUser);
        return "dashboard";
    }


    @GetMapping("/search")
    public String searchBus(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime time,
            Model model) {

          LocalDate today = LocalDate.now();
          LocalTime currentTime = LocalTime.now();


        if (date.isBefore(today) || date.isAfter(today.plusDays(1))) {
            model.addAttribute("error", "You can only book tickets for today and tomorrow.");
            return "dashboard";
        }


        if (date.isEqual(today)) {
            if (time.isBefore(currentTime)) {
                model.addAttribute("errorMessage", "Your selected time is wrong. You selected a previous time. Now select another time.");
                return "dashboard";
            }
            if (time.isAfter(LocalTime.of(23, 59))) {
                model.addAttribute("error", "You can only book tickets between 12:00 AM and 6:00 PM today.");
                return "dashboard";
            }
        }


        List<Bus> buses = busRepository.findByFromLocationAndToLocationAndJourneyDateAndJourneyTime(from, to, date, time);
        model.addAttribute("busList", buses);

        return "bus_list";
    }






    @GetMapping("/locations/from")
    @ResponseBody
    public List<String> getFromLocations() {
        return busRepository.findDistinctFromLocations();
    }

    @GetMapping("/locations/to")
    @ResponseBody
    public List<String> getToLocations() {
        return busRepository.findDistinctToLocations();
    }



}










