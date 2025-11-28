package com.esprit.microsevices.event.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer bookingId;

    @Column(nullable = false)
    private LocalDate bookingDate;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private String status = "PENDING"; // PENDING, CONFIRMED, CANCELLED

    @Column(nullable = false)
    private Integer eventId;

    @Column(nullable = false)
    private Integer userId;

    private Integer numberOfTickets = 1;

    private Double totalAmount = 0.0;

    private String paymentStatus = "PENDING";

    @Column(unique = true)
    private String bookingReference;

    // Constructeurs
    public Booking() {
        this.createdAt = LocalDateTime.now();
        this.bookingDate = LocalDate.now();
        this.bookingReference = generateBookingReference();
    }

    public Booking(Integer eventId, Integer userId) {
        this();
        this.eventId = eventId;
        this.userId = userId;
    }

    public Booking(Integer eventId, Integer userId, Integer numberOfTickets, Double totalAmount) {
        this(eventId, userId);
        this.numberOfTickets = numberOfTickets;
        this.totalAmount = totalAmount;
    }

    // Méthode pour générer une référence unique
    private String generateBookingReference() {
        return "BK" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    // Getters et Setters
    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getEventId() { return eventId; }
    public void setEventId(Integer eventId) { this.eventId = eventId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getNumberOfTickets() { return numberOfTickets; }
    public void setNumberOfTickets(Integer numberOfTickets) { this.numberOfTickets = numberOfTickets; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getBookingReference() { return bookingReference; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }
}