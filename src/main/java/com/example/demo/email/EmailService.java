package com.example.demo.email;

import java.util.stream.Collectors;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Seat;

import org.thymeleaf.context.Context;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;


    public EmailService(JavaMailSender mailSender,SpringTemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine=templateEngine;
    }

    public void sendWelcomeEmail(String to, String name, String password)
            throws MessagingException {

        // ✅ Create Thymeleaf context and set dynamic values
        Context context = new Context();
        context.setVariable("name", name);
        context.setVariable("email", to);
        context.setVariable("password", password);

        // ✅ Generate HTML content from template
        String htmlContent = templateEngine.process("welcome-email", context);

        // ✅ Create MIME email (supports HTML)
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(to);
        helper.setSubject("Welcome to Bus Ticket Reservation System - Your Temporary Password");
        helper.setText(htmlContent, true);

        mailSender.send(message);
    }

    public void sendBookingConfirmationThymeleaf(Booking booking) throws MessagingException {

        // ✅ Step 1: Create Thymeleaf context and set dynamic values
        Context context = new Context();
        context.setVariable("name", booking.getUser().getName());
        context.setVariable("bookingId", booking.getId());
        context.setVariable("phone", booking.getUser().getPhone());
        context.setVariable("from", booking.getTrip().getRoute().getSource());
        context.setVariable("to", booking.getTrip().getRoute().getDestination());
        context.setVariable("travelDate", booking.getTrip().getArrivalTime());
        context.setVariable("seatNumbers", booking.getSeats().stream()
                .map(seat -> seat.getSeatNumber())
                .collect(Collectors.joining(", ")));
        context.setVariable("paymentMode", booking.getPayment().getPaymentMethod());

        // ✅ Step 2: Generate HTML content using the template
        String htmlContent = templateEngine.process("booking-confirmation", context);

        // ✅ Step 3: Create a MIME message (HTML email)
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(booking.getUser().getEmail());
        helper.setSubject("🎟️ Bus Ticket Booking Confirmation - " + booking.getId());
        helper.setText(htmlContent, true);

        // ✅ Step 4: Send email
        mailSender.send(message);

        System.out.println("✅ Booking confirmation email sent to " + booking.getUser().getEmail());
    }

}
