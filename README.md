# Review Moderation Platform

Full-stack FSD-04 assignment implementation.

## Technology
- Backend: Java 21, Spring Boot 3.5.7, Spring Security, Spring Data MongoDB, JWT
- Frontend: React 18, Vite, React Router
- Database: MongoDB
- IDE: Visual Studio Code

## Roles
- USER: register, log in, submit one review per item, view own reviews and status.
- MODERATOR: log in, view all reviews, approve or reject pending reviews.

Public registration always creates USER accounts. A moderator account is provisioned at backend startup only when MODERATOR_EMAIL and MODERATOR_PASSWORD environment variables are set.

## MongoDB collections
- `users`: name, normalized email, BCrypt password hash, role, createdAt.
- `reviews`: userId, userName, itemName, normalized itemKey, rating, comment, status, moderatorId, moderatorNote, createdAt, updatedAt.

A unique compound index on `{ userId: 1, itemKey: 1 }` enforces the no-duplicate-review rule in MongoDB. The service also checks before saving and converts a duplicate-key race into HTTP 409 Conflict.

## API endpoints
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public; creates USER |
| POST | `/api/auth/login` | Public |
| POST | `/api/reviews` | USER |
| GET | `/api/reviews/mine` | USER |
| GET | `/api/moderator/reviews` | MODERATOR |
| PATCH | `/api/moderator/reviews/{id}/approve` | MODERATOR |
| PATCH | `/api/moderator/reviews/{id}/reject` | MODERATOR |

Authenticated requests send `Authorization: Bearer <JWT>`. The backend validates the token and reloads the user role from MongoDB. Frontend route guards improve navigation but are not a security boundary; backend role checks are authoritative.

## Run locally in VS Code
1. Install JDK 21, Maven 3.9+, Node.js 20+, VS Code, Extension Pack for Java, and MongoDB (or Docker Desktop).
2. Open the root folder in VS Code.
3. Start MongoDB with `docker compose up -d`.
4. In a terminal, set moderator variables before starting the backend:
   - PowerShell: `$env:MODERATOR_EMAIL="moderator@example.com"; $env:MODERATOR_PASSWORD="ChangeThisPassword123!"; $env:MODERATOR_NAME="Project Moderator"`
   - macOS/Linux: `export MODERATOR_EMAIL="moderator@example.com"; export MODERATOR_PASSWORD="ChangeThisPassword123!"; export MODERATOR_NAME="Project Moderator"`
5. Run backend: `cd backend` then `mvn spring-boot:run`.
6. Open a second terminal: `cd frontend`, `npm install`, copy `.env.example` to `.env`, then `npm run dev`.
7. Open `http://localhost:5173`.

MongoDB defaults to `mongodb://localhost:27017/review_moderation_db`. Override with `MONGODB_URI` if needed. Backend defaults to port 8080.

## Security and deployment notes
- Never commit real secrets. Set a strong Base64-encoded `JWT_SECRET` of at least 32 random bytes in production.
- This teaching implementation stores the bearer token in browser localStorage for straightforward React integration. For production, prefer a Secure, HttpOnly, SameSite cookie with a deliberate CSRF strategy and a matching credentialed CORS configuration.
- Set `FRONTEND_ORIGIN` to the exact deployed frontend origin. Use HTTPS for deployment.
- Configure `VITE_API_URL` to the deployed backend URL before building the frontend.

