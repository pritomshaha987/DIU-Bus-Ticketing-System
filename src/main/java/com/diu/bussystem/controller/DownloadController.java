package com.diu.bussystem.controller;

import com.diu.bussystem.model.Ticket;
import com.diu.bussystem.util.PDFGenerator;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;

@Controller
public class DownloadController {

    @GetMapping("/download-pdf")
    public void downloadPDF(HttpSession session, HttpServletResponse response) throws IOException {

        Ticket ticket = (Ticket) session.getAttribute("ticket");

        if (ticket == null) {
            response.sendRedirect("/dashboard");
            return;
        }


        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=ticket.pdf");

        // পিডিএফ তৈরি
        PDFGenerator.generatePDF(ticket, response);  // টিকিটের ডেটা পাস করে পিডিএফ জেনারেট করা
    }
}
