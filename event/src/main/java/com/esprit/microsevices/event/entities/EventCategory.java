package com.esprit.microsevices.event.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id; // ✅ bon import
import jakarta.persistence.Table;

@Entity
@Table(name = "event_category")
public class EventCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ✅ bonne pratique
    private Integer categoryId;

    private String category;

    public EventCategory() {
        super();
    }

    public EventCategory(String category) {
        this.category = category;
    }

    public EventCategory(Integer categoryId, String category) {
        super();
        this.categoryId = categoryId;
        this.category = category;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
