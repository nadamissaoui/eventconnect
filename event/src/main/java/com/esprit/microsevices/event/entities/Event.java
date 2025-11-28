package com.esprit.microsevices.event.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
@Entity
@Table(name = "event")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer eventId;

    @Column(name = "event_name")
    private String name;

    private String category;
    private String venue;
    private LocalDate date;
    private LocalTime time;
    private Integer price;
    private String description;

    // 🔹 Lien vers User (Nada) : seulement l’ID du user
    @Column(name = "user_id")
    private Integer userId;

    // 🔹 Lien vers Booking (nada) : on garde aussi juste l’ID du booking (si besoin)
    @Column(name = "booking_id")
    private Integer bookingId;

    public Event() {}

    public Event(Integer eventId, String name, String category, String venue,
                 LocalDate date, LocalTime time, Integer price,
                 String description, Integer userId, Integer bookingId) {
        this.eventId = eventId;
        this.name = name;
        this.category = category;
        this.venue = venue;
        this.date = date;
        this.time = time;
        this.price = price;
        this.description = description;
        this.userId = userId;
        this.bookingId = bookingId;
    }

    // Getters & Setters
    public Integer getEventId() { return eventId; }
    public void setEventId(Integer eventId) { this.eventId = eventId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }
}
