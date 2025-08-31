package com.diu.bussystem.controller;

import com.diu.bussystem.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ticket")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    // Endpoint to verify ticket
    @PostMapping("/verify")
    public String verifyTicket(@RequestParam String ticketNumber) {
        return ticketService.verifyTicket(ticketNumber);
    }
}
