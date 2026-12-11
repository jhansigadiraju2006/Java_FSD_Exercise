# Implementation and verification notes

- Target: Java 17, JDK only; no Spring Boot, database, web server, or third-party dependency.
- The project compiles with `javac --release 17`.
- `SelfCheck` currently runs 38 checks; all 38 pass in the generated `output.txt`.
- Implemented foundations include immutable money/location value objects, Chennai service area and zones, user/vehicle inheritance, captain state, ride lifecycle and OTP, fare receipts, payment strategies, notification interfaces, matching, earnings ledger, rating utilities, and deterministic demo setup.
- The assignment's 12-step simulated-day narrative is not yet exhaustively exercised by `main()`. The included main demonstrates estimates and a wallet-paid happy path; cancellation/no-show, all retry variants, destination changes, and night-ride scenarios still need integration into the demo before claiming every milestone in the handout is fully covered.
- The supplied assignment asks for at least 25 checks; this build provides 38 passing checks. More end-to-end scenario tests should be added for the remaining business workflows.
