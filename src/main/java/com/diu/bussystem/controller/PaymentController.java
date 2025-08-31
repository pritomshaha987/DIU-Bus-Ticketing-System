package com.diu.bussystem.controller;

import com.diu.bussystem.model.Bus;
import com.diu.bussystem.model.Ticket;
import com.diu.bussystem.model.User;
import com.diu.bussystem.repository.BusRepository;
import com.diu.bussystem.repository.TicketRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequiredArgsConstructor
public class PaymentController {

    private final TicketRepository ticketRepository;
    private final BusRepository busRepository;

    // 1. Show Payment Page
    @PostMapping("/payment")
    public String showPaymentPage(HttpSession session,
                                  @RequestParam("seats") String[] seats,
                                  @RequestParam("passengerNames") String[] names,
                                  @RequestParam("passengerIds") String[] ids,
                                  @RequestParam("farePerSeat") int fare) {

        session.setAttribute("seats", seats);
        session.setAttribute("passengerNames", names);
        session.setAttribute("passengerIds", ids);
        session.setAttribute("fare", fare);
        return "payment";
    }

    // 2. Process Payment from OneCard
    @PostMapping("/process-payment")
    public String processPayment(@RequestParam String cardId,
                                 @RequestParam String cardPassword,
                                 HttpSession session) {

        session.setAttribute("paymentSuccess", true);

        // Collect session data
        String[] seats = (String[]) session.getAttribute("seats");
        String[] names = (String[]) session.getAttribute("passengerNames");
        String[] ids = (String[]) session.getAttribute("passengerIds");
        Integer fare = (Integer) session.getAttribute("fare");
        Bus selectedBus = (Bus) session.getAttribute("selectedBus");
        User currentUser = (User) session.getAttribute("loggedUser");

        // Set date/time
        LocalDate nowDate = LocalDate.now();
        LocalTime nowTime = LocalTime.now();

        // Create Ticket
        Ticket ticket = new Ticket();
        ticket.setTicketNumber(generateTicketNumber());
        ticket.setBusName(selectedBus.getBusName());
        ticket.setRouteName(selectedBus.getFromLocation() + " - " + selectedBus.getToLocation());
        ticket.setPassengerName(String.join(", ", names));
        ticket.setPassengerId(String.join(", ", ids));
        ticket.setSeatCount(seats.length);
        ticket.setSeatNumbers(String.join(",", seats));

        ticket.setJourneyDate(selectedBus.getJourneyDate());  // ✅ LocalDate
        ticket.setJourneyTime(selectedBus.getJourneyTime());  // ✅ LocalTime
        ticket.setPaymentDate(nowDate);
        ticket.setPaymentTime(nowTime);

        ticket.setUserEmail(currentUser.getEmail());
        ticket.setPaymentMethod("OneCard");
        ticket.setTotalFare(seats.length * fare);

        ticketRepository.save(ticket);
        session.setAttribute("ticket", ticket);

        int newBookedSeats = selectedBus.getBookedSeats() + seats.length;  // Add the newly booked seats
        selectedBus.setBookedSeats(newBookedSeats);  // Update bookedSeats
        selectedBus.updateAvailableSeats();  // Recalculate availableSeats based on bookedSeats


        busRepository.save(selectedBus);

        return "redirect:/ticket";
    }

    // 3. Show Ticket Page
    @GetMapping("/ticket")
    public String showTicketPage(HttpSession session, Model model) {
        Ticket ticket = (Ticket) session.getAttribute("ticket");

        if (ticket == null) {
            return "redirect:/dashboard";
        }

        model.addAttribute("ticket", ticket);
        return "ticket";
    }

    // Helper method
    private String generateTicketNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int) (Math.random() * 9000) + 1000;
        return timestamp + random;
    }
}
