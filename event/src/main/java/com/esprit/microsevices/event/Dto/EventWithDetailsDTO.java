package com.esprit.microsevices.event.Dto;


import com.esprit.microsevices.event.entities.Event;

public class EventWithDetailsDTO {
    private Event event;
    private UserDto organizer;
    private BookingDto booking;

    // Constructeurs
    public EventWithDetailsDTO() {}

    public EventWithDetailsDTO(Event event, UserDto organizer, BookingDto booking) {
        this.event = event;
        this.organizer = organizer;
        this.booking = booking;
    }

    // Getters & Setters
    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public UserDto getOrganizer() {
        return organizer;
    }

    public void setOrganizer(UserDto organizer) {
        this.organizer = organizer;
    }

    public BookingDto getBooking() {
        return booking;
    }

    public void setBooking(BookingDto booking) {
        this.booking = booking;
    }
}