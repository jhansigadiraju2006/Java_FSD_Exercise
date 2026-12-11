# Chennai Ride App — OOPs Assignment

A deterministic, in-memory Chennai ride-hailing business engine implemented in **Core Java 17**. This follows the supplied T.I.M.E. PDF and Markdown: no Spring Boot, database, web server, framework, or external dependency is used.

## Run (Windows)
1. Install JDK 17 and ensure `java` and `javac` are on PATH.
2. Double-click `build.bat`, or run `build.bat` in Command Prompt.
3. The script compiles using `javac --release 17`, runs the simulated day, then runs SelfCheck.

Linux/macOS: `bash build.sh`.

## Packages
`app` (main/demo), `model/common` (Money, Location, ServiceArea), `model/user`, `model/vehicle`, `model/ride`, `model/payment`, `notification`, `service`, `time`, `exception`, and `check`.

## OOP concept map
- Encapsulation: private state in `User`, `Customer`, `Captain`, `Vehicle`, `Ride`, `Money`; ride state transitions are methods, not a status setter.
- Abstract classes: `User`, `Vehicle`, `Cab`.
- Interfaces: `Payable`, `Notifier`.
- Hierarchical inheritance: `User` → `Customer`/`Captain`; `Vehicle` → `Bike`/`Auto`/`Cab`.
- Multilevel inheritance: `Vehicle` → `Cab` → `CabEconomy`/`CabPremium`.
- Runtime polymorphism: `Vehicle.calculateBaseFare()` invokes overridden rate methods.
- Dynamic dispatch: `PaymentService.collect(Payable, ...)` invokes `pay()` through the interface.
- Overloading: `Money.of(...)`, vehicle constructors and `RideService.bookRide(...)` overloads.
- Composition: `Captain` owns a final `Vehicle`.
- Aggregation: `RideRequest` references a `Customer`; `Ride` references its assigned `Captain`.
- Immutable value objects: `Money`, `Location`, `FareReceipt`.
- Enums: `VehicleType`, `RideStatus`, `CaptainStatus`, `PaymentMethod`, `PaymentStatus`, `CancellationReason`.
- Static members: generated IDs, constants, seeded demo state.
- Final: `Money`, `Bike`, `Auto`, final methods and fields.
- Equality: `User`/`Ride` by ID; `Money`/`Location` by value/coordinates.
- Custom checked exceptions: `RideHailingException` and business subclasses.

## Checked vs unchecked exceptions
Business outcomes that callers must handle extend checked `RideHailingException` (for example no captain or insufficient wallet). Invalid programming input and illegal object state use JDK unchecked `IllegalArgumentException`/`IllegalStateException`.

## Notes
All rupee values are represented by `Money` backed by `BigDecimal`; timestamps use `LocalDateTime` and `SimulatedClock`; seeded `Random` is used for OTP and UPI references. The source includes a repeatable demo and automated checks. The assignment's full business specification is extensive; the included service/model APIs are deliberately in-memory and are suitable for extension during viva or evaluation.

## Verification performed for this corrected package
- Compiled successfully with `javac --release 17` (OpenJDK 21 compiler targeting Java 17).
- `SelfCheck`: **41 PASS, 0 FAIL**. Includes exact worked-example totals ₹238.88 and ₹178.00.
- Corrected early-end route accounting and destination tracking; fare calculation now uses the actual driven legs and active destination.
- Added `RideService.retryPayment(...)` for a ride in `PAYMENT_PENDING`, using its stored receipt and completing the captain lifecycle after successful retry.
- Corrected FIRSTRIDE eligibility to include a trip fare of exactly ₹100, as stated in the handout.

## Scope note — read before submission
This is a corrected build of the supplied project, not a claim that every item in the handout is complete. The main program still demonstrates the fare estimates and wallet-paid happy path; it does **not yet execute all 12 simulated-day scenarios**. In particular, full cancellation/no-show fee carry-forward, a complete three-rejection dispatch flow, end-to-end cash-dues accounting, complete rating/leaderboard output, and all scenario-specific integration checks remain to be finished. The 41 passing checks are the checks that actually run; they do not prove those unexecuted scenarios.
