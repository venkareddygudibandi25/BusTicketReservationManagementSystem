package com.example.demo.booking.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.dto.APIResponse;
import com.example.demo.dto.BookingRequest;
import com.example.demo.dto.BookingResponse;
import com.example.demo.email.EmailService;
import com.example.demo.entity.Booking;
import com.example.demo.entity.Bus;
import com.example.demo.entity.Payment;
import com.example.demo.entity.Route;
import com.example.demo.entity.Seat;
import com.example.demo.entity.Trip;
import com.example.demo.entity.User;
import com.example.demo.enums.BookingStatus;
import com.example.demo.enums.PaymentStatus;
import com.example.demo.exception.CustomException;
import com.example.demo.exception.ExceptionMessages;
import com.example.demo.repo.BookingRepo;
import com.example.demo.repo.PaymentRepo;
import com.example.demo.repo.SeatRepo;
import com.example.demo.repo.TripRepo;
import com.example.demo.repo.UserRepo;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;

@Service
public class BookingService {

    private final TripRepo tripRepo;
    private final UserRepo userRepo;
    private final SeatRepo seatRepo;
    private final BookingRepo bookingRepo;
    private final PaymentRepo paymentRepo;
    private final EmailService emailService;

    public BookingService(TripRepo tripRepo, UserRepo userRepo, SeatRepo seatRepo, BookingRepo bookingRepo,
                          PaymentRepo paymentRepo, EmailService emailService) {
        this.tripRepo = tripRepo;
        this.userRepo = userRepo;
        this.seatRepo = seatRepo;
        this.bookingRepo = bookingRepo;
        this.paymentRepo = paymentRepo;
		this.emailService = emailService;
    }
    APIResponse apiResponse = new APIResponse();

    @Transactional
    public ResponseEntity<APIResponse> createBooking(BookingRequest bookingRequest, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        System.out.println("userId: "+userId);
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new CustomException(ExceptionMessages.USER_NOT_FOUND + userId));

        Trip trip = tripRepo.findById(bookingRequest.getTripId())
                .orElseThrow(() -> new CustomException(ExceptionMessages.TRIP_NOT_FOUND + bookingRequest.getTripId()));

        List<Seat> seats = seatRepo.findAllById(bookingRequest.getSeatIds());
        for (Seat seat : seats) {
            if (!seat.getTrip().getId().equals(bookingRequest.getTripId())) {
                throw new CustomException(ExceptionMessages.SEATS_INVALID + " Seat: " + seat.getSeatNumber());
            }
            if (seat.getBooking() != null) {
                throw new CustomException(ExceptionMessages.SEATS_ALREADY_BOOKED + " Seat: " + seat.getSeatNumber());
            }
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTrip(trip);
        booking.setSeats(seats);
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);

        double totalAmount = trip.getFare() * seats.size();
        booking.setTotalAmount(totalAmount);

        bookingRepo.save(booking);

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(totalAmount);
        payment.setPaymentMethod(bookingRequest.getPaymentMethod());
        payment.setTransactionId("TXN-" + System.currentTimeMillis());

        boolean isSuccess = Math.random() < 0.7; 
        payment.setStatus(isSuccess ? PaymentStatus.PAID : PaymentStatus.FAILED);

        paymentRepo.save(payment);

        if (payment.getStatus() == PaymentStatus.PAID) {
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setPayment(payment);

            bookingRepo.save(booking);

            for (Seat seat : seats) {
                seat.setBooking(booking);
                seatRepo.save(seat);
            }
            try {
            emailService.sendBookingConfirmationThymeleaf(booking);
        } catch (MessagingException e) {
	        throw new CustomException("Failed to send welcome email: " + e.getMessage());
	    }

        } else {
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepo.save(booking);
        }

        apiResponse.setIsError(false);
        apiResponse.setStatusCode(HttpStatus.CREATED.value());
        apiResponse.setResult("Booking created with status: " + booking.getStatus()
                + ", Payment: " + payment.getStatus());
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    public ResponseEntity<BookingResponse> getBookingDetails(Long bookingId) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new CustomException(ExceptionMessages.BOOKING_NOT_FOUND + bookingId));

        Trip trip = booking.getTrip();
        Bus bus = trip.getBus();
        Route route = trip.getRoute();
        User user = booking.getUser();
        Payment payment = booking.getPayment();

        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getId());
        response.setStatus(booking.getStatus().name());
        response.setTotalAmount(booking.getTotalAmount());
        response.setBookingDate(booking.getBookingDate().toString());

        response.setTripId(trip.getId());
        response.setDepartureTime(trip.getDepartureTime().toString());
        response.setArrivalTime(trip.getArrivalTime().toString());
        response.setFare(trip.getFare());

        response.setBusNumber(bus.getBusNumber());
        response.setBusType(bus.getType());

        response.setSource(route.getSource());
        response.setDestination(route.getDestination());

        response.setUserName(user.getName());
        response.setUserEmail(user.getEmail());

        List<String> seatNumbers = booking.getSeats()
                .stream()
                .map(Seat::getSeatNumber)
                .collect(Collectors.toList());
        response.setSeatNumbers(seatNumbers);

        if (payment != null) {
            response.setPaymentStatus(payment.getStatus().name());
            response.setPaymentMethod(payment.getPaymentMethod().toString());
            response.setTransactionId(payment.getTransactionId());
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    public ResponseEntity<APIResponse> getAllBookingDetailsOfTrip(Long tripId) {
        Trip trip = tripRepo.findById(tripId)
                .orElseThrow(() -> new CustomException(ExceptionMessages.TRIP_NOT_FOUND + tripId));

        List<Booking> bookings = bookingRepo.findByTrip(trip);

        if (bookings.isEmpty()) {
            throw new CustomException(ExceptionMessages.NO_BOOKINGS_FOUND_FOR_TRIP);
        }

        List<BookingResponse> bookingResponses = bookings.stream().map(booking -> {
            Trip t = booking.getTrip();
            Bus bus = t.getBus();
            Route route = t.getRoute();
            User user = booking.getUser();
            Payment payment = booking.getPayment();

            BookingResponse response = new BookingResponse();
            response.setBookingId(booking.getId());
            response.setStatus(booking.getStatus().name());
            response.setTotalAmount(booking.getTotalAmount());
            response.setBookingDate(booking.getBookingDate().toString());

            response.setTripId(t.getId());
            response.setDepartureTime(t.getDepartureTime().toString());
            response.setArrivalTime(t.getArrivalTime().toString());
            response.setFare(t.getFare());

            response.setBusNumber(bus.getBusNumber());
            response.setBusType(bus.getType());
            response.setSource(route.getSource());
            response.setDestination(route.getDestination());

            response.setUserName(user.getName());
            response.setUserEmail(user.getEmail());

            List<String> seatNumbers = booking.getSeats()
                    .stream()
                    .map(Seat::getSeatNumber)
                    .collect(Collectors.toList());
            response.setSeatNumbers(seatNumbers);

            if (payment != null) {
                response.setPaymentStatus(payment.getStatus().name());
                response.setPaymentMethod(payment.getPaymentMethod().toString());
                response.setTransactionId(payment.getTransactionId());
            }

            return response;
        }).collect(Collectors.toList());

        apiResponse.setIsError(false);
        apiResponse.setStatusCode(HttpStatus.OK.value());
        apiResponse.setResult(bookingResponses);

        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @Transactional
    public ResponseEntity<APIResponse> cancelBooking(Long bookingId) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new CustomException(ExceptionMessages.BOOKING_NOT_FOUND + bookingId));

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepo.save(booking);

        booking.getSeats().forEach(seat -> {
            seat.setBooking(null);
            seatRepo.save(seat);
        });

        return ResponseEntity.ok(new APIResponse(HttpStatus.OK.value(), false,
                "Booking cancelled successfully with ID: " + bookingId));
    }
}
