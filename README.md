# Retro Rally – Client-Server Racing Game

Backend server (Ktor) for a rally racing game developed as part of Major Project II.

## Overview
Retro Rally is a client-server game demonstrating scalable architecture using:
- Unity (client)
- Ktor (backend)
- MongoDB (database)
- JWT-based authentication

## Resources

🎮 **Unity Game (Client Source)**  
Due to size constraints, the Unity project is hosted externally:  
👉 https://sourceforge.net/projects/retrorally/files/

📄 **Project Documentation (Thesis Report)**  
👉 [View Full Project Report](./thesis.pdf)

The report includes:
- System architecture (Unity + Ktor)
- REST API design
- Authentication (JWT)
- Database schema (MongoDB)
- Gameplay and UI screenshots
- Performance benchmarks

---

## Features

- REST API for authentication and user management  
- JWT-based secure session handling  
- Real-time leaderboard system  
- MongoDB-based persistent storage  
- Modular client-server architecture  

---

## Building & Running

Make sure MongoDB is running, then use:

| Task                          | Description                                                          |
|-------------------------------|----------------------------------------------------------------------                                                           |
| `./gradlew build`             | Build locally                                         |
| `./gradlew run`                         | Run server                                    

---

## Running the Game

1. Download Unity project from SourceForge  
2. Open in Unity Editor  
3. Start backend server (`localhost:8080`)  
4. Run the game  


