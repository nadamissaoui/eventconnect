package com.esprit.microsevices.event.repository;

import com.esprit.microsevices.event.entities.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface EventCategoryRepo extends JpaRepository<EventCategory, Integer> {

    EventCategory findByCategory(String category);

}