# 🧪 Guide de Test - Communication Asynchrone RabbitMQ

## ✅ Vérification Préalable

### 1. Vérifier que RabbitMQ est installé et démarré

```bash
# Vérifier le statut
rabbitmqctl status

# Si RabbitMQ n'est pas démarré:
rabbitmq-server
```

**Interface Web RabbitMQ:** `http://localhost:15672`
- Username: `guest`
- Password: `guest`

### 2. Vérifier les dépendances Maven

```bash
cd event
mvn clean install
```

Assurez-vous que la compilation réussit sans erreur.

## 🚀 Démarrage des Services

### Étape 1: Démarrer RabbitMQ

```bash
# Windows (si installé via Chocolatey)
rabbitmq-server

# Linux/Mac
sudo systemctl start rabbitmq-server
# ou
rabbitmq-server
```

### Étape 2: Démarrer le Microservice Event (Port 8081)

```bash
cd c:\Users\ghars\OneDrive\Bureau\java\event
mvn spring-boot:run
```

**Vérifier les logs:**
```
Started EventApplication in X.XXX seconds
```

### Étape 3: Démarrer le Microservice Notification (Port 8083)

```bash
cd c:\Users\ghars\OneDrive\Bureau\java\notification
mvn spring-boot:run
```

**Vérifier les logs:**
```
🚀 Microservice Notification démarré sur le port 8083
📬 En attente de messages RabbitMQ...
```

## 🧪 Test de la Communication

### Test 1: Créer un événement via l'API

**Avec cURL:**
```bash
curl -X POST http://localhost:8081/event/addEvent \
  -H "Content-Type: application/json" \
  -d "{
    \"name\": \"Concert de Jazz\",
    \"category\": \"Musique\",
    \"venue\": \"Salle de spectacle\",
    \"date\": \"2024-12-25\",
    \"time\": \"20:00\",
    \"price\": 50,
    \"description\": \"Un magnifique concert de jazz\",
    \"userId\": 1
  }"
```

**Avec Postman ou un autre client HTTP:**
- **Method:** POST
- **URL:** `http://localhost:8081/event/addEvent`
- **Headers:** `Content-Type: application/json`
- **Body (JSON):**
```json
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

### Test 2: Vérifier les Logs

**Dans le Microservice Event, vous devriez voir:**
```
📤 Publication du message pour l'événement créé: 1
✅ Message publié avec succès pour l'événement: 1 - Concert de Jazz
```

**Dans le Microservice Notification, vous devriez voir:**
```
📬 Message reçu de RabbitMQ: EventCreatedMessage{eventId=1, eventName='Concert de Jazz', ...}
📧 === NOTIFICATION D'ÉVÉNEMENT CRÉÉ ===
🎉 Nouvel événement: Concert de Jazz
📅 Date: 2024-12-25 à 20:00
📍 Lieu: Salle de spectacle
🏷️  Catégorie: Musique
👤 Organisateur: ...
💰 Prix: 50 TND
✅ Notification envoyée avec succès pour l'événement: 1
```

### Test 3: Vérifier dans RabbitMQ Management

1. Ouvrir `http://localhost:15672`
2. Se connecter avec `guest` / `guest`
3. Aller dans l'onglet **Queues**
4. Vérifier que la queue `event-created-queue` existe
5. Cliquer sur la queue pour voir les messages

### Test 4: Vérifier les Endpoints de Santé

**Event Service:**
```bash
curl http://localhost:8081/event/health-check
```

**Notification Service:**
```bash
curl http://localhost:8083/notification/health
```

## 🐛 Dépannage

### Erreur: "Connection refused" ou "Connection refused to localhost:5672"

**Solution:**
1. Vérifier que RabbitMQ est démarré: `rabbitmqctl status`
2. Vérifier les credentials dans `application.properties`:
   ```properties
   spring.rabbitmq.host=localhost
   spring.rabbitmq.port=5672
   spring.rabbitmq.username=guest
   spring.rabbitmq.password=guest
   ```

### Erreur: "Package org.springframework.amqp.rabbit.connection does not exist"

**Solution:**
1. Vérifier que la dépendance est dans `pom.xml`:
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-amqp</artifactId>
   </dependency>
   ```
2. Recharger les dépendances Maven:
   ```bash
   mvn clean install
   ```

### Aucun message reçu dans Notification Service

**Vérifications:**
1. Les deux services sont-ils démarrés ?
2. RabbitMQ est-il démarré ?
3. Les deux services utilisent-ils la même configuration RabbitMQ ?
4. Vérifier dans RabbitMQ Management que la queue existe et contient des messages

### Message publié mais non consommé

**Vérifications:**
1. Le listener est-il bien annoté avec `@RabbitListener` ?
2. Le nom de la queue correspond-il dans les deux services ?
3. Vérifier les logs du Notification Service pour des erreurs

## 📊 Vérification du Flux Complet

```
1. Event Service reçoit POST /event/addEvent
   ↓
2. EventService.addEvent() sauvegarde l'événement
   ↓
3. EventPublisher.publishEventCreated() publie dans RabbitMQ
   ↓
4. RabbitMQ stocke le message dans event-created-queue
   ↓
5. EventCreatedListener.handleEventCreated() reçoit le message
   ↓
6. NotificationService.sendEventCreatedNotification() traite la notification
   ↓
7. Notification envoyée (logs affichés)
```

## ✅ Checklist de Vérification

- [ ] RabbitMQ est installé et démarré
- [ ] Le microservice Event compile sans erreur
- [ ] Le microservice Notification compile sans erreur
- [ ] Les deux services démarrent sans erreur
- [ ] La création d'événement fonctionne
- [ ] Les logs montrent la publication du message
- [ ] Les logs montrent la réception du message
- [ ] La queue existe dans RabbitMQ Management
- [ ] Les notifications sont affichées dans les logs

## 🎯 Résultat Attendu

Quand tout fonctionne correctement:
- ✅ Un événement créé dans Event Service
- ✅ Un message publié dans RabbitMQ
- ✅ Le message consommé par Notification Service
- ✅ Une notification affichée dans les logs

**C'est la communication asynchrone en action ! 🚀**


