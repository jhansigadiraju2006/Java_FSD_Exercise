# Correction and verification notes

Compared against the supplied T.I.M.E. Chennai Ride App PDF and Markdown specification.

## Changes made
1. Fixed `Ride.endEarly()` so only the distance actually travelled to the early drop is billed.
2. Added a mutable active destination inside `Ride`; destination changes and early drop now update the destination used by `reachDestination()`.
3. Exposed current location/destination for service orchestration and captain drop-off.
4. Updated `RideService.finishAndPay()` to calculate the receipt from actual ride legs and the active destination, rather than always charging the original pickup-to-drop straight-line distance.
5. Added `RideService.retryPayment()` for pending payments and retained the receipt needed for retry.
6. Corrected FIRSTRIDE eligibility from strictly greater than ₹100 to greater-than-or-equal-to ₹100.
7. Expanded SelfCheck from 38 to 41 checks with exact worked-example totals and subtotal assertions.
8. Removed dependence on the machine clock in the captain setup check.

## Verification result
- `bash build.sh`: successful.
- Compiler target: `javac --release 17`.
- SelfCheck: 41 PASS, 0 FAIL.

## Remaining assignment gaps
The current `ChennaiRideApp.main()` still does not run all 12 required simulated-day scenarios. The service layer also needs fuller integration for cancellation/no-show fee ownership and carry-forward, captain rejection tracking and maximum-three-rejection behavior, complete cash dues/settlement accounting, and the full end-of-day captain/platform report. Do not submit this as a fully complete implementation until those gaps are implemented and tested.
