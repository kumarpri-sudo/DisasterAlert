🚨 Disaster Alert & Rescue System

A real-time disaster management backend built with Spring Boot, enabling emergency alert broadcasting, rescue coordination, and resource tracking across Admin and Citizen roles.


🔧 Tech Stack

LayerTechnologyBackendJava, Spring BootSecuritySpring Security, JWT AuthenticationReal-timeWebSocket (STOMP)DatabaseMySQL, Hibernate ORMAPIRESTful APIsToolsMaven, Git, Postman


✨ Features


🔴 Real-time Alert Broadcasting — Emergency notifications pushed instantly to all registered users via WebSocket
🔐 JWT Authentication — Secure login with token-based authentication and role-based access control (Admin / Citizen)
🧑‍🚒 Rescue Team Management — APIs to assign, track, and manage rescue teams across active incidents
📋 Incident Reporting — Citizens can report disasters; Admins can update incident status and priority
🙋 Volunteer Tracking — Register and manage volunteers with availability and assignment status
📦 Resource Allocation — Track and allocate relief resources (food, medical, shelter) to affected zones
🗄️ Structured MySQL Schema — 6 normalized entities covering incidents, users, rescue ops, volunteers, and inventory



📁 Project Structure

DisasterAlert/
├── src/
│   └── main/
│       ├── java/com/disaster/
│       │   ├── controller/       # REST API Controllers
│       │   ├── service/          # Business Logic Layer
│       │   ├── repository/       # JPA Repositories
│       │   ├── model/            # Entity Classes
│       │   ├── dto/              # Data Transfer Objects
│       │   ├── security/         # JWT Filter & Config
│       │   └── websocket/        # WebSocket Configuration
│       └── resources/
│           └── application.properties
├── pom.xml
└── README.md


🚀 Getting Started

Prerequisites


Java 17+
MySQL 8.0+
Maven 3.8+


Setup

1. Clone the repository

bashgit clone https://github.com/kumarpri-sudo/DisasterAlert.git
cd DisasterAlert

2. Create MySQL database

sqlCREATE DATABASE disaster_alert;

3. Configure application.properties

propertiesspring.datasource.url=jdbc:mysql://localhost:3306/disaster_alert
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update

4. Run the application

bashmvn spring-boot:run

Server starts at: http://localhost:8080


📡 API Endpoints

Auth

MethodEndpointDescriptionPOST/api/auth/registerRegister new userPOST/api/auth/loginLogin & get JWT token

Incidents

MethodEndpointDescriptionPOST/api/incidents/reportReport a new disasterGET/api/incidents/allGet all active incidentsPUT/api/incidents/{id}/statusUpdate incident status (Admin)

Rescue Teams

MethodEndpointDescriptionPOST/api/rescue/assignAssign rescue team to incidentGET/api/rescue/teamsGet all rescue teams

Volunteers

MethodEndpointDescriptionPOST/api/volunteers/registerRegister as volunteerGET/api/volunteers/availableGet available volunteers

Resources

MethodEndpointDescriptionPOST/api/resources/allocateAllocate resources to zoneGET/api/resources/inventoryView resource inventory


🔒 Security


JWT token required for all protected endpoints
Token passed in request header: Authorization: Bearer <token>
Role-based access: ADMIN (full access) | CITIZEN (report & view)



👨‍💻 Author

Pritam Kumar
Java Backend Developer | MCA Student
