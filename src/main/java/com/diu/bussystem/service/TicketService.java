package com.diu.bussystem.service;

import com.diu.bussystem.model.Ticket;
import com.diu.bussystem.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    private final AtomicInteger sequence = new AtomicInteger(1000); // Start from 1001

    public String generateTicketNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return datePart + sequence.incrementAndGet();
    }


    public String verifyTicket(String ticketNumber) {

        Ticket ticket = ticketRepository.findByTicketNumber(ticketNumber);

        if (ticket != null) {
            return "Valid Ticket!";
        } else {
            return "Invalid Ticket!";
        }
    }
}
