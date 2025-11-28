package com.esprit.microsevices.event.Controller;

import com.esprit.microsevices.event.Dto.BookingDto;
import com.esprit.microsevices.event.Service.BookingService;
import com.esprit.microsevices.event.entities.Booking;
import com.esprit.microsevices.event.utility.GeneralUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("http://localhost:4200/")
@RestController
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // Créer une nouvelle réservation
    @PostMapping("/create")
    public ResponseEntity<String> createBooking(@RequestBody Booking booking) {
        try {
            BookingDto createdBooking = bookingService.createBooking(booking);
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Réservation créée avec succès. ID: " + createdBooking.getBookingId()),
                    HttpStatus.CREATED
            );
        } catch (RuntimeException e) {
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Erreur: " + e.getMessage()),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    // Obtenir toutes les réservations d'un utilisateur
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BookingDto>> getBookingsByUser(@PathVariable Integer userId) {
        try {
            List<BookingDto> bookings = bookingService.getBookingsByUser(userId);
            return new ResponseEntity<>(bookings, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Obtenir les réservations confirmées d'un utilisateur
    @GetMapping("/user/{userId}/confirmed")
    public ResponseEntity<List<BookingDto>> getConfirmedBookingsByUser(@PathVariable Integer userId) {
        try {
            List<BookingDto> bookings = bookingService.getConfirmedBookingsByUser(userId);
            return new ResponseEntity<>(bookings, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Annuler une réservation
    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingDto> cancelBooking(@PathVariable Integer bookingId) {
        try {
            BookingDto cancelledBooking = bookingService.cancelBooking(bookingId);
            return new ResponseEntity<>(cancelledBooking, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Confirmer une réservation
    @PutMapping("/{bookingId}/confirm")
    public ResponseEntity<BookingDto> confirmBooking(@PathVariable Integer bookingId) {
        try {
            BookingDto confirmedBooking = bookingService.confirmBooking(bookingId);
            return new ResponseEntity<>(confirmedBooking, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Obtenir le nombre de réservations pour un événement
    @GetMapping("/event/{eventId}/count")
    public ResponseEntity<String> getBookingCountForEvent(@PathVariable Integer eventId) {
        try {
            Long count = bookingService.getBookingCountForEvent(eventId);
            return new ResponseEntity<>(
                    GeneralUtil.toJson("bookingCount: " + count),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Erreur lors du comptage"),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    // Vérifier la disponibilité
    @GetMapping("/event/{eventId}/availability")
    public ResponseEntity<String> checkAvailability(
            @PathVariable Integer eventId,
            @RequestParam Integer tickets) {
        try {
            boolean available = bookingService.checkAvailability(eventId, tickets);
            return new ResponseEntity<>(
                    GeneralUtil.toJson("available: " + available),
                    HttpStatus.OK
            );
        } catch (RuntimeException e) {
            return new ResponseEntity<>(
                    GeneralUtil.toJson("Erreur: " + e.getMessage()),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    // Obtenir une réservation par ID
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingDto> getBookingById(@PathVariable Integer bookingId) {
        try {
            BookingDto booking = bookingService.getBookingById(bookingId);
            return new ResponseEntity<>(booking, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Obtenir toutes les réservations d'un événement
    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<BookingDto>> getBookingsByEvent(@PathVariable Integer eventId) {
        try {
            List<BookingDto> bookings = bookingService.getBookingsByEvent(eventId);
            return new ResponseEntity<>(bookings, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}