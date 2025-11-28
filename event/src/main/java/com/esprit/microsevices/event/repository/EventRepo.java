package com.esprit.microsevices.event.repository;

import java.time.LocalDate;
import java.util.List;

import com.esprit.microsevices.event.entities.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface EventRepo extends JpaRepository<Event,Integer>{
    @Query(value="select * from event where user_id=?1",nativeQuery=true)
    List<Event> getEventsCreatedByOrganizer(Integer id);
    boolean existsByDateAndVenue(LocalDate date, String venue);


}