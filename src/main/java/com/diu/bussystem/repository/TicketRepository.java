package com.diu.bussystem.repository;

import com.diu.bussystem.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Ticket findByTicketNumber(String ticketNumber);

    // বই করা সিটের তালিকা খুঁজে বের করা
    @Query("SELECT t.seatNumbers FROM Ticket t WHERE t.busName = :busName AND t.journeyDate = :journeyDate AND t.journeyTime = :journeyTime")
    List<String> findBookedSeats(String busName, LocalDate journeyDate, LocalTime journeyTime);


    List<Ticket> findByUserEmail(String email);

    @Query("SELECT t FROM Ticket t WHERE t.userEmail = :email ORDER BY t.paymentDate DESC, t.paymentTime DESC")
    List<Ticket> findByUserEmailOrderByPaymentDateTimeDesc(@Param("email") String email);



}
