package com.esprit.microsevices.event.clients;


import com.esprit.microsevices.event.Dto.BookingDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "booking-service", url = "${booking.service.url:http://localhost:8083}")
public interface BookingClient {

    /**
     * Récupérer une réservation par son ID
     */
    @GetMapping("/bookings/{id}")
    BookingDto getBookingById(@PathVariable("id") Integer id);

    /**
     * Récupérer toutes les réservations d'un événement
     */
    @GetMapping("/bookings/event/{eventId}")
    List<BookingDto> getBookingsByEvent(@PathVariable("eventId") Integer eventId);

    /**
     * Récupérer les réservations d'un utilisateur
     */
    @GetMapping("/bookings/user/{userId}")
    List<BookingDto> getBookingsByUser(@PathVariable("userId") Integer userId);

    /**
     * Compter le nombre de réservations pour un événement
     */
    @GetMapping("/bookings/event/{eventId}/count")
    Integer getBookingCountByEvent(@PathVariable("eventId") Integer eventId);

    /**
     * Vérifier si un événement a des réservations
     */
    @GetMapping("/bookings/event/{eventId}/exists")
    Boolean eventHasBookings(@PathVariable("eventId") Integer eventId);

    /**
     * Créer une nouvelle réservation (optionnel)
     */
    @PostMapping("/bookings")
    BookingDto createBooking(@RequestBody BookingDto bookingDTO);
}