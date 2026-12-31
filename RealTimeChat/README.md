# RealTimeChat

A real-time private chat application built with **Core Java, Servlets, JSP, JDBC, and the Java WebSocket API** — no Spring, Hibernate, or JS frameworks.

## Stack
- Backend: Java 17, Jakarta Servlets 6, Jakarta WebSocket 2.1, JDBC, MVC + DAO pattern
- Frontend: JSP, Bootstrap 5, Font Awesome, vanilla JavaScript
- Database: PostgreSQL
- Server: Apache Tomcat 10+
- Build: Maven

## Setup

1. **Database**
   - Install PostgreSQL, then run the script in `sql/schema.sql`:
     ```
     psql -U postgres -f sql/schema.sql
     ```
   - Update credentials in `src/main/java/com/chat/util/DBConnection.java` if they differ from `postgres` / `postgres`.

2. **Import into Eclipse**
   - `File -> Import -> Existing Maven Project` and select this folder.
   - Eclipse will download dependencies (PostgreSQL driver, JSTL, org.json, jBCrypt) automatically via Maven.

3. **Configure Tomcat 10+**
   - Add a Tomcat 10.1+ server runtime in Eclipse (Jakarta EE 10 / Servlet 6.0 compatible).
   - Add the project to the server (right-click server -> Add and Remove).

4. **Run**
   - Start the server; visit `http://localhost:8080/RealTimeChat/login.jsp`.
   - Register a new account, or use the sample users in `schema.sql` (note: the sample password hash is illustrative — register fresh accounts to log in, since real BCrypt hashes are generated at registration time).

## Notes
- Uploaded profile pictures go to `webapp/images/`; chat attachments go to `webapp/uploads/`.
- WebSocket endpoint: `ws://localhost:8080/RealTimeChat/chatSocket/{userId}`.
- All SQL uses `PreparedStatement`; all rendered dynamic text passes through `ValidationUtil.sanitize()` to mitigate XSS.
- Session timeout is 30 minutes (`web.xml` + `LoginServlet`).
