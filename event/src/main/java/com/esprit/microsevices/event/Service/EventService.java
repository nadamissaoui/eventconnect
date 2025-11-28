package com.esprit.microsevices.event.Service;

import com.esprit.microsevices.event.Dto.BookingDto;
import com.esprit.microsevices.event.Dto.EventWithDetailsDTO;
import com.esprit.microsevices.event.Dto.EventWithOrganizerDTO;
import com.esprit.microsevices.event.Dto.UserDto;
import com.esprit.microsevices.event.clients.BookingClient;
import com.esprit.microsevices.event.clients.UserClient;

import com.esprit.microsevices.event.entities.Event;
import com.esprit.microsevices.event.repository.EventRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {

    @Autowired
    private EventRepo eventRepo;

    @Autowired
    private UserClient userClient;

    @Autowired
    private BookingClient bookingClient;

    @Autowired
    private EventPublisher eventPublisher;

    // === MÉTHODES EXISTANTES (à conserver) ===

    public Event getEvent(int id) {
        return eventRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
    }

    public String getEventNameById(int id) {
        return getEvent(id).getName();
    }

    public void addEvent(Event event) {

        // Vérifier si un événement existe déjà au même lieu + même date
        if (eventRepo.existsByDateAndVenue(event.getDate(), event.getVenue())) {
            throw new RuntimeException("Conflit : un événement existe déjà à cette date et dans ce lieu !");
        }

        Event savedEvent = eventRepo.save(event);

        // RabbitMQ
        eventPublisher.publishEventCreated(savedEvent);
    }


    public List<Event> getAllEvents(){
        return eventRepo.findAll();
    }

    public void updateEvent(Integer eventId, Event event) {
        Event storedEvent = getEvent(eventId);

        if(!event.getCategory().equals(storedEvent.getCategory()))
            storedEvent.setCategory(event.getCategory());

        if(!event.getDate().equals(storedEvent.getDate()))
            storedEvent.setDate(event.getDate());

        if(!event.getDescription().contentEquals(storedEvent.getDescription()))
            storedEvent.setDescription(event.getDescription());

        if(!event.getVenue().contentEquals(storedEvent.getVenue()))
            storedEvent.setVenue(event.getVenue());

        if(!event.getPrice().equals(storedEvent.getPrice()))
            storedEvent.setPrice(event.getPrice());

        if(!event.getName().contentEquals(storedEvent.getName()))
            storedEvent.setName(event.getName());

        eventRepo.save(storedEvent);
    }

    public void deleteEvent(Integer eventId) {

        if (eventHasBookings(eventId)) {
            throw new RuntimeException("Cannot delete event with existing bookings");
        }

        if (!eventRepo.existsById(eventId)) {
            throw new RuntimeException("Event not found");
        }

        eventRepo.deleteById(eventId);
    }


    public List<Event> getEventsByOragnizer(Integer id) {
        return eventRepo.getEventsCreatedByOrganizer(id);
    }

    public String getEventsCount() {
        return String.valueOf(eventRepo.count());
    }

    // === NOUVELLES MÉTHODES AVEC COMMUNICATION SYNCHRONE ===

    /**
     * Récupérer un événement avec tous les détails (organisateur + réservation)
     */
    public EventWithDetailsDTO getEventWithDetails(Integer eventId) {
        Event event = getEvent(eventId);

        // Appel synchrone au service User
        UserDto organizer = userClient.getUserById(event.getUserId());
        if (organizer == null) {
            throw new RuntimeException("Organizer not found with id: " + event.getUserId());
        }

        // Appel synchrone au service Booking (optionnel)
        BookingDto booking = null;
        if (event.getBookingId() != null) {
            booking = bookingClient.getBookingById(event.getBookingId());
        }

        return new EventWithDetailsDTO(event, organizer, booking);
    }

    /**
     * Récupérer les événements d'un organisateur avec ses informations
     */
    public List<EventWithOrganizerDTO> getEventsByOrganizerWithDetails(Integer organizerId) {
        // Vérifier que l'organisateur existe
        UserDto organizer = userClient.getOrganizerById(organizerId);
        if (organizer == null) {
            throw new RuntimeException("Organizer not found with id: " + organizerId);
        }

        List<Event> events = eventRepo.getEventsCreatedByOrganizer(organizerId);

        return events.stream()
                .map(event -> new EventWithOrganizerDTO(event, organizer))
                .collect(Collectors.toList());
    }

    /**
     * Créer un événement avec validation de l'organisateur
     */
    public Event addEventWithUserValidation(Event event) {
        // Vérification synchrone que l'utilisateur existe
        UserDto user = userClient.getUserById(event.getUserId());
        if (user == null) {
            throw new RuntimeException("User not found with id: " + event.getUserId());
        }

        // Vérifier que l'utilisateur a le rôle d'organisateur
        if (!"ORGANIZER".equals(user.getRole()) && !"ADMIN".equals(user.getRole())) {
            throw new RuntimeException("User is not an organizer");
        }

        Event savedEvent = eventRepo.save(event);
        // Publier un message dans RabbitMQ de manière asynchrone
        eventPublisher.publishEventCreated(savedEvent);
        return savedEvent;
    }

    /**
     * Récupérer les statistiques d'un événement avec les réservations
     */
    public EventStatsDTO getEventStats(Integer eventId) {
        Event event = getEvent(eventId);

        // Appel synchrone pour compter les réservations
        Integer bookingCount = bookingClient.getBookingCountByEvent(eventId);

        // Appel synchrone pour récupérer l'organisateur
        UserDto organizer = userClient.getUserById(event.getUserId());

        return new EventStatsDTO(event, organizer, bookingCount);
    }

    /**
     * Vérifier si un événement a des réservations
     */
    public boolean eventHasBookings(Integer eventId) {
        return bookingClient.eventHasBookings(eventId);
    }

    /**
     * Récupérer tous les événements avec les détails des organisateurs
     */
    public List<EventWithOrganizerDTO> getAllEventsWithOrganizers() {
        List<Event> events = eventRepo.findAll();

        return events.stream()
                .map(event -> {
                    try {
                        UserDto organizer = userClient.getUserById(event.getUserId());
                        return new EventWithOrganizerDTO(event, organizer);
                    } catch (Exception e) {
                        // En cas d'erreur, retourner l'événement sans organisateur
                        System.out.println("Error fetching organizer for event " + event.getEventId() + ": " + e.getMessage());
                        return new EventWithOrganizerDTO(event, null);
                    }
                })
                .collect(Collectors.toList());
    }

    // === CLASSE INTERNE POUR LES STATISTIQUES ===

    public static class EventStatsDTO {
        private Event event;
        private UserDto organizer;
        private Integer bookingCount;
        private Double totalRevenue;

        public EventStatsDTO(Event event, UserDto organizer, Integer bookingCount) {
            this.event = event;
            this.organizer = organizer;
            this.bookingCount = bookingCount;
            this.bookingCount = bookingCount * event.getPrice();
        }

        // Getters & Setters
        public Event getEvent() { return event; }
        public void setEvent(Event event) { this.event = event; }

        public UserDto
        getOrganizer() { return organizer; }
        public void setOrganizer(UserDto organizer) { this.organizer = organizer; }

        public Integer getBookingCount() { return bookingCount; }
        public void setBookingCount(Integer bookingCount) { this.bookingCount = bookingCount; }

        public Double getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(Double totalRevenue) { this.totalRevenue = totalRevenue; }
    }
}