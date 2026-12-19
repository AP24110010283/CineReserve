# CineReserve V4 — Java Desktop

A Windows college project with a Swing/Java2D interface, JavaFX 3D auditorium, and embedded SQLite database. No browser or JavaScript is needed.

## Start

Extract the entire ZIP first. Install a Windows x64 JDK; this release was built and tested with JDK 26.0.1. Set JAVA_HOME if your JDK is not detected automatically. JavaFX 21.0.6 and SQLite JDBC are included.

Open PowerShell in the extracted CineReserve_V4 folder:

```powershell
.\build.bat
.\run.bat
```

Folders containing spaces are supported. You can also double-click run.bat after building. Keep assets, lib, database and the scripts together. The first JavaFX auditorium load may take longer than later visits.

Use the Moviegoer demo button, or sign in with `john_doe` / `password123`. The Admin demo is `admin` / `admin123`. These are local sample accounts.

## Demo walkthrough

1. Browse movies and filter by search, genre, language or release status.
2. Open a movie, choose an available date and showtime.
3. Choose seats in the seat map or 3D auditorium. Switch modes to preview the selected seat.
4. Use the compact right camera panel to rotate, tilt, zoom or reset. Seat-view measurements are approximate.
5. Review and confirm the simulated payment; the reservation is saved in My Bookings. Cancel a ticket to release its seats.
6. Open Java Lab to demonstrate race conditions, synchronization and concurrent booking experiments.

## Data and scope

The bundled `cineseat.db` preserves the supplied project's sample data, including its November 2026 demo show dates and existing sample bookings. Available dates come from the database; this is not a live cinema schedule. Reservations persist across restarts. Payment is simulated; no money moves. The auditorium is an illustrative model, not a surveyed real venue.

Background workers keep database operations off the UI thread. Booking transactions validate show status, screen membership, unique seats and database prices; failed groups roll back. Passwords use salted hashes with migration for legacy sample credentials.

The original supplied project is untouched. Back up `cineseat.db` before replacing it with another demo dataset. The application is intended for a local classroom demonstration, not production ticket sales.

## Tests

```powershell
.\test.bat
```

The runner builds first and runs six suites against isolated temporary databases. It does not book seats in the bundled database. The final suite briefly opens a test window and saves an auditorium snapshot. Results are written to `test-results`. See TEST_REPORT.md for verified results and limits.

## Source map

- `src/ui`: Swing pages and JavaFX/Java2D components.
- `src/model`, `src/database`, `src/service`: entities, JDBC access and booking coordination.
- `src/concurrency`: concurrency demonstrations and locking.
- `src/util`: shared configuration, styling helpers and security utilities.
- `src/test`: executable regression and integration checks.

The Windows release excludes the unused legacy web server and macOS JavaFX binaries. Team ownership can be assigned after reviewing these actual components.
