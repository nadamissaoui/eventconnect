package com.esprit.microsevices.event.Controller;

import java.util.List;

import com.esprit.microsevices.event.Service.EventCategoryService;
import com.esprit.microsevices.event.entities.EventCategory;
import com.esprit.microsevices.event.utility.GeneralUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;



@CrossOrigin("http://localhost:4200/")
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    EventCategoryService eventCategoryService;

    @GetMapping("/getall")
    public ResponseEntity<List<EventCategory>> getAllEvents(){
        return new ResponseEntity<List<EventCategory>>(eventCategoryService.getAllCategories(),HttpStatus.OK);
    }

    @PostMapping("/add/{category}")
    public ResponseEntity<String> addCategory(@PathVariable String category){
        return new ResponseEntity<String>(GeneralUtil.toJson("result"+eventCategoryService.addEventCategory(category)),HttpStatus.CREATED);
    }

    @PutMapping("/update/{category}/{updateCategory}")
    public ResponseEntity<String> updateCategory(@PathVariable String category, @PathVariable String updateCategory){
        return new ResponseEntity<String>(GeneralUtil.toJson("result"+eventCategoryService.updateEventCategory(category, updateCategory)),HttpStatus.CREATED);
    }

    @DeleteMapping("/delete/{category}")
    public ResponseEntity<String> deleteCategory(@PathVariable String category){
        try {
            // Spring devrait décoder automatiquement, mais on s'assure que c'est bien fait
            String decodedCategory = java.net.URLDecoder.decode(category, "UTF-8");
            System.out.println("Catégorie reçue (encodée): " + category);
            System.out.println("Catégorie décodée: " + decodedCategory);
            
            boolean deleted = eventCategoryService.deleteEventCategory(decodedCategory);
            if (deleted) {
                return new ResponseEntity<String>(
                    GeneralUtil.toJson("Catégorie '" + decodedCategory + "' supprimée avec succès"),
                    HttpStatus.OK
                );
            } else {
                return new ResponseEntity<String>(
                    GeneralUtil.toJson("Erreur: Catégorie '" + decodedCategory + "' non trouvée"),
                    HttpStatus.NOT_FOUND
                );
            }
        } catch (Exception e) {
            System.out.println("Exception lors de la suppression: " + e.getMessage());
            e.printStackTrace();
            return new ResponseEntity<String>(
                GeneralUtil.toJson("Erreur lors de la suppression: " + e.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    /**
     * Endpoint pour initialiser les catégories par défaut
     */
    @PostMapping("/init-default")
    public ResponseEntity<String> initializeDefaultCategories(){
        try {
            int count = eventCategoryService.initializeDefaultCategories();
            return new ResponseEntity<String>(
                GeneralUtil.toJson("Initialisé " + count + " catégories par défaut"),
                HttpStatus.OK
            );
        } catch (Exception e) {
            return new ResponseEntity<String>(
                GeneralUtil.toJson("Erreur lors de l'initialisation: " + e.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

}
