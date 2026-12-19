# V4 verification — 11 November 2026

Environment: Windows x64, JDK 26.0.1, JavaFX 21.0.6, SQLite JDBC 3.49.1.0.

`test.bat` completed successfully from a project path containing spaces. The build uses a quoted compiler argument file and script-relative working directories. Java options containing punctuation are quoted for Windows PowerShell.

| Suite | Observed result |
|---|---|
| AcceptanceTestSuite | 26 checks passed |
| PasswordSecurityTest | 9 checks passed |
| ConcurrencyEngineTest | All 5 experiments passed |
| BookingIntegrityTest | All 5 validation/rollback checks passed |
| AuditoriumRegressionTest | 3 screen, lighting and controls checks passed |
| SeatScreenSmokeTest | Swing integration and JavaFX rendering checks passed; PNG captured |

The database concurrency experiment observed one committed booking and one rejected/rolled-back overlapping booking. SQLite may report a database-busy conflict under contention; the check proves atomicity, not unlimited parallel write throughput.

Manual desktop checks used a separate demo database: login, movie catalogue, movie details, show selection, rendered 3D overview, 2D selection of F6/F5, switching to the selected-seat 3D view, review, confirmation for two tickets (440 INR), and the matching entry in My Bookings. The screen artwork and seats were visible; camera controls were on the right. Cancellation and seat release were covered by automated database checks.

Known limits: the first JavaFX load was slow on this machine. No hardware matrix, real payment gateway, live show schedule or real-theatre sightline calibration was tested. The 2D geometry and 3D model provide illustrative previews. Passing these checks is not a claim that every possible UI action is bug-free.
