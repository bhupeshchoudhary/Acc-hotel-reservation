package service;

import model.Customer;
import model.IRoom;
import model.Reservation;
import model.Room;
import model.RoomType;
import model.FreeRoom;

import java.util.*;
import java.util.stream.Collectors;

public class ReservationService {
    private static ReservationService instance;
    private final Set<IRoom> rooms = new HashSet<>();
    private final Set<Reservation> reservations = new HashSet<>();

    private ReservationService() {}

    public static ReservationService getInstance() {
        if (instance == null) {
            instance = new ReservationService();
        }
        return instance;
    }

    public void addRoom(IRoom room) {
        rooms.add(room);
    }

    public IRoom getARoom(String roomId) {
        for (IRoom room : rooms) {
            if (room.getRoomNumber().equals(roomId)) {
                return room;
            }
        }
        return null;
    }

    public Reservation reserveARoom(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {
        // Check if room is available for the given dates
        if (!isRoomAvailable(room, checkInDate, checkOutDate)) {
            throw new IllegalArgumentException("Room " + room.getRoomNumber() + " is not available for the selected dates.");
        }
        
        Reservation reservation = new Reservation(customer, room, checkInDate, checkOutDate);
        reservations.add(reservation);
        return reservation;
    }

    public Collection<IRoom> findRooms(Date checkInDate, Date checkOutDate) {
        Collection<IRoom> availableRooms = new ArrayList<>();

        for (IRoom room : rooms) {
            if (isRoomAvailable(room, checkInDate, checkOutDate)) {
                availableRooms.add(room);
            }
        }

        return availableRooms;
    }

    private boolean isRoomAvailable(IRoom room, Date checkInDate, Date checkOutDate) {
        for (Reservation reservation : reservations) {
            if (reservation.getRoom().equals(room)) {
                if (datesOverlap(checkInDate, checkOutDate,
                        reservation.getCheckInDate(), reservation.getCheckOutDate())) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean datesOverlap(Date checkIn1, Date checkOut1, Date checkIn2, Date checkOut2) {
        // Check if the date ranges overlap
        // Two date ranges overlap if:
        // - checkIn1 < checkOut2 AND checkOut1 > checkIn2
        // - Also handle edge cases where dates are exactly the same
        return (checkIn1.before(checkOut2) || checkIn1.equals(checkOut2)) && 
               (checkOut1.after(checkIn2) || checkOut1.equals(checkIn2));
    }

    public Collection<IRoom> findAlternativeRooms(Date checkInDate, Date checkOutDate) {
        // Add 7 days to original dates
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(checkInDate);
        calendar.add(Calendar.DAY_OF_MONTH, 7);
        Date newCheckInDate = calendar.getTime();

        calendar.setTime(checkOutDate);
        calendar.add(Calendar.DAY_OF_MONTH, 7);
        Date newCheckOutDate = calendar.getTime();

        return findRooms(newCheckInDate, newCheckOutDate);
    }

    public Collection<Reservation> getCustomersReservation(Customer customer) {
        Collection<Reservation> customerReservations = new ArrayList<>();

        for (Reservation reservation : reservations) {
            if (reservation.getCustomer().equals(customer)) {
                customerReservations.add(reservation);
            }
        }

        return customerReservations;
    }

    public void printAllReservation() {
        for (Reservation reservation : reservations) {
            System.out.println(reservation);
        }
    }

    public Collection<IRoom> getAllRooms() {
        return rooms;
    }
}