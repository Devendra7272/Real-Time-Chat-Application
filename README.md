# 💬 RealTimeChat

A full-stack real-time private messaging web application built entirely with **Core Java, Servlets, JSP, JDBC, and the Java WebSocket API** — no Spring, no Hibernate, no JavaScript frameworks. Just a clean MVC + DAO architecture on top of Apache Tomcat and PostgreSQL.

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Servlets](https://img.shields.io/badge/Jakarta-Servlets%206-blue)
![WebSocket](https://img.shields.io/badge/Java-WebSocket%20API-red)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-database-336791?logo=postgresql&logoColor=white)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-purple?logo=bootstrap)
![Maven](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven)
![License](https://img.shields.io/badge/license-MIT-green)

---

## 📖 Overview

RealTimeChat lets registered users log in, browse other members, and hold private one-on-one conversations with messages delivered instantly over a native WebSocket connection — no polling, no page refreshes. Every message, file attachment, edit, and deletion is persisted to PostgreSQL, and online/offline presence plus typing indicators update live across the whole app.

This project was built as a deliberate exercise in **plain Java EE fundamentals** — every layer (routing, session handling, validation, persistence, real-time push) is hand-written using the JDK and Jakarta EE specs directly, with zero third-party frameworks.

---

## 📸 Screenshots

> Add your own screenshots to the `/screenshots` folder in this repo, then they'll render automatically below. See [Adding Your Own Screenshots](#-adding-your-own-screenshots) at the bottom for exact steps.

| Login | Register |
|---|---|
| <img width="1349" height="645" alt="loginjsp" src="https://github.com/user-attachments/assets/6379d906-11c0-4d12-aa38-c0a6a3469006" /> | <img width="1340" height="770" alt="Registerjsp" src="https://github.com/user-attachments/assets/76cad30e-b648-485e-98fe-900be266d53b" /> |

| Dashboard | Chat Window |
|---|---|
| <img width="1240" height="588" alt="Screenshot_12-8-2026_171139_localhost" src="https://github.com/user-attachments/assets/89aea11b-c8c2-4071-98b2-28944a6e104c" /> | <img width="1358" height="641" alt="chatboard" src="https://github.com/user-attachments/assets/df9d6bb2-ee20-48c3-9bbb-812d4bc45b24" /> |

| Profile | Mobile View |
|---|---|
| <img width="1240" height="588" alt="Screenshot_12-8-2026_165213_localhost" src="https://github.com/user-attachments/assets/6ed8ddd2-5e97-41c5-8059-6f7083335d67" /> | <img width="1290" height="2796" alt="localhost_8080_RealTimeChat_dashboard(iPhone 14 Pro Max)" src="https://github.com/user-attachments/assets/4d97b7d9-57ac-4784-8c01-24afc53fdcfc" /> |

---

## ✨ Features

**Authentication & Security**
- Registration with server-side validation (name, email format, password strength, email uniqueness)
- Login with "Remember me" (secure cookie, email only — never the password)
- Session-based auth with 30-minute timeout
- Passwords hashed with a salted SHA-256 scheme (`salt:hash`, unique salt per user)
- Every protected page guarded at both the servlet layer *and* the JSP layer (prevents direct-JSP-access bypass)
- All SQL via `PreparedStatement` — no string-concatenated queries anywhere
- User-supplied text sanitized before rendering to mitigate XSS

**Real-Time Messaging**
- Native Java WebSocket endpoint (`@ServerEndpoint`) — one shared connection per logged-in user, alive across every page, not just the chat screen
- Instant message delivery, no polling
- Live typing indicator ("User is typing...")
- Live 🟢 online / ⚪ offline presence, reflected across the dashboard and chat header without a refresh
- Edit and delete your own messages — changes broadcast instantly to the other participant
- Chat history loaded from PostgreSQL every time a conversation is opened

**Dashboard & Profile**
- Welcome banner, profile summary, recent-chats list
- Live-updating online/offline user grid with client-side name filter
- Editable display name and profile picture (upload with server-side extension whitelist)

**Search & Notifications**
- Global user search (navbar) — live filtered dropdown
- In-chat message search within the open conversation
- Notification bell with unread badge, polling fallback + instant WebSocket push

**File Sharing & Extras**
- Attach images, PDFs, and documents to any message (validated extension + size limits)
- Emoji picker
- Fully responsive (desktop / tablet / mobile) with a custom green-and-white Bootstrap 5 theme
- Custom 404 / 500 / generic error pages

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Web Layer | Jakarta Servlets 6.0, JSP, JSTL |
| Real-Time | Jakarta WebSocket API 2.1 |
| Persistence | JDBC (`PreparedStatement`), no ORM |
| Database | PostgreSQL |
| Build Tool | Maven |
| Server | Apache Tomcat 10.1+ |
| Frontend | HTML5, CSS3, Bootstrap 5, vanilla JavaScript, Font Awesome |
| IDE | Eclipse (Dynamic Web / Maven project) |

**Architecture:** MVC + DAO pattern — Servlets act as controllers, JSPs as views, plain POJOs as models, and a dedicated DAO class per entity handles all database access.

---

## 📂 Project Structure

```
RealTimeChat/
├── pom.xml
├── sql/
│   └── schema.sql                 # Tables, constraints, indexes, sample data
├── src/main/java/com/chat/
│   ├── controller/                 # Servlets + WebSocket endpoint
│   │   ├── RegisterServlet.java
│   │   ├── LoginServlet.java
│   │   ├── LogoutServlet.java
│   │   ├── DashboardServlet.java
│   │   ├── ChatServlet.java
│   │   ├── MessageServlet.java
│   │   ├── ProfileServlet.java
│   │   ├── UploadFileServlet.java
│   │   ├── NotificationServlet.java
│   │   ├── SearchServlet.java
│   │   ├── TypingServlet.java
│   │   └── WebSocketChatEndpoint.java
│   ├── dao/                        # Data access layer
│   │   ├── UserDAO.java
│   │   ├── MessageDAO.java
│   │   ├── NotificationDAO.java
│   │   └── ProfileDAO.java
│   ├── model/                      # POJOs
│   │   ├── User.java
│   │   ├── Message.java
│   │   └── Notification.java
│   └── util/                       # Cross-cutting helpers
│       ├── DBConnection.java
│       ├── PasswordUtil.java
│       ├── SessionUtil.java
│       └── ValidationUtil.java
└── src/main/webapp/
    ├── *.jsp                       # Views
    ├── css/                        # style.css, login.css, dashboard.css, chat.css
    ├── js/                         # presence.js, chat.js, typing.js, notification.js, search.js, validation.js
    ├── images/                     # Profile pictures
    ├── uploads/                    # Chat file attachments
    └── WEB-INF/web.xml
```

---

## 🚀 Getting Started

### Prerequisites
- JDK 17+
- Apache Tomcat 10.1+ (Jakarta EE 10 / Servlet 6.0 compatible)
- PostgreSQL
- Eclipse IDE (Enterprise Java and Web Developers edition) with Maven support
- Maven (bundled with Eclipse, or standalone)

### 1. Clone the repository
```bash
git clone https://github.com/yourusername/RealTimeChat.git
cd RealTimeChat
```

### 2. Set up the database
```bash
psql -U postgres -f sql/schema.sql
```
This creates the `realtimechat` database along with the `users`, `messages`, and `notifications` tables, constraints, indexes, and sample data.

### 3. Configure the database connection
Update the credentials in `src/main/java/com/chat/util/DBConnection.java` if they differ from the defaults:
```java
private static final String URL = "jdbc:postgresql://localhost:5432/realtimechat";
private static final String USER = "postgres";
private static final String PASSWORD = "postgres";
```

### 4. Import into Eclipse
- `File` → `Import...` → `Maven` → `Existing Maven Projects` → select the cloned folder
- Confirm the **Dynamic Web Module** facet is version 6.0 and the **Java** facet is version 17 (`Properties` → `Project Facets`)

### 5. Add a Tomcat 10.1+ server and run
- `Window` → `Show View` → `Servers` → right-click → `New` → `Server` → Apache Tomcat v10.1
- Add the project to the server, then start it
- Visit **`http://localhost:8080/RealTimeChat/login.jsp`**

Register a new account (sample users in `schema.sql` use a placeholder hash — register fresh accounts rather than relying on them, since real password hashes are generated at registration time).

---

## 🔌 WebSocket Protocol

Endpoint: `ws://localhost:8080/RealTimeChat/chatSocket/{userId}`

| Direction | `type` | Payload |
|---|---|---|
| Client → Server | `message` | `{ senderId, receiverId, text, filePath }` |
| Client → Server | `typing` | `{ senderId, receiverId, isTyping }` |
| Client → Server | `read` | `{ senderId, receiverId }` |
| Server → Client | `message` | Echoed/delivered chat message |
| Server → Client | `typing` | Typing state of the other participant |
| Server → Client | `presence` | `{ userId, status }` — broadcast to all connected clients |
| Server → Client | `edit` | `{ messageId, text }` |
| Server → Client | `delete` | `{ messageId }` |

---

## 🔒 Security Notes

- SQL Injection — mitigated via `PreparedStatement` everywhere; no dynamic query concatenation
- XSS — user-supplied text sanitized via `ValidationUtil.sanitize()` before being echoed back into any page
- Session Hijacking — HttpOnly cookies, 30-minute session timeout, session invalidated on logout
- Direct JSP Access — every protected `.jsp` includes a shared `authCheck.jsp` guard in addition to the servlet-level check, so navigating straight to a JSP file bypasses nothing
- Passwords — never stored in plain text; salted and hashed before persistence

---

## 📄 License

This project is available under the MIT License — feel free to use it for learning, coursework, or as a starting point for your own projects.

---

## 🙋 Author

Built as a full-stack Java internship project demonstrating Core Java, Servlets, JSP, JDBC, and the Java WebSocket API without any frameworks.
