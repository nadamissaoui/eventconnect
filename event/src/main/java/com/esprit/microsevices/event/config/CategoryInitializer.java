package com.esprit.microsevices.event.config;

import com.esprit.microsevices.event.entities.EventCategory;
import com.esprit.microsevices.event.repository.EventCategoryRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class CategoryInitializer implements CommandLineRunner {

    @Autowired
    private EventCategoryRepo eventCategoryRepo;

    // Liste des catégories par défaut
    private static final List<String> DEFAULT_CATEGORIES = Arrays.asList(
        "Musique",
        "Sport",
        "Culture",
        "Food",
        "Tech",
        "Business",
        "Art",
        "Education",
        "Cinema",
        "Theatre",
        "Concert",
        "Festival"
    );

    @Override
    public void run(String... args) throws Exception {
        // Vérifier si des catégories existent déjà
        if (eventCategoryRepo.count() == 0) {
            System.out.println("=== Initialisation des catégories par défaut ===");
            
            for (String categoryName : DEFAULT_CATEGORIES) {
                // Vérifier si la catégorie n'existe pas déjà
                if (eventCategoryRepo.findByCategory(categoryName) == null) {
                    EventCategory category = new EventCategory(categoryName);
                    eventCategoryRepo.save(category);
                    System.out.println("✓ Catégorie créée: " + categoryName);
                }
            }
            
            System.out.println("=== " + eventCategoryRepo.count() + " catégories initialisées ===");
        } else {
            System.out.println("=== " + eventCategoryRepo.count() + " catégories déjà présentes ===");
        }
    }
}


