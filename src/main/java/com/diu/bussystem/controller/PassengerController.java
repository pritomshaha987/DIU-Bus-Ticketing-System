package com.diu.bussystem.controller;

import com.diu.bussystem.model.Bus;
import com.diu.bussystem.repository.BusRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class PassengerController {

    private final BusRepository busRepository;

    @GetMapping("/passenger-info")
    public String showPassengerInfoPage(@RequestParam("seats") String seats,
                                        @RequestParam("busId") Long busId,
                                        HttpSession session,
                                        Model model) {


        if (session.getAttribute("loggedUser") == null) {
            return "redirect:/login";
        }


        List<String> selectedSeats = Arrays.asList(seats.split(","));


        Bus bus = busRepository.findById(busId).orElse(null);
        if (bus == null) {
            model.addAttribute("error", "Bus not found.");
            return "dashboard";
        }

        // Pass data to passenger_info.html
        model.addAttribute("selectedSeats", selectedSeats);
        model.addAttribute("fare", bus.getFare());
        model.addAttribute("bus", bus);

        return "passenger_info";
    }
}
