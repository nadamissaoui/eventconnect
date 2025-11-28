package com.esprit.microsevices.event.Dto;


import com.esprit.microsevices.event.entities.Event;

public class EventWithOrganizerDTO {
    private Event event;
    private UserDto organizer;

    // Constructeurs
    public EventWithOrganizerDTO() {}

    public EventWithOrganizerDTO(Event event, UserDto organizer) {
        this.event = event;
        this.organizer = organizer;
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
}