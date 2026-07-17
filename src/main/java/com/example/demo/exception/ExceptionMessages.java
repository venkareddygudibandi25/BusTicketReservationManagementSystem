package com.example.demo.exception;

public class ExceptionMessages {

    // ================= USER =================
    public static final String USER_ID_NULL = "User ID cannot be null";
    public static final String USER_NOT_FOUND = "User not found with ID: ";
    public static final String USER_ALREADY_EXISTS = "User already exists with email: ";
    public static final String INVALID_USER_ROLE = "Invalid role ID: ";
    public static final String OLD_PASSWORD_INCORRECT = "Old password is incorrect!";
    public static final String PASSWORD_RESET_SUCCESS = "Password reset successfully for User ID: ";

    // ================= BUS =================
    public static final String BUS_ID_NULL = "Bus ID cannot be null";
    public static final String BUS_NOT_FOUND = "Bus not found with ID: ";
    public static final String BUS_ALREADY_EXISTS = "Bus already exists with number: ";

    // ================= ROUTE =================
    public static final String ROUTE_ID_NULL = "Route ID cannot be null";
    public static final String ROUTE_NOT_FOUND = "Route not found with ID: ";
    public static final String ROUTE_ALREADY_EXISTS = "Route already exists between source and destination";

    // ================= TRIP =================
    public static final String TRIP_ID_NULL = "Trip ID cannot be null";
    public static final String TRIP_NOT_FOUND = "Trip not found with ID: ";

    // ================= BOOKING & PAYMENT =================
    public static final String BOOKING_NOT_FOUND = "Booking not found with ID: ";
    public static final String SEATS_ALREADY_BOOKED = "Some selected seats are already booked.";
    public static final String SEATS_INVALID = "Selected seats are invalid for this trip.";
    public static final String PAYMENT_FAILED = "Payment failed. Booking cancelled.";
    public static final String NO_BOOKINGS_FOUND_FOR_TRIP = "No bookings found for this trip.";

    // ================= AUTH =================
    public static final String UNAUTHORIZED = "You are not authorized to perform this action";
    public static final String INVALID_TOKEN = "Invalid or missing token.";
    public static final String TOKEN_EXPIRED = "Token has expired. Please log in again.";

    // ================= GENERAL =================
    public static final String INTERNAL_SERVER_ERROR = "Something went wrong, please try again later";
    public static final String INVALID_PAYMENT_METHOD = "Invalid payment method: ";

}
