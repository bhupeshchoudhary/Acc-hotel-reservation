package ui;

import api.AdminResource;
import model.Customer;
import model.IRoom;
import model.Room;
import model.FreeRoom;
import model.RoomType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private static final AdminResource adminResource = AdminResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    public static void adminMenu() {
        boolean keepRunning = true;

        while (keepRunning) {
            try {
                System.out.println("\nAdmin Menu");
                System.out.println("============================================");
                System.out.println("1. See all Customers");
                System.out.println("2. See all Rooms");
                System.out.println("3. See all Reservations");
                System.out.println("4. Add a Room");
                System.out.println("5. Add Test Data");
                System.out.println("6. Back to Main Menu");
                System.out.println("============================================");
                System.out.print("Please select a number for the menu option: ");

                String selection = scanner.nextLine();

                switch (selection) {
                    case "1":
                        displayAllCustomers();
                        break;
                    case "2":
                        displayAllRooms();
                        break;
                    case "3":
                        displayAllReservations();
                        break;
                    case "4":
                        addARoom();
                        break;
                    case "5":
                        addTestData();
                        break;
                    case "6":
                        keepRunning = false;
                        break;
                    default:
                        System.out.println("Invalid selection. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }
    }

    private static void displayAllCustomers() {
        Collection<Customer> customers = adminResource.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.println("\nAll Customers:");
        System.out.println("============================================");
        for (Customer customer : customers) {
            System.out.println(customer);
        }
    }

    private static void displayAllRooms() {
        Collection<IRoom> rooms = adminResource.getAllRooms();

        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
            return;
        }

        System.out.println("\nAll Rooms:");
        System.out.println("============================================");
        for (IRoom room : rooms) {
            System.out.println(room);
        }
    }

    private static void displayAllReservations() {
        System.out.println("\nAll Reservations:");
        System.out.println("============================================");
        adminResource.displayAllReservations();
    }

    private static void addARoom() {
        try {
            List<IRoom> rooms = new ArrayList<>();
            boolean addMoreRooms = true;

            while (addMoreRooms) {
                System.out.print("Enter room number: ");
                String roomNumber = scanner.nextLine();

                if (roomNumber.trim().isEmpty()) {
                    System.out.println("Room number cannot be empty.");
                    continue;
                }

                System.out.print("Enter price per night: ");
                String priceInput = scanner.nextLine();
                Double price;

                try {
                    price = Double.parseDouble(priceInput);
                    if (price < 0) {
                        System.out.println("Price cannot be negative.");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid price format.");
                    continue;
                }

                System.out.println("Enter room type:");
                System.out.println("1. Single bed");
                System.out.println("2. Double bed");
                System.out.print("Enter your choice (1 or 2): ");
                String roomTypeChoice = scanner.nextLine();

                RoomType roomType;
                if ("1".equals(roomTypeChoice)) {
                    roomType = RoomType.SINGLE;
                } else if ("2".equals(roomTypeChoice)) {
                    roomType = RoomType.DOUBLE;
                } else {
                    System.out.println("Invalid room type selection.");
                    continue;
                }

                IRoom room;
                if (price == 0.0) {
                    room = new FreeRoom(roomNumber, roomType);
                } else {
                    room = new Room(roomNumber, price, roomType);
                }

                rooms.add(room);
                System.out.println("Room added successfully!");

                System.out.print("Would you like to add another room? (y/n): ");
                String continueChoice = scanner.nextLine();

                while (!continueChoice.toLowerCase().equals("y") &&
                        !continueChoice.toLowerCase().equals("n") &&
                        !continueChoice.toLowerCase().equals("yes") &&
                        !continueChoice.toLowerCase().equals("no")) {
                    System.out.print("Please enter yes or no: ");
                    continueChoice = scanner.nextLine();
                }

                if (continueChoice.toLowerCase().startsWith("n")) {
                    addMoreRooms = false;
                }
            }

            if (!rooms.isEmpty()) {
                adminResource.addRoom(rooms);
                System.out.println("All rooms have been added to the system!");
            }

        } catch (Exception e) {
            System.out.println("Error adding room: " + e.getMessage());
        }
    }

    private static void addTestData() {
        try {
            // Add test rooms
            List<IRoom> testRooms = new ArrayList<>();
            testRooms.add(new Room("100", 100.0, RoomType.SINGLE));
            testRooms.add(new Room("101", 150.0, RoomType.DOUBLE));
            testRooms.add(new Room("102", 125.0, RoomType.SINGLE));
            testRooms.add(new FreeRoom("200", RoomType.DOUBLE));
            testRooms.add(new FreeRoom("201", RoomType.SINGLE));

            adminResource.addRoom(testRooms);

            System.out.println("Test data added successfully!");
            System.out.println("Added rooms: 100 ($100), 101 ($150), 102 ($125), 200 (Free), 201 (Free)");

        } catch (Exception e) {
            System.out.println("Error adding test data: " + e.getMessage());
        }
    }
}