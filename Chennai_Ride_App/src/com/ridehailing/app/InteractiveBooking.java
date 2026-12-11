
package com.ridehailing.app;

import com.ridehailing.model.common.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.model.payment.*;
import com.ridehailing.notification.*;
import com.ridehailing.service.*;
import com.ridehailing.time.*;
import com.ridehailing.exception.*;

import java.time.*;
import java.util.*;

public final class InteractiveBooking {

    private static final Scanner sc = new Scanner(System.in);

    private static final Location[] PLACES = {
        ChennaiPlaces.EGMORE,
        ChennaiPlaces.T_NAGAR,
        ChennaiPlaces.CHENNAI_CENTRAL,
        ChennaiPlaces.KOYAMBEDU,
        ChennaiPlaces.CHENNAI_AIRPORT,
        ChennaiPlaces.TAMBARAM,
        ChennaiPlaces.CHROMEPET,
        ChennaiPlaces.PERUNGUDI,
        ChennaiPlaces.SHOLINGANALLUR
    };

    private static final VehicleType[] TYPES = {
        VehicleType.BIKE,
        VehicleType.AUTO,
        VehicleType.CAB_ECONOMY,
        VehicleType.CAB_PREMIUM
    };

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println(" CHENNAI RIDE APP - INTERACTIVE BOOKING");
        System.out.println(" Java 17 | Simulated ride booking");
        System.out.println("==========================================");

        try {
            runBooking();
        } catch (Exception e) {
            System.out.println("\nBooking could not be completed.");
            System.out.println("Reason: " + e.getMessage());
        }
    }

    private static void runBooking() throws Exception {

        SimulatedClock clock =
            new SimulatedClock(LocalDateTime.now().withSecond(0).withNano(0));

        List<Captain> captains = seedCaptains(clock);

        NotificationLog log = new NotificationLog();

        List<Notifier> notifiers = List.of(
            new PushNotifier(log),
            new SmsNotifier(log)
        );

        FareService fareService = new FareService();
        MatchingService matching = new MatchingService(captains);

        RideService rides = new RideService(
            fareService, matching, clock, notifiers
        );

        System.out.println("\nCUSTOMER DETAILS");

        String name = readNonEmpty("Enter customer name: ");
        String phone = readPhone();
        String upi = readUpi();

        System.out.println("\nCHOOSE PICKUP LOCATION");
        Location pickup = choosePlace();

        System.out.println("\nCHOOSE DESTINATION");
        Location drop;

        do {
            drop = choosePlace();
            if (pickup.equals(drop)) {
                System.out.println("Pickup and destination must differ.");
            }
        } while (pickup.equals(drop));

        System.out.println("\nCHOOSE VEHICLE");

        for (int i = 0; i < TYPES.length; i++) {
            System.out.println((i + 1) + ". " + TYPES[i].label());
        }

        VehicleType type = TYPES[readInt("Choose vehicle: ", 1, 4) - 1];

        int passengers = readInt(
            "Number of passengers: ", 1, 6
        );

        System.out.println("\nPAYMENT METHOD");
        System.out.println("1. Cash");
        System.out.println("2. UPI (simulated)");
        System.out.println("3. Wallet");

        PaymentMethod method = switch (readInt("Choose payment: ", 1, 3)) {
            case 1 -> PaymentMethod.CASH;
            case 2 -> PaymentMethod.UPI;
            default -> PaymentMethod.WALLET;
        };

        Customer customer = new Customer(name, phone, pickup, upi);

        if (method == PaymentMethod.WALLET) {
            System.out.println("\nWallet top-up for testing.");
            String amount = readNonEmpty("Enter wallet amount (₹): ");
            customer.topUpWallet(Money.of(amount));
            System.out.println("Wallet balance: " + customer.getWalletBalance());
        }

        Vehicle sampleVehicle = captains.stream()
            .map(Captain::getVehicle)
            .filter(v -> v.getType() == type)
            .findFirst()
            .orElseThrow();

        long supply = matching.availableCount(type, pickup);

        FareEstimate estimate = fareService.estimate(
            sampleVehicle, pickup, drop, clock.now(), 1, (int) supply
        );

        System.out.println("\nFARE ESTIMATE");
        System.out.println("Pickup: " + pickup.getName());
        System.out.println("Destination: " + drop.getName());
        System.out.println("Vehicle: " + type.label());
        System.out.println("Distance: " +
            String.format("%.2f km", pickup.distanceTo(drop)));
        System.out.println("Estimated fare: " + estimate.amount());
        System.out.println("Surge: " + estimate.surge() + "x");
        System.out.println("Estimated travel time: " +
            estimate.etaMinutes() + " minutes");

        System.out.println("\nConfirming booking...");

        Ride ride = rides.bookRide(
            customer, pickup, drop, type, passengers, method
        );

        System.out.println("Booking created: " + ride.getId());

        rides.dispatch(ride);

        System.out.println("Captain assigned: " +
            ride.getCaptain().getName());

        System.out.println("Vehicle registration: " +
            ride.getCaptain().getVehicle().getRegistrationNumber());

        rides.arrive(ride);
        System.out.println("Captain has arrived at pickup.");

        String correctOtp = ride.revealOtpTo(customer);

        System.out.println("\nDEMO OTP: " + correctOtp);
        System.out.println("(This is displayed for local testing.)");

        boolean started = false;

        for (int attempt = 1; attempt <= 3; attempt++) {
            String enteredOtp = readNonEmpty("Enter ride OTP: ");

            try {
                rides.start(ride, enteredOtp);
                started = true;
                System.out.println("OTP verified. Ride started!");
                break;
            } catch (InvalidOtpException e) {
                System.out.println("Incorrect OTP. Attempts remaining: " +
                    (2 - attempt));
            }
        }

        if (!started) {
            System.out.println("Ride status: " + ride.getStatus());
            return;
        }

        System.out.println("\nRide in progress...");

        try {
            FareReceipt receipt = rides.finishAndPay(
                ride, createPayment(method, customer)
            );

            System.out.println("\nRIDE COMPLETED");
            System.out.println("Final receipt:");
            System.out.println(receipt);

        } catch (RideHailingException e) {
            System.out.println("\nPayment issue: " + e.getMessage());
            System.out.println("Ride status: " + ride.getStatus());
        }

        System.out.println("\nRIDE TIMELINE");
        System.out.println(ride.timelineAsText());

        System.out.println("\nNOTIFICATIONS");
        System.out.println(log);

        System.out.println("Final ride status: " + ride.getStatus());
        System.out.println("Simulated time: " + clock.now());
    }

    private static List<Captain> seedCaptains(
        SimulatedClock clock
    ) throws Exception {

        List<Captain> captains = new ArrayList<>();
        int number = 1;

        for (Location location : PLACES) {
            for (VehicleType type : TYPES) {

                String suffix = String.format("%04d", number);

                Vehicle vehicle = switch (type) {
                    case BIKE ->
                        new Bike("TN-09-AB-" + suffix, "Test Bike");
                    case AUTO ->
                        new Auto("TN-09-CD-" + suffix, "Test Auto");
                    case CAB_ECONOMY ->
                        new CabEconomy("TN-09-EF-" + suffix, "Test Economy Cab");
                    case CAB_PREMIUM ->
                        new CabPremium("TN-09-GH-" + suffix, "Test Premium Cab");
                };

                Captain captain = new Captain(
                    "Test Captain " + number,
                    "+91 98401 " + String.format("%05d", 30000 + number),
                    location,
                    vehicle
                );

                captain.verifyKyc();
                captain.goOnline(location, clock.now());

                captains.add(captain);
                number++;
            }
        }

        return captains;
    }

    private static Payable createPayment(
        PaymentMethod method, Customer customer
    ) {
        return switch (method) {
            case CASH -> new CashPayment();
            case UPI -> new UpiPayment();
            case WALLET -> new WalletPayment(customer);
        };
    }

    private static Location choosePlace() {
        for (int i = 0; i < PLACES.length; i++) {
            System.out.println(
                (i + 1) + ". " + PLACES[i].getName()
            );
        }

        return PLACES[readInt("Enter location number: ", 1, 9) - 1];
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(sc.nextLine().trim());

                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Ask again.
            }

            System.out.println("Enter a number between " + min + " and " + max + ".");
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    private static String readPhone() {
        while (true) {
            String phone = readNonEmpty(
                "Enter phone (+91 98401 23456): "
            );

            if (phone.matches("\\+91 \\d{5} \\d{5}")) {
                return phone;
            }

            System.out.println("Use the format +91 98401 23456.");
        }
    }

    private static String readUpi() {
        while (true) {
            String upi = readNonEmpty("Enter UPI ID (example@okaxis): ");

            if (upi.contains("@")) {
                return upi;
            }

            System.out.println("Enter a valid-looking UPI ID containing @.");
        }
    }
}
