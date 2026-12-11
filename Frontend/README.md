# Workspace: sign-in and dashboard starter

Plain HTML, CSS and JavaScript. No package install required.

From this folder, run `py -m http.server 8000` on Windows or `python3 -m http.server 8000` on macOS/Linux. Open http://localhost:8000. Do not open index.html directly: browsers restrict JavaScript module loading from file URLs.

| Demo role | Email | Password |
| --- | --- | --- |
| Manager | manager@example.com | workspace-demo |
| Employee | alex@example.com | workspace-demo |

The demo uses sample data and a per-tab demo role. It supports invalid sign-in feedback, role-specific dashboards, project previews, availability, and sign-out confirmation. The separate project, employee, and profile management pages are left for the next development step.

## Frontend files

- `login.js` builds the sign-in form and shows sign-in errors.
- `dashboard.js` builds the manager and employee dashboards.
- `app.js` restores the session and switches screens.
- `ui.js` holds shared layout, button and dialog helpers.

## Connect the Java REST backend

Serve index.html, styles.css, and all five JavaScript files from the Java app's static directory (for Spring Boot, typically src/main/resources/static). Replace or adapt the `/api/session` contract in api.js to match your existing backend, then set `DEMO_MODE` to false.

- **GET /api/session**: return the current user's dashboard data, or HTTP 401 if signed out.
- **POST /api/session**: accept JSON `{ "email": "...", "password": "..." }`, verify credentials on the server, create a session cookie, and return dashboard data. Return 401 for invalid credentials.
- **DELETE /api/session**: invalidate the session on the server and return 204.

The dashboard expects the response shape shown in the `demos` objects in api.js. The server should determine the role, enforce permissions, and return only the data the user can access. The demo password and sessionStorage value are for local preview only. Apply your backend's CSRF protection to session mutations before deploying.
