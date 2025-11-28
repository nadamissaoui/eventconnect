package com.esprit.microsevices.event.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration RabbitMQ pour le microservice Event
 * Définit l'exchange, la queue et le binding pour la communication asynchrone
 */
@Configuration
public class RabbitMQConfig {

    // Noms des composants RabbitMQ
    public static final String EXCHANGE_NAME = "event-exchange";
    public static final String QUEUE_NAME = "event-created-queue";
    public static final String ROUTING_KEY = "event.created";

    /**
     * Créer l'exchange de type Topic
     */
    @Bean
    public TopicExchange eventExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    /**
     * Créer la queue pour les événements créés
     */
    @Bean
    public Queue eventCreatedQueue() {
        return QueueBuilder.durable(QUEUE_NAME).build();
    }

    /**
     * Lier la queue à l'exchange avec la routing key
     */
    @Bean
    public Binding eventBinding() {
        return BindingBuilder
                .bind(eventCreatedQueue())
                .to(eventExchange())
                .with(ROUTING_KEY);
    }

    /**
     * Convertisseur JSON pour les messages
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Template RabbitMQ avec le convertisseur JSON
     * Spring Boot auto-configurera le ConnectionFactory
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}

