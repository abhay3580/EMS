# EMS Frontend

A dark, modern single-page frontend for the Event Management System. Built with **vanilla HTML, CSS & JavaScript** — no build tools required.

## Features

- **Home page** — Hero section + upcoming events grid
- **Events page** — Browse all events with search & category filters
- **Auth page** — Login / Register with JWT session handling
- **Dashboard** — My registrations, cancel registrations, organizer event management
- **Event modal** — Full event details + one-click registration
- **Create event modal** — For Organizers & Admins

## Run Locally

### Option 1 — VS Code Live Server (recommended)
1. Install the **Live Server** extension in VS Code
2. Right-click `frontend/index.html` → **Open with Live Server**

### Option 2 — Python
```bash
cd frontend
python -m http.server 3000
# Open http://localhost:3000
```

### Option 3 — Node.js
```bash
npx serve frontend
```

> **Important**: Make sure the Spring Boot backend is running on `http://localhost:8080` before using the frontend.

## CORS Note

The backend already has `@CrossOrigin(origins = "*")` on all controllers, so the frontend will work from any local port.

## Demo Accounts

| Role      | Email             | Password |
|-----------|-------------------|----------|
| Admin     | admin@ems.com     | admin123 |
| Organizer | organizer@ems.com | org123   |
| User      | john@ems.com      | user123  |

## File Structure

```
frontend/
├── index.html         ← Single-page app shell
├── css/
│   └── style.css      ← Full design system (dark theme)
└── js/
    └── app.js         ← API client + all app logic
```

## API Base URL

Configured at the top of `js/app.js`:
```js
const API = 'http://localhost:8080/api';
```
Change this if your backend runs on a different host/port.
