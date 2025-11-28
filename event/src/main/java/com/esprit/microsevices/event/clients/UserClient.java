package com.esprit.microsevices.event.clients;


import com.esprit.microsevices.event.Dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "user-service", url = "${user.service.url:http://localhost:8082}")
public interface UserClient {

    /**
     * Récupérer un utilisateur par son ID
     */
    @GetMapping("/users/{id}")
    UserDto getUserById(@PathVariable("id") Integer id);

    /**
     * Récupérer un organisateur par son ID
     */
    @GetMapping("/users/organizer/{id}")
    UserDto getOrganizerById(@PathVariable("id") Integer id);

    /**
     * Récupérer tous les utilisateurs (optionnel)
     */
    @GetMapping("/users")
    List<UserDto> getAllUsers();

    /**
     * Vérifier si un utilisateur existe
     */
    @GetMapping("/users/{id}/exists")
    Boolean userExists(@PathVariable("id") Integer id);

    /**
     * Récupérer les utilisateurs par rôle
     */
    @GetMapping("/users/role/{role}")
    List<UserDto> getUsersByRole(@PathVariable("role") String role);
}