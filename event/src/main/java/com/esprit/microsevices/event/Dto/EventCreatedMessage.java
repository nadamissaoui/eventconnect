package com.esprit.microsevices.event.Dto;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO pour le message publié dans RabbitMQ lorsqu'un événement est créé
 */
public class EventCreatedMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Integer eventId;
    private String eventName;
    private String category;
    private String venue;
    private LocalDate date;
    private LocalTime time;
    private Integer price;
    private String description;
    private Integer organizerId;
    private String organizerName;
    private String message;
    
    // Constructeurs
    public EventCreatedMessage() {}
    
    public EventCreatedMessage(Integer eventId, String eventName, String category, 
                               String venue, LocalDate date, LocalTime time, 
                               Integer price, String description, Integer organizerId, 
                               String organizerName) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.category = category;
        this.venue = venue;
        this.date = date;
        this.time = time;
        this.price = price;
        this.description = description;
        this.organizerId = organizerId;
        this.organizerName = organizerName;
        this.message = String.format("Nouvel événement créé: %s le %s à %s", 
                                 eventName, date, venue);
    }
    
    // Getters & Setters
    public Integer getEventId() { return eventId; }
    public void setEventId(Integer eventId) { this.eventId = eventId; }
    
    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }
    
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
    
    public Integer getOrganizerId() { return organizerId; }
    public void setOrganizerId(Integer organizerId) { this.organizerId = organizerId; }
    
    public String getOrganizerName() { return organizerName; }
    public void setOrganizerName(String organizerName) { this.organizerName = organizerName; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    @Override
    public String toString() {
        return "EventCreatedMessage{" +
                "eventId=" + eventId +
                ", eventName='" + eventName + '\'' +
                ", category='" + category + '\'' +
                ", venue='" + venue + '\'' +
                ", date=" + date +
                ", time=" + time +
                ", organizerId=" + organizerId +
                ", message='" + message + '\'' +
                '}';
    }
}


