# Architecture AGRI_SMART

## Vue d'ensemble

AGRI_SMART est une application web complète basée sur une architecture microservices avec:
- **Frontend**: React.js
- **Backend**: Node.js/Express
- **Base de données**: PostgreSQL
- **Cache**: Redis
- **Messaging**: MQTT (Mosquitto)
- **Conteneurisation**: Docker

## Diagramme Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      Client (Navigateur)                     │
└─────────────────────────┬───────────────────────────────────┘
                          │
                ┌─────────▼────────┐
                │   Frontend React │
                │   (Port 3000)    │
                └─────────┬────────┘
                          │
          ┌───────────────┼───────────────┐
          │               │               │
    ┌─────▼─────┐  ┌──────▼──────┐ ┌────▼─────┐
    │   Redux   │  │ Axios HTTP  │ │ WebSocket│
    │   Store   │  │   Requests  │ │(Updates) │
    └───────────┘  └──────┬──────┘ └────┬─────┘
                          │             │
          ┌───────────────┴─────────────┤
          │                             │
    ┌─────▼────────────────────┐ ┌────▼──────────┐
    │  API Backend (Port 5000) │ │ MQTT Client   │
    │  ┌──────────────────────┐│ │ (Port 1883)   │
    │  │ Express.js Server    ││ └───────────────┘
    │  │ ├─ Auth Routes       ││
    │  │ ├─ Users Routes      ││
    │  │ ├─ Fields Routes     ││
    │  │ ├─ Sensors Routes    ││
    │  │ ├─ Predictions Routes││
    │  │ └─ Reports Routes    ││
    │  └──────────────────────┘│
    └─────┬────────────────────┘
          │
    ┌─────┴──────────────────┬──────────────────┬──────┐
    │                        │                  │      │
┌──▼──────┐        ┌────────▼──┐      ┌────────▼───┐ │
│PostgreSQL│        │   Redis   │      │ Mosquitto  │ │
│(Port5432)│        │ (Port6379)│      │ (Port1883) │ │
│Database  │        │  Cache    │      │ Message Br │ │
└──────────┘        └───────────┘      └────────────┘ │
                                                       │
                              ┌────────────────────────┘
                              │
                    ┌─────────▼──────────┐
                    │  IoT Sensors       │
                    │  (MQTT Publishers) │
                    │  ├─ Temperature    │
                    │  ├─ Humidity       │
                    │  ├─ Soil Moisture  │
                    │  └─ pH             │
                    └────────────────────┘
```

## Couches de l'Application

### 1. Présentation (Frontend)
- **Framework**: React 18
- **Routage**: React Router v6
- **State Management**: Zustand
- **HTTP Client**: Axios
- **UI Components**: Custom CSS
- **Charting**: Chart.js, Recharts

### 2. Logique Métier (Backend)
- **Framework**: Express.js
- **Authentication**: JWT (jsonwebtoken)
- **Password Hashing**: bcryptjs
- **Validation**: Joi
- **API Documentation**: Swagger/OpenAPI
- **Security**: Helmet, CORS

### 3. Persistence des Données
- **Base de Données**: PostgreSQL
- **ORM**: Sequelize
- **Cache**: Redis
- **Session**: Redis-based

### 4. Communication IoT
- **Protocol**: MQTT
- **Broker**: Mosquitto
- **Topics**: Hierarchical structure

## Flux de Données

### Authentification
```
1. User Login
   └→ POST /api/auth/login
   └→ Backend validates credentials
   └→ JWT token generated
   └→ Token sent to frontend
   └→ Stored in localStorage
```

### Monitoring des Capteurs
```
1. Sensor Data Generated
   └→ Published to MQTT topic
   └→ Backend subscribes to topic
   └→ Data processed and stored in PostgreSQL
   └→ Latest value cached in Redis
   └→ Frontend polls API for data
   └→ WebSocket updates (real-time)
```

### Prédictions IA
```
1. User uploads field image
   └→ Frontend sends image to backend
   └→ Backend processes image
   └→ ML model predicts disease
   └→ Result stored in PostgreSQL
   └→ Notification sent to user
   └→ Frontend receives update
```

## Sécurité

### Authentification
- JWT tokens avec expiration
- Refresh tokens
- Password hashing avec bcrypt

### Autorisation
- Vérification des permissions
- Role-based access control (RBAC)
- Data isolation par utilisateur

### Chiffrement
- HTTPS en production
- Variables sensibles en .env
- Secrets dans environment variables

## Scalabilité

### Horizontal
- Containerisation avec Docker
- Load balancing avec Nginx
- Kubernetes pour orchestration

### Vertical
- Caching avec Redis
- Connection pooling PostgreSQL
- Indexation des requêtes

## Monitoring & Logging

### Logs
- Morgan pour HTTP logs
- Winston pour application logs
- Centralized logging stack

### Métriques
- Application Performance Monitoring (APM)
- Database query monitoring
- API response times

## Déploiement

### Development
- Local environment avec Docker Compose
- Hot reload enabled
- Debug mode on

### Production
- Dockerfile multi-stage
- Environment variables
- Database backups
- SSL/TLS certificates

## Technologies Stack

| Couche | Technology |
|--------|-----------|
| Frontend | React 18, React Router 6, Zustand |
| Backend | Node.js, Express 4, Sequelize 6 |
| Database | PostgreSQL 15 |
| Cache | Redis 7 |
| Message Broker | Mosquitto 2 |
| Containerization | Docker, Docker Compose |
| API Docs | Swagger 3.0 |
| Authentication | JWT, bcryptjs |

## Convention de Code

### Nomenclature des Fichiers
- Components: PascalCase (HomePage.js)
- Utilities: camelCase (utils.js)
- Constants: UPPER_SNAKE_CASE (CONSTANTS.js)

### Structure des Dossiers
```
├── backend/
│   ├── src/
│   │   ├── routes/
│   │   ├── models/
│   │   ├── services/
│   │   ├── middleware/
│   │   └── config/
│   └── package.json
├── frontend/
│   ├── src/
│   │   ├── pages/
│   │   ├── components/
│   │   ├── hooks/
│   │   └── utils/
│   └── package.json
└── iot/
    └── sensor_simulator.py
```
