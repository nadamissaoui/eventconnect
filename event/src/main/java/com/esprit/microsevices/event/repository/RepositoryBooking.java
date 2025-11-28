package com.esprit.microsevices.event.repository;

import com.esprit.microsevices.event.entities.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepositoryBooking extends JpaRepository<Booking, Integer> {

    // Trouver toutes les réservations d'un utilisateur
    List<Booking> findByUserId(Integer userId);

    // Trouver toutes les réservations d'un événement
    List<Booking> findByEventId(Integer eventId);

    // Vérifier si un utilisateur a déjà réservé pour un événement
    boolean existsByEventIdAndUserId(Integer eventId, Integer userId);

    // Compter le nombre de réservations confirmées pour un événement
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.eventId = :eventId AND b.status = 'CONFIRMED'")
    Long countConfirmedBookingsByEventId(@Param("eventId") Integer eventId);

    // Trouver les réservations confirmées d'un utilisateur
    @Query("SELECT b FROM Booking b WHERE b.userId = :userId AND b.status = 'CONFIRMED'")
    List<Booking> findConfirmedBookingsByUserId(@Param("userId") Integer userId);

    // Compter le nombre total de tickets réservés pour un événement
    @Query("SELECT COALESCE(SUM(b.numberOfTickets), 0) FROM Booking b WHERE b.eventId = :eventId AND b.status = 'CONFIRMED'")
    Integer sumConfirmedTicketsByEventId(@Param("eventId") Integer eventId);
}