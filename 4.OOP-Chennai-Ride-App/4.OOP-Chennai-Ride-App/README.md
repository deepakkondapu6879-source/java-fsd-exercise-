# OOP in Java: Chennai Ride App

A console ride-booking app for Chennai, written in plain Java (no libraries, no database) to practise object-oriented programming.

## OOP concepts used

| Concept | Where |
|---|---|
| Encapsulation | Private fields + validation in `Person`, `Rider`, `Driver`, `Location`; `Rider.getRideHistory()` returns a read-only list |
| Abstraction | `abstract class Person`, `abstract class Vehicle` |
| Inheritance | `Rider`, `Driver` extend `Person`; `Bike`, `Auto`, `Cab` extend `Vehicle` |
| Polymorphism | `Vehicle.calculateFare()` uses each subclass's own rates; `Person.getRole()`; `PaymentMethod.pay()` |
| Interfaces | `PaymentMethod` (`CashPayment`, `WalletPayment`), `PricingPolicy` (`StandardPricing`, `PeakHourPricing`) |
| Enums | `VehicleType`, `RideStatus` (the enum knows which status changes are legal) |
| Composition | `Driver` has a `Vehicle`; `Ride` has a `Rider`, `Driver`, two `Location`s; `Rider` has a ride history |
| Custom exceptions | `RideException` -> `NoDriverAvailableException`, `InsufficientBalanceException`, `InvalidRideStateException` |

## How it works

1. Register riders and drivers with `RideService`.
2. `requestRide(...)` picks the **nearest available driver** with the requested vehicle type (haversine distance between real Chennai coordinates) and calculates the fare.
3. `startRide` -> `completeRide(ride, payment)` -> `rateDriver`. A ride can be cancelled before it starts.
4. Fare = `(base + km x rate per km)`, never below the vehicle's minimum, multiplied by the pricing policy (peak hours 8-11 and 17-21 = 1.5x, 23-5 = 1.25x).

| Vehicle | Seats | Base | Per km | Minimum |
|---|---|---|---|---|
| Bike | 1 | Rs.15 | Rs.7 | Rs.30 |
| Auto | 3 | Rs.30 | Rs.15 | Rs.50 |
| Cab | 4 | Rs.50 | Rs.18 | Rs.100 |

## Ledger ("the books")

Every payment is recorded on the rider (wallet vs cash). The books balance when
**money paid by riders = driver earnings = sum of completed fares**. Cancelled rides and
declined wallet payments add nothing. `RideService.printLedger()` prints it and ends with
`Books balanced: YES` (or `NO`).

## Run

Requires JDK 17 or newer. From this folder:

```bash
javac *.java
java SelfCheck     # 55 automated checks, exits with code 1 if any fail
java Main          # demo trip + worked fare examples + simulated day + ledger
java SimulatedDay  # just the worked examples, simulated day and ledger
```

On Windows PowerShell the same commands work unchanged.

## Files

- `Main.java`: demo trip, then runs `SimulatedDay`
- `SimulatedDay.java`: 5 worked fare examples (by hand vs code), a day of 9 rides, ledger check
- `SelfCheck.java`: self-checking test (PASS/FAIL per check)
- `RideService.java`: matching, pricing and ride life cycle
- `Ride.java`, `RideStatus.java`
- `Person.java`, `Rider.java`, `Driver.java`
- `Vehicle.java`, `Bike.java`, `Auto.java`, `Cab.java`, `VehicleType.java`
- `PaymentMethod.java`, `CashPayment.java`, `WalletPayment.java`
- `PricingPolicy.java`, `StandardPricing.java`, `PeakHourPricing.java`
- `Location.java`
- `RideException.java` and its three subclasses
