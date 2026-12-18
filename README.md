# Review Moderation Platform

Full-stack FSD-04 assignment implementation.
A full-stack application where users can submit reviews and moderators can approve or reject them.


## Tech Stack
- **Frontend:** React, Vite, Axios
- **Backend:** Java, Spring Boot, Maven, Spring Data MongoDB
- **Database:** MongoDB
- **Authentication:** JWT, Spring Security
- **IDE:** Visual Studio Code

## Roles
- USER: register, log in, submit one review per item, view own reviews and status.
- MODERATOR: log in, view all reviews, approve or reject pending reviews.

Public registration always creates USER accounts. A moderator account is provisioned at backend startup only when MODERATOR_EMAIL and MODERATOR_PASSWORD environment variables are set.


## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | User login |
| POST | `/api/reviews` | Submit a review |
| GET | `/api/reviews/mine` | Get my reviews |
| GET | `/api/moderator/reviews` | View reviews for moderation |
| PATCH | `/api/moderator/reviews/{id}/approve` | Approve a review |
| PATCH | `/api/moderator/reviews/{id}/reject` | Reject a review |
| GET | `/` | Health check |

## Live Demo

- **Frontend:** https://review-moderation-platform-frontend-mu.vercel.app
- **Backend:** https://review-moderation-platform.onrender.com
- **API Documentation:** https://review-moderation-platform.onrender.com/swagger-ui/index.html

## Features
- User registration and login
- JWT-based authentication
- Review submission and management
- Moderator approval and rejection
- Duplicate review prevention

