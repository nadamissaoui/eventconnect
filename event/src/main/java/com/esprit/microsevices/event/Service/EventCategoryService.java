package com.esprit.microsevices.event.Service;

import com.esprit.microsevices.event.repository.EventCategoryRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;
import com.esprit.microsevices.event.entities.EventCategory;

@Service
public class EventCategoryService {

    @Autowired
    EventCategoryRepo eventCategoryRepo;

    public boolean updateEventCategory(String eventCategory, String newEventCategory) {

        try {
            EventCategory category = eventCategoryRepo.findByCategory(eventCategory);
            category.setCategory(newEventCategory);
            eventCategoryRepo.save(category);
            return true;
        }
        catch(Exception exception) {
            System.out.println("Error while updatinf event category"+exception.getMessage());
        }
        return false;
    }

    public List<EventCategory> getAllCategories(){

        return eventCategoryRepo.findAll();
    }

    public boolean addEventCategory(String category) {
        try {
            eventCategoryRepo.save(new EventCategory(category));
            return true;}
        catch(Exception exception) {
            System.out.println("Error while adding category "+exception.getMessage());
        }
        return false;
    }

    public boolean deleteEventCategory(String eventCategory) {
        try {
            // Nettoyer le nom de la catégorie (trim)
            String cleanCategory = eventCategory != null ? eventCategory.trim() : "";
            System.out.println("Tentative de suppression de la catégorie: '" + cleanCategory + "'");
            
            // Chercher la catégorie
            EventCategory category = eventCategoryRepo.findByCategory(cleanCategory);
            
            if (category == null) {
                System.out.println("ERREUR: Catégorie non trouvée dans la base de données: '" + cleanCategory + "'");
                // Afficher toutes les catégories disponibles pour debug
                List<EventCategory> allCategories = eventCategoryRepo.findAll();
                System.out.println("Catégories disponibles dans la base:");
                for (EventCategory cat : allCategories) {
                    System.out.println("  - ID: " + cat.getCategoryId() + ", Nom: '" + cat.getCategory() + "'");
                }
                return false;
            }
            
            System.out.println("Catégorie trouvée - ID: " + category.getCategoryId() + ", Nom: '" + category.getCategory() + "'");
            eventCategoryRepo.delete(category);
            System.out.println("✓ Catégorie supprimée avec succès: " + cleanCategory);
            return true;
        }
        catch(Exception exception) {
            System.out.println("ERREUR lors de la suppression de la catégorie: " + exception.getMessage());
            exception.printStackTrace();
        }
        return false;
    }

    /**
     * Initialise les catégories par défaut si elles n'existent pas
     * @return Le nombre de catégories créées
     */
    public int initializeDefaultCategories() {
        List<String> defaultCategories = Arrays.asList(
            "Musique", "Sport", "Culture", "Food", "Tech", 
            "Business", "Art", "Education", "Cinema", "Theatre", 
            "Concert", "Festival"
        );
        
        int count = 0;
        for (String categoryName : defaultCategories) {
            if (eventCategoryRepo.findByCategory(categoryName) == null) {
                try {
                    eventCategoryRepo.save(new EventCategory(categoryName));
                    count++;
                    System.out.println("Catégorie créée: " + categoryName);
                } catch (Exception e) {
                    System.out.println("Erreur lors de la création de la catégorie " + categoryName + ": " + e.getMessage());
                }
            }
        }
        return count;
    }

}
