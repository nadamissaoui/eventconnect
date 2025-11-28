# Guide RabbitMQ - Microservice Event 🐰

## 📋 Vue d'ensemble

Le microservice Event publie automatiquement un message dans RabbitMQ lorsqu'un événement est créé. Ce message est ensuite consommé par le microservice Notification.

## 🔄 Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Microservice Event                        │
│                                                              │
│  EventController.addEvent()                                  │
│       ↓                                                      │
│  EventService.addEvent()                                    │
│       ↓                                                      │
│  EventPublisher.publishEventCreated()                       │
│       ↓                                                      │
│  RabbitMQ (Exchange: event-exchange)                        │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│                 RabbitMQ Message Broker                      │
│                                                              │
│  Exchange: event-exchange (Topic)                           │
│  Queue: event-created-queue                                 │
│  Routing Key: event.created                                 │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│                Microservice Notification                     │
│                                                              │
│  EventCreatedListener.handleEventCreated()                  │
│       ↓                                                      │
│  NotificationService.sendEventCreatedNotification()        │
│       ↓                                                      │
│  Envoi de notification (Email, SMS, etc.)                  │
└─────────────────────────────────────────────────────────────┘
```

## 🚀 Démarrage

### 1. Démarrer RabbitMQ

```bash
# Vérifier que RabbitMQ est démarré
rabbitmqctl status

# Si non démarré:
rabbitmq-server
```

### 2. Démarrer le microservice Event

```bash
cd event
mvn clean install
mvn spring-boot:run
```

Le service démarre sur le port **8081**.

### 3. Démarrer le microservice Notification

```bash
cd notification
mvn clean install
mvn spring-boot:run
```

Le service démarre sur le port **8083**.

## 📡 Test de l'intégration

### 1. Créer un événement via l'API

```bash
POST http://localhost:8081/event/addEvent
Content-Type: application/json

{
  "name": "Concert de Jazz",
  "category": "Musique",
  "venue": "Salle de spectacle",
  "date": "2024-12-25",
  "time": "20:00",
  "price": 50,
  "description": "Un magnifique concert de jazz",
  "userId": 1
}
```

### 2. Vérifier les logs

**Microservice Event** (logs):
```
📤 Publication du message pour l'événement créé: 1
✅ Message publié avec succès pour l'événement: 1 - Concert de Jazz
```

**Microservice Notification** (logs):
```
📬 Message reçu de RabbitMQ: EventCreatedMessage{...}
📧 === NOTIFICATION D'ÉVÉNEMENT CRÉÉ ===
🎉 Nouvel événement: Concert de Jazz
📅 Date: 2024-12-25 à 20:00
📍 Lieu: Salle de spectacle
...
✅ Notification envoyée avec succès pour l'événement: 1
```

### 3. Vérifier dans RabbitMQ Management

Ouvrir `http://localhost:15672` :
- Aller dans l'onglet **Queues**
- Vérifier que la queue `event-created-queue` existe
- Vérifier les messages dans la queue

## 🔧 Configuration

### Fichier `application.properties`

```properties
# RabbitMQ Configuration
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
spring.rabbitmq.template.exchange=event-exchange
spring.rabbitmq.template.routing-key=event.created
```

## 📦 Composants

### 1. `EventCreatedMessage` (DTO)
Contient les informations de l'événement à publier.

### 2. `RabbitMQConfig` (Configuration)
Configure l'exchange, la queue et le binding.

### 3. `EventPublisher` (Service)
Publie les messages dans RabbitMQ.

### 4. `EventService` (Service modifié)
Appelle `EventPublisher` après la création d'un événement.

## 🐛 Dépannage

**Erreur: "Connection refused"**
- Vérifier que RabbitMQ est démarré
- Vérifier les credentials dans `application.properties`

**Aucun message publié**
- Vérifier les logs du microservice Event
- Vérifier que l'événement est bien créé en base de données
- Vérifier la configuration RabbitMQ

**Message publié mais non reçu**
- Vérifier que le microservice Notification est démarré
- Vérifier que les deux services utilisent la même configuration RabbitMQ
- Vérifier dans l'interface RabbitMQ que la queue existe

## ✅ Avantages de cette architecture

1. **Découplage** : Les microservices ne sont pas directement liés
2. **Asynchrone** : La création d'événement n'attend pas l'envoi de notification
3. **Scalable** : Plusieurs instances de Notification peuvent consommer les messages
4. **Fiable** : Les messages sont persistés dans RabbitMQ
5. **Flexible** : Facile d'ajouter d'autres consommateurs (analytics, logs, etc.)


