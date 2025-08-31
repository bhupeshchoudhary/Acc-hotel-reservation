import ui.MainMenu;
import ui.AdminMenu;
import service.ReservationService;
import model.Room;
import model.FreeRoom;
import model.RoomType;

public class HotelApplication {
    public static void main(String[] args) {
        System.out.println("Starting Hotel Reservation Application...");
        
        // Initialize with some test data
        initializeTestData();
        
        MainMenu.mainMenu();
    }
    
    private static void initializeTestData() {
        try {
            ReservationService reservationService = ReservationService.getInstance();
            
            // Add some test rooms
            reservationService.addRoom(new Room("100", 100.0, RoomType.SINGLE));
            reservationService.addRoom(new Room("200", 200.0, RoomType.DOUBLE));
            reservationService.addRoom(new Room("300", 150.0, RoomType.SINGLE));
            reservationService.addRoom(new FreeRoom("400", RoomType.DOUBLE));
            reservationService.addRoom(new FreeRoom("500", RoomType.SINGLE));
            
            System.out.println("Test data initialized with 5 rooms");
        } catch (Exception e) {
            System.out.println("Error initializing test data: " + e.getMessage());
        }
    }
}