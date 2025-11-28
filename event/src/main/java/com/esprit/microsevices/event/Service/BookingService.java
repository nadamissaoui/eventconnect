package com.esprit.microsevices.event.Service;

import com.esprit.microsevices.event.Dto.BookingDto;
import com.esprit.microsevices.event.entities.Booking;
import com.esprit.microsevices.event.entities.Event;
import com.esprit.microsevices.event.repository.EventRepo;
import com.esprit.microsevices.event.repository.RepositoryBooking;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final RepositoryBooking bookingRepository;
    private final EventRepo eventRepo; // Corriger le nom

    public BookingService(RepositoryBooking bookingRepository, EventRepo eventRepo) {
        this.bookingRepository = bookingRepository;
        this.eventRepo = eventRepo; // Corriger l'assignation
    }

    // Créer une réservation
    public BookingDto createBooking(Booking booking) {
        // Vérifier si l'événement existe
        Event event = eventRepo.findById(booking.getEventId()) // Utiliser eventRepo
                .orElseThrow(() -> new RuntimeException("Événement non trouvé"));

        // Vérifier si l'utilisateur est déjà inscrit
        if (bookingRepository.existsByEventIdAndUserId(booking.getEventId(), booking.getUserId())) {
            throw new RuntimeException("Vous êtes déjà inscrit à cet événement");
        }

        // Calculer le montant total si non fourni
        if (booking.getTotalAmount() == null || booking.getTotalAmount() == 0.0) {
            booking.setTotalAmount((double)(event.getPrice() * booking.getNumberOfTickets()));
        }

        Booking savedBooking = bookingRepository.save(booking);
        return convertToDto(savedBooking);
    }

    // Obtenir toutes les réservations d'un utilisateur
    public List<BookingDto> getBookingsByUser(Integer userId) {
        List<Booking> bookings = bookingRepository.findByUserId(userId);
        return bookings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Obtenir les réservations confirmées d'un utilisateur
    public List<BookingDto> getConfirmedBookingsByUser(Integer userId) {
        List<Booking> bookings = bookingRepository.findConfirmedBookingsByUserId(userId);
        return bookings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Annuler une réservation
    public BookingDto cancelBooking(Integer bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        booking.setStatus("CANCELLED");
        booking.setPaymentStatus("REFUNDED");

        Booking cancelledBooking = bookingRepository.save(booking);
        return convertToDto(cancelledBooking);
    }

    // Confirmer une réservation
    public BookingDto confirmBooking(Integer bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("PAID");

        Booking confirmedBooking = bookingRepository.save(booking);
        return convertToDto(confirmedBooking);
    }

    // Obtenir le nombre de réservations pour un événement
    public Long getBookingCountForEvent(Integer eventId) {
        return bookingRepository.countConfirmedBookingsByEventId(eventId);
    }

    // Obtenir le nombre total de tickets réservés pour un événement
    public Integer getTotalTicketsBookedForEvent(Integer eventId) {
        return bookingRepository.sumConfirmedTicketsByEventId(eventId);
    }

    // Vérifier la disponibilité - VERSION SIMPLIFIÉE
    public boolean checkAvailability(Integer eventId, Integer requestedTickets) {
        // Vérifier simplement si l'événement existe
        Event event = eventRepo.findById(eventId) // Utiliser eventRepo
                .orElseThrow(() -> new RuntimeException("Événement non trouvé"));

        // Logique simplifiée : toujours disponible si l'événement existe
        // Ou vous pouvez mettre une limite fixe
        Integer totalBookedTickets = getTotalTicketsBookedForEvent(eventId);
        return (totalBookedTickets + requestedTickets) <= 1000; // Limite arbitraire
    }

    // Vérifier si un événement a de la place
    public boolean hasAvailableSpots(Integer eventId) {
        try {
            Event event = eventRepo.findById(eventId) // Utiliser eventRepo
                    .orElseThrow(() -> new RuntimeException("Événement non trouvé"));

            Integer totalBookedTickets = getTotalTicketsBookedForEvent(eventId);
            // Utiliser une limite fixe de 1000 places
            return totalBookedTickets < 1000;
        } catch (Exception e) {
            return false;
        }
    }

    // Convertir Entity en DTO
    private BookingDto convertToDto(Booking booking) {
        BookingDto dto = new BookingDto();
        dto.setBookingId(booking.getBookingId());
        dto.setBookingDate(booking.getBookingDate());
        dto.setCreatedAt(booking.getCreatedAt());
        dto.setStatus(booking.getStatus());
        dto.setEventId(booking.getEventId());
        dto.setUserId(booking.getUserId());
        dto.setNumberOfTickets(booking.getNumberOfTickets());
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setPaymentStatus(booking.getPaymentStatus());
        return dto;
    }

    // Convertir DTO en Entity
    public Booking convertToEntity(BookingDto dto) {
        Booking booking = new Booking();
        booking.setBookingId(dto.getBookingId());
        booking.setBookingDate(dto.getBookingDate());
        booking.setCreatedAt(dto.getCreatedAt());
        booking.setStatus(dto.getStatus());
        booking.setEventId(dto.getEventId());
        booking.setUserId(dto.getUserId());
        booking.setNumberOfTickets(dto.getNumberOfTickets());
        booking.setTotalAmount(dto.getTotalAmount());
        booking.setPaymentStatus(dto.getPaymentStatus());
        return booking;
    }

    // Obtenir une réservation par ID
    public BookingDto getBookingById(Integer bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
        return convertToDto(booking);
    }

    // Obtenir toutes les réservations d'un événement
    public List<BookingDto> getBookingsByEvent(Integer eventId) {
        List<Booking> bookings = bookingRepository.findByEventId(eventId);
        return bookings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
}