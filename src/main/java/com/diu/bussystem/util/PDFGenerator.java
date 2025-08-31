package com.diu.bussystem.util;

import com.diu.bussystem.model.Ticket;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import com.itextpdf.text.Image;  // Correct Image import
import com.diu.bussystem.util.QRCodeGenerator; // Correct QRCodeGenerator import

public class PDFGenerator {

    public static void generatePDF(Ticket ticket, HttpServletResponse response) throws IOException {
        try {

            Document document = new Document(PageSize.A4, 40, 40, 40, 40); // margin
            PdfWriter writer = PdfWriter.getInstance(document, response.getOutputStream());
            document.open();


            PdfContentByte canvas = writer.getDirectContent();
            Rectangle border = new Rectangle(40, 40, PageSize.A4.getWidth() - 40, PageSize.A4.getHeight() - 40);
            border.setBorder(Rectangle.BOX);
            border.setBorderWidth(2f);
            border.setBorderColor(new BaseColor(116, 235, 213));
            canvas.rectangle(border);


            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, new BaseColor(0, 102, 204)); // sky blue

            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.GRAY);


            PdfPTable header = new PdfPTable(3);
            header.setWidthPercentage(100);
            header.setWidths(new float[]{1.5f, 4f, 1.5f});

            Image logoLeft = Image.getInstance("src/main/resources/static/images/logo2.png");
            logoLeft.scaleToFit(100, 100);
            PdfPCell cell1 = new PdfPCell(logoLeft, false);
            cell1.setBorder(Rectangle.NO_BORDER);
            cell1.setHorizontalAlignment(Element.ALIGN_LEFT);
            cell1.setPaddingLeft(20f);
            cell1.setPaddingTop(10f);

            PdfPCell cell2 = new PdfPCell(new Phrase("DIU BUS TICKET", titleFont));
            cell2.setBorder(Rectangle.NO_BORDER);
            cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell2.setVerticalAlignment(Element.ALIGN_MIDDLE);

            Image logoRight = Image.getInstance("src/main/resources/static/images/diu_logo.png");
            logoRight.scaleToFit(100, 100);
            PdfPCell cell3 = new PdfPCell(logoRight, false);
            cell3.setBorder(Rectangle.NO_BORDER);
            cell3.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cell3.setPaddingRight(20f);
            cell3.setPaddingTop(10);

            header.addCell(cell1);
            header.addCell(cell2);
            header.addCell(cell3);
            document.add(header);
            document.add(new Paragraph("\n"));


            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setSpacingBefore(50f);
            table.setWidths(new float[]{2f, 5f});
            addRow(table, "Ticket Number", ticket.getTicketNumber(), labelFont, valueFont);
            addRow(table, "Bus Name", ticket.getBusName(), labelFont, valueFont);
            addRow(table, "Route", ticket.getRouteName(), labelFont, valueFont);
            addRow(table, "Journey Date", ticket.getJourneyDate().toString(), labelFont, valueFont);
            addRow(table, "Journey Time", ticket.getJourneyTime().toString(), labelFont, valueFont);
            addRow(table, "Seat Numbers", ticket.getSeatNumbers(), labelFont, valueFont);
            addRow(table, "Passenger(s)", ticket.getPassengerName(), labelFont, valueFont);
            addRow(table, "Passenger ID(s)", ticket.getPassengerId(), labelFont, valueFont);
            addRow(table, "Total Fare", ticket.getTotalFare() + " TK", labelFont, valueFont);
            addRow(table, "Payment Method", ticket.getPaymentMethod(), labelFont, valueFont);
            addRow(table, "Email", ticket.getUserEmail(), labelFont, valueFont);

            document.add(table);


            String ticketInfo = ticket.getTicketNumber();  // টিকিট নম্বর
            BufferedImage qrCodeImage = QRCodeGenerator.generateQRCodeImage(ticketInfo);  // QR কোড জেনারেট


            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ImageIO.write(qrCodeImage, "PNG", byteArrayOutputStream);
            byte[] qrCodeBytes = byteArrayOutputStream.toByteArray();


            Image qrImage = Image.getInstance(qrCodeBytes);  // iText Image instance ব্যবহার
            qrImage.scaleToFit(100, 100);  // স্কেল করে QR কোডের সাইজ ফিট করা
            qrImage.setAlignment(Image.ALIGN_CENTER);  // QR কোড সেন্টারে বসানো
            document.add(new Paragraph("\n"));
            document.add(qrImage);  // QR কোড পিডিএফে যুক্ত করা
            document.add(new Paragraph("\n"));






            Font noteTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new BaseColor(0, 102, 204));

            Font noteTextFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);


            Paragraph noteTitle = new Paragraph("Please Note:", noteTitleFont);
            noteTitle.setAlignment(Element.ALIGN_LEFT);
            noteTitle.setSpacingBefore(5f);
            noteTitle.setIndentationLeft(10f);
            document.add(noteTitle);


            Paragraph noteContent = new Paragraph(
                    "• This ticket is valid only for the specified date and time.\n" +
                            "• Carry your University ID during the journey.\n" +
                            "• Carry either soft copy or printed copy of your ticket while travelling.\n" +
                            "• No need to print e-ticket from the counter.",
                    noteTextFont
            );
            noteContent.setAlignment(Element.ALIGN_LEFT);
            noteContent.setIndentationLeft(10f);
            document.add(noteContent);



            // Footer
            document.add(new Paragraph("\n"));
            Paragraph footer = new Paragraph("Wishing You a Pleasure & Safe Journey. Powered By TEAM_INTEGER", footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(30f);
            document.add(footer);

            document.close();

        } catch (Exception e) {
            throw new IOException(e.getMessage());
        }
    }


    private static void addRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBackgroundColor(new BaseColor(240, 248, 255));
        labelCell.setPadding(8);
        labelCell.setBorderColor(BaseColor.LIGHT_GRAY);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setPadding(8);
        valueCell.setBorderColor(BaseColor.LIGHT_GRAY);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}
