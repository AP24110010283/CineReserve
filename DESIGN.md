# CineReserve V4

Approved direction: polished Windows college-demo application, inspired by the reference cinema site's modules rather than copying its screens. Conversation preference: Telugu-English.

Use the existing Swing shell, Java2D artwork and JavaFX 3D auditorium. All interactive application logic and animation stays in Java. SQLite remains embedded; no server, payment gateway or new JavaScript stack. Keep the concurrency lab separate from the customer booking flow.

Layout: a compact top navigation, cinematic featured movie, responsive poster grid, readable movie details, showtimes, 2D seat selection and 3D preview, review and My Bookings. Charcoal/navy surfaces, warm white text, amber actions. Avoid emoji icons and claims of exact real-world sightlines. Local movie artwork works offline.

Assumptions: local classroom demonstration on one Windows computer, existing small sample catalogue, simulated payment, persistent reservations, no real personal data required. Database work and authentication run in background workers. Preserve original files and database; test against separate databases. Repeated booking attempts must not create duplicate reservations or partially reserve a group of seats.

Decision: retain Swing plus JavaFX instead of rewriting everything in JavaFX or using a browser wrapper. This reuses working Java services while allowing real 3D geometry and native animation. Keep source responsibilities understandable for four team members; final ownership allocation follows the completed implementation.
