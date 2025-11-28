package com.esprit.microsevices.event.Dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingDto {
    private Integer bookingId;
    private LocalDate bookingDate;
    private LocalDateTime createdAt;
    private String status; // PENDING, CONFIRMED, CANCELLED
    private Integer eventId;
    private Integer userId;
    private Integer numberOfTickets;
    private Double totalAmount;
    private String paymentStatus;

    // Constructeurs
    public BookingDto() {}

    public BookingDto(Integer bookingId, LocalDate bookingDate, String status,
                      Integer eventId, Integer userId) {
        this.bookingId = bookingId;
        this.bookingDate = bookingDate;
        this.status = status;
        this.eventId = eventId;
        this.userId = userId;
    }

    // Getters & Setters
    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getEventId() {
        return eventId;
    }

    public void setEventId(Integer eventId) {
        this.eventId = eventId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getNumberOfTickets() {
        return numberOfTickets;
    }

    public void setNumberOfTickets(Integer numberOfTickets) {
        this.numberOfTickets = numberOfTickets;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    @Override
    public String toString() {
        return "BookingDTO{" +
                "bookingId=" + bookingId +
                ", bookingDate=" + bookingDate +
                ", createdAt=" + createdAt +
                ", status='" + status + '\'' +
                ", eventId=" + eventId +
                ", userId=" + userId +
                ", numberOfTickets=" + numberOfTickets +
                ", totalAmount=" + totalAmount +
                ", paymentStatus='" + paymentStatus + '\'' +
                '}';
    }
}