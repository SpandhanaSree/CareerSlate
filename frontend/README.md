# CareerSlate

**A Full-Stack Job Application Tracking Platform**

CareerSlate helps users organize job applications, track recruitment progress, manage interviews, and stay updated with job-related emails in one place.

## Features

- **User Authentication:** Secure signup and login using JWT authentication and BCrypt password hashing.
- **Application Management:** Add, view, update, and delete job applications.
- **Dashboard:** View application statistics and recent activity.
- **Application Tracking:** Track statuses such as Applied, Interview, Offer, and Rejected.
- **Search and Filters:** Search, filter, and sort job applications.
- **Interview Tracking:** Manage interview dates and upcoming interviews.
- **Deadline Alerts:** Stay aware of upcoming application deadlines.
- **Profile Management:** View and update personal profile information.
- **Gmail Integration:** Connect a Gmail account using Google OAuth 2.0 and view recent emails.
- **Email Classification:** Categorize recruitment-related emails.

## Tech Stack

### Frontend
- React.js
- JavaScript
- HTML5
- CSS3
- Vite
- Axios

### Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data MongoDB
- JWT Authentication
- Maven

### Database
- MongoDB

### Integrations
- Gmail API
- Google OAuth 2.0

## Project Structure

```text
CareerSlate/
├── frontend/
│   ├── src/
│   ├── public/
│   └── package.json
│
├── backend/
│   ├── src/
│   └── pom.xml
│
└── README.md
```

*The folder names above illustrate the project organization.*

## Getting Started

### Prerequisites

- Java 21
- Maven
- Node.js and npm
- MongoDB
- Git

### Backend Setup

1. Navigate to the backend directory.
2. Configure your MongoDB connection and application secrets locally.
3. Run:

```bash
mvn clean install
mvn spring-boot:run
```

The backend runs on port `8080` by default.

### Frontend Setup

1. Navigate to the frontend directory.
2. Install dependencies:

```bash
npm install
```

3. Start the development server:

```bash
npm run dev
```

The Vite development server runs on port `5173` by default.

## API Overview

| Module | Endpoint |
|---|---|
| Authentication | `/api/auth/signup` |
| Authentication | `/api/auth/login` |
| Gmail Connection | `/api/gmail/connect` |
| Gmail Emails | `/api/gmail/emails` |
| User Profile | `/api/users/profile` |

## Security

- JWT-based authentication
- BCrypt password hashing
- Protected API endpoints
- OAuth 2.0 Gmail authorization
- Encrypted Gmail refresh-token storage
- User-specific application data

## Project Status

CareerSlate is an individual full-stack development project.

---

**CareerSlate — Track your applications. Stay organized. Move forward.**