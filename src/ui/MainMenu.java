package ui;

import api.HotelResource;
import model.IRoom;
import model.Reservation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Scanner;
import java.util.Calendar;

public class MainMenu {
    private static final HotelResource hotelResource = HotelResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public static void mainMenu() {
        boolean keepRunning = true;

        while (keepRunning) {
            try {
                System.out.println("\nWelcome to the Hotel Reservation Application");
                System.out.println("============================================");
                System.out.println("1. Find and reserve a room");
                System.out.println("2. See my reservations");
                System.out.println("3. Create an Account");
                System.out.println("4. Admin");
                System.out.println("5. Exit");
                System.out.println("============================================");
                System.out.print("Please select a number for the menu option: ");

                String selection = scanner.nextLine();

                switch (selection) {
                    case "1":
                        findAndReserveRoom();
                        break;
                    case "2":
                        seeMyReservations();
                        break;
                    case "3":
                        createAccount();
                        break;
                    case "4":
                        AdminMenu.adminMenu();
                        break;
                    case "5":
                        System.out.println("Thank you for using our Hotel Reservation Application!");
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

    private static void findAndReserveRoom() {
        try {
            Date checkInDate = getValidDate("Enter Check-In Date (dd/MM/yyyy): ");
            if (checkInDate == null) return;

            Date checkOutDate = getValidDate("Enter Check-Out Date (dd/MM/yyyy): ");
            if (checkOutDate == null) return;

            if (checkOutDate.before(checkInDate)) {
                System.out.println("Check-out date must be after check-in date.");
                return;
            }

            Collection<IRoom> availableRooms = hotelResource.findARoom(checkInDate, checkOutDate);

            if (availableRooms.isEmpty()) {
                System.out.println("No rooms available for your dates.");

                Collection<IRoom> alternativeRooms = hotelResource.findAlternativeRooms(checkInDate, checkOutDate);

                if (!alternativeRooms.isEmpty()) {
                    System.out.println("Would you like to see recommended rooms for alternative dates (+7 days)? y/n");
                    String response = scanner.nextLine();

                    if (response.toLowerCase().startsWith("y")) {
                        System.out.println("\nRecommended rooms for alternative dates:");
                        for (IRoom room : alternativeRooms) {
                            System.out.println(room);
                        }
                        
                        // Ask if user wants to book alternative dates
                        System.out.print("\nWould you like to book one of these alternative rooms? y/n: ");
                        String bookAlternative = scanner.nextLine();
                        
                        if (bookAlternative.toLowerCase().startsWith("y")) {
                            bookAlternativeRoom(alternativeRooms, checkInDate, checkOutDate);
                        }
                    }
                }
                return;
            }

            System.out.println("\nAvailable rooms:");
            for (IRoom room : availableRooms) {
                System.out.println(room);
            }

            System.out.print("\nWould you like to book a room? y/n: ");
            String bookChoice = scanner.nextLine();

            if (bookChoice.toLowerCase().startsWith("y")) {
                bookRoom(availableRooms, checkInDate, checkOutDate);
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static Date getValidDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String dateInput = scanner.nextLine();
                
                // Validate date format and range
                Date date = dateFormat.parse(dateInput);
                
                // Additional validation for reasonable date ranges
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                int month = calendar.get(Calendar.MONTH) + 1; // Calendar.MONTH is 0-based
                int day = calendar.get(Calendar.DAY_OF_MONTH);
                int year = calendar.get(Calendar.YEAR);
                
                if (month < 1 || month > 12) {
                    System.out.println("Invalid month. Month must be between 1 and 12.");
                    continue;
                }
                
                if (day < 1 || day > 31) {
                    System.out.println("Invalid day. Day must be between 1 and 31.");
                    continue;
                }
                
                // Check if year is reasonable (not too far in past or future)
                Calendar currentYear = Calendar.getInstance();
                int currentYearValue = currentYear.get(Calendar.YEAR);
                if (year < currentYearValue - 1 || year > currentYearValue + 10) {
                    System.out.println("Invalid year. Year must be reasonable.");
                    continue;
                }
                
                return date;
                
            } catch (ParseException e) {
                System.out.println("Invalid date format. Please use dd/MM/yyyy format (e.g., 25/12/2026).");
                System.out.println("Please try again.");
            }
        }
    }

    private static void bookRoom(Collection<IRoom> availableRooms, Date checkInDate, Date checkOutDate) {
        System.out.print("Do you have an account with us? y/n: ");
        String hasAccount = scanner.nextLine();

        if (!hasAccount.toLowerCase().startsWith("y")) {
            System.out.println("Please create an account first.");
            createAccount();
            return;
        }

        System.out.print("Enter your email: ");
        String email = scanner.nextLine();

        if (hotelResource.getCustomer(email) == null) {
            System.out.println("Customer not found. Please create an account first.");
            return;
        }

        System.out.print("What room number would you like to reserve? ");
        String roomNumber = scanner.nextLine();

        IRoom selectedRoom = hotelResource.getRoom(roomNumber);
        if (selectedRoom == null || !availableRooms.contains(selectedRoom)) {
            System.out.println("Invalid room selection.");
            return;
        }

        Reservation reservation = hotelResource.bookARoom(email, selectedRoom, checkInDate, checkOutDate);
        System.out.println("\nReservation created successfully!");
        System.out.println(reservation);
    }

    private static void bookAlternativeRoom(Collection<IRoom> alternativeRooms, Date originalCheckIn, Date originalCheckOut) {
        // Calculate alternative dates (+7 days)
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(originalCheckIn);
        calendar.add(Calendar.DAY_OF_MONTH, 7);
        Date alternativeCheckIn = calendar.getTime();

        calendar.setTime(originalCheckOut);
        calendar.add(Calendar.DAY_OF_MONTH, 7);
        Date alternativeCheckOut = calendar.getTime();

        System.out.println("\nAlternative dates: " + dateFormat.format(alternativeCheckIn) + " to " + dateFormat.format(alternativeCheckOut));
        
        bookRoom(alternativeRooms, alternativeCheckIn, alternativeCheckOut);
    }

    private static void seeMyReservations() {
        try {
            System.out.print("Enter your email: ");
            String email = scanner.nextLine();

            Collection<Reservation> reservations = hotelResource.getCustomersReservations(email);

            if (reservations == null || reservations.isEmpty()) {
                System.out.println("No reservations found for this email.");
                return;
            }

            System.out.println("\nYour reservations:");
            for (Reservation reservation : reservations) {
                System.out.println(reservation);
            }

        } catch (Exception e) {
            System.out.println("Error retrieving reservations: " + e.getMessage());
        }
    }

    private static void createAccount() {
        try {
            System.out.print("Enter your email: ");
            String email = scanner.nextLine();

            System.out.print("Enter your first name: ");
            String firstName = scanner.nextLine();

            System.out.print("Enter your last name: ");
            String lastName = scanner.nextLine();

            hotelResource.createACustomer(email, firstName, lastName);
            System.out.println("Account created successfully!");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error creating account: " + e.getMessage());
        }
    }
}