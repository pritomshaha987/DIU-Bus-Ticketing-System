package com.diu.bussystem.controller;

import com.diu.bussystem.model.Bus;
import com.diu.bussystem.repository.BusRepository;
import com.diu.bussystem.repository.TicketRepository;
import com.diu.bussystem.service.BusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class SeatMatrixController {

    @Autowired
    private BusService busService;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private BusRepository busRepository;


    @GetMapping("/book-seat/{id}")
    public String showSeatMatrix(@PathVariable Long id, Model model,HttpSession session) {
        Bus bus = busService.getBusById(id);
        if (bus == null) {
            return "redirect:/dashboard"; // fallback
        }

        session.setAttribute("selectedBus", bus);

        List<String> seatNumbers = new ArrayList<>();
        char[] rows = {'A','B','C','D','E','F','G','H','I','J'};
        int totalSeats = bus.getTotalSeats();
        int seatIndex = 0;

        outer:
        for (char row : rows) {
            for (int col = 1; col <= 4; col++) {
                seatNumbers.add("" + row + col);
                seatIndex++;
                if (seatIndex >= totalSeats) break outer;
            }
        }

        List<String> bookedSeatList = ticketRepository.findBookedSeats(
                bus.getBusName(), bus.getJourneyDate(), bus.getJourneyTime());

        List<String> bookedSeats = new ArrayList<>();
        for (String booked : bookedSeatList) {
            if (booked != null) {
                String[] parts = booked.split(",");
                for (String seat : parts) {
                    bookedSeats.add(seat.trim());
                }
            }
        }

        model.addAttribute("bus", bus);
        model.addAttribute("seatNumbers", seatNumbers);
        model.addAttribute("bookedSeats", bookedSeats);

        return "seat_matrix";
    }


    @PostMapping("/book-seat/{busId}")
    public String bookSeat(@PathVariable Long busId, @RequestParam List<String> selectedSeats, Model model) {

        Bus bus = busRepository.findById(busId).orElseThrow(() -> new IllegalArgumentException("Invalid bus ID"));

        // Store selectedSeats in the model to pass to passenger info page
        model.addAttribute("selectedSeats", selectedSeats);
        model.addAttribute("bus", bus);

        // Redirect to Passenger Info page
        return "passenger_info";  // Or another page for filling passenger info
    }









}
