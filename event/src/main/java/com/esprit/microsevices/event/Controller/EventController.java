package com.esprit.microsevices.event.Controller;

import com.esprit.microsevices.event.Service.EventService;
import com.esprit.microsevices.event.Dto.EventWithDetailsDTO;
import com.esprit.microsevices.event.Dto.EventWithOrganizerDTO;
import com.esprit.microsevices.event.entities.Event;
import com.esprit.microsevices.event.utility.GeneralUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("http://localhost:4200/")
@RestController
@RequestMapping("/event")
public class EventController {

    @Autowired
    EventService eventService;

    // === ENDPOINTS EXISTANTS (à conserver) ===

    @GetMapping("/getEvent/{id}")
    public ResponseEntity<Event> getEvent(@PathVariable Integer id) {
        return new ResponseEntity<Event>(eventService.getEvent(id), HttpStatus.OK);
    }

    @PostMapping("/addEvent")
    public ResponseEntity<String> addEvent(@RequestBody Event event) {
        try {
            eventService.addEvent(event);
            return new ResponseEntity<>(GeneralUtil.toJson("added"), HttpStatus.OK);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Conflit")) {
                return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
            }
            return new ResponseEntity<>("Erreur lors de l'ajout.", HttpStatus.BAD_REQUEST);
        }
    }


    @PutMapping("/updateEvent/{id}")
    public ResponseEntity<String> updateEvent(@PathVariable Integer id, @RequestBody Event event) {
        eventService.updateEvent(id, event);
        return new ResponseEntity<String>(GeneralUtil.toJson("updated"), HttpStatus.OK);
    }

    @DeleteMapping("/deleteEvent/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable Integer id) {
        try {
            eventService.deleteEvent(id);
            return ResponseEntity.ok("Event deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }


    @GetMapping("/getAllEvents")
    public ResponseEntity<List<Event>> getEventsList() {
        return new ResponseEntity<List<Event>>(eventService.getAllEvents(), HttpStatus.OK);
    }

    /**
     * Retourne la liste des événements créés par un organisateur
     */
    @GetMapping("/getEventByOrganizer/{id}")
    public ResponseEntity<List<Event>> getEventsByOrganizer(@PathVariable Integer id) {
        return new ResponseEntity<List<Event>>(eventService.getEventsByOragnizer(id), HttpStatus.OK);
    }

    @GetMapping("/getcount")
    public ResponseEntity<String> getEventCount() {
        return new ResponseEntity<>(GeneralUtil.toJson(eventService.getEventsCount()), HttpStatus.OK);
    }

    // === NOUVEAUX ENDPOINTS AVEC COMMUNICATION SYNCHRONE ===

    /**
     * Récupérer un événement avec tous les détails (organisateur + réservation)
     */
    @GetMapping("/with-details/{id}")
    public ResponseEntity<EventWithDetailsDTO> getEventWithDetails(@PathVariable Integer id) {
        try {
            EventWithDetailsDTO eventWithDetails = eventService.getEventWithDetails(id);
            return new ResponseEntity<>(eventWithDetails, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Endpoint pour événements avec informations organisateur
     */
    @GetMapping("/organizer-with-details/{id}")
    public ResponseEntity<List<EventWithOrganizerDTO>> getEventsByOrganizerWithDetails(@PathVariable Integer id) {
        try {
            List<EventWithOrganizerDTO> events = eventService.getEventsByOrganizerWithDetails(id);
            return new ResponseEntity<>(events, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Création avec validation de l'utilisateur
     */
    @PostMapping("/add-with-validation")
    public ResponseEntity<String> addEventWithValidation(@RequestBody Event event) {
        try {
            Event savedEvent = eventService.addEventWithUserValidation(event);
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Event created successfully with ID: " + savedEvent.getEventId()),
                    HttpStatus.CREATED
            );
        } catch (RuntimeException e) {
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Error: " + e.getMessage()),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    /**
     * Récupérer tous les événements avec les détails des organisateurs
     */
    @GetMapping("/all-with-organizers")
    public ResponseEntity<List<EventWithOrganizerDTO>> getAllEventsWithOrganizers() {
        try {
            List<EventWithOrganizerDTO> events = eventService.getAllEventsWithOrganizers();
            return new ResponseEntity<>(events, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Récupérer les statistiques d'un événement
     */
    @GetMapping("/stats/{id}")
    public ResponseEntity<EventService.EventStatsDTO> getEventStats(@PathVariable Integer id) {
        try {
            EventService.EventStatsDTO stats = eventService.getEventStats(id);
            return new ResponseEntity<>(stats, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Vérifier si un événement a des réservations
     */
    @GetMapping("/has-bookings/{id}")
    public ResponseEntity<String> eventHasBookings(@PathVariable Integer id) {
        try {
            boolean hasBookings = eventService.eventHasBookings(id);
            return new ResponseEntity<>(
                    GeneralUtil.toJson("hasBookings: " + hasBookings),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Error checking bookings"),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    /**
     * Récupérer le nom de l'événement par ID (avec validation)
     */
    @GetMapping("/name/{id}")
    public ResponseEntity<String> getEventName(@PathVariable Integer id) {
        try {
            String eventName = eventService.getEventNameById(id);
            return new ResponseEntity<>(
                    GeneralUtil.toJson("eventName: " + eventName),
                    HttpStatus.OK
            );
        } catch (RuntimeException e) {
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Event not found"),
                    HttpStatus.NOT_FOUND
            );
        }
    }

    // === ENDPOINTS DE SANTÉ ET TEST ===

    /**
     * Endpoint de santé pour vérifier la communication avec les autres services
     */
    @GetMapping("/health-check")
    public ResponseEntity<String> healthCheck() {
        try {
            long eventCount = eventService.getAllEvents().size();
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Service Event is running. Total events: " + eventCount),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Service Event has issues"),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    /**
     * Test de communication avec le service User
     */
    @GetMapping("/test-user-communication/{userId}")
    public ResponseEntity<String> testUserCommunication(@PathVariable Integer userId) {
        try {
            // Cette méthode testera indirectement la communication avec UserService
            Event testEvent = new Event();
            testEvent.setUserId(userId);
            testEvent.setName("Test Event");
            testEvent.setCategory("Test");
            testEvent.setVenue("Test Venue");
            testEvent.setPrice(0);

            eventService.addEventWithUserValidation(testEvent);
            return new ResponseEntity<>(
                    GeneralUtil.toJson("User communication test successful"),
                    HttpStatus.OK
            );
        } catch (RuntimeException e) {
            return new ResponseEntity<>(
                    GeneralUtil.toJson("User communication test failed: " + e.getMessage()),
                    HttpStatus.BAD_REQUEST
            );
        }
    }
    @Value("${welcome.message}") private String welcomeMessage;
    @GetMapping ("/welcome") public String welcome () { return welcomeMessage;
    }
}