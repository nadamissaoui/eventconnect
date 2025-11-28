package com.esprit.microsevices.event.Service;

import com.esprit.microsevices.event.Dto.EventCreatedMessage;
import com.esprit.microsevices.event.Dto.UserDto;
import com.esprit.microsevices.event.clients.UserClient;
import com.esprit.microsevices.event.config.RabbitMQConfig;
import com.esprit.microsevices.event.entities.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service pour publier des messages dans RabbitMQ
 * lorsqu'un événement est créé
 */
@Service
public class EventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(EventPublisher.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private UserClient userClient;

    /**
     * Publie un message dans RabbitMQ lorsqu'un événement est créé
     * 
     * @param event L'événement qui vient d'être créé
     */
    public void publishEventCreated(Event event) {
        try {
            logger.info("📤 Publication du message pour l'événement créé: {}", event.getEventId());
            
            // Récupérer les informations de l'organisateur (optionnel, peut être null)
            String organizerName = "Organisateur inconnu";
            try {
                UserDto organizer = userClient.getUserById(event.getUserId());
                if (organizer != null) {
                    if (organizer.getFirstName() != null && organizer.getLastName() != null) {
                        organizerName = organizer.getFirstName() + " " + organizer.getLastName();
                    } else if (organizer.getUsername() != null) {
                        organizerName = organizer.getUsername();
                    } else {
                        organizerName = "Organisateur #" + event.getUserId();
                    }
                }
            } catch (Exception e) {
                logger.warn("Impossible de récupérer l'organisateur pour l'événement {}: {}", 
                           event.getEventId(), e.getMessage());
            }

            // Créer le message
            EventCreatedMessage message = new EventCreatedMessage(
                event.getEventId(),
                event.getName(),
                event.getCategory(),
                event.getVenue(),
                event.getDate(),
                event.getTime(),
                event.getPrice(),
                event.getDescription(),
                event.getUserId(),
                organizerName
            );

            // Publier le message dans RabbitMQ
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                message
            );

            logger.info("✅ Message publié avec succès pour l'événement: {} - {}", 
                       event.getEventId(), event.getName());
            
        } catch (Exception e) {
            logger.error("❌ Erreur lors de la publication du message pour l'événement {}: {}", 
                        event.getEventId(), e.getMessage(), e);
            // Ne pas faire échouer la création de l'événement si la publication échoue
            // C'est le principe de la communication asynchrone : découplage
        }
    }
}

