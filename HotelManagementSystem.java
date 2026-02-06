import java.io.*;
import java.time.LocalDate;
import java.util.*;

/*
    FULL CONSOLE BASED HOTEL MANAGEMENT SYSTEM
    SINGLE FILE | FILE STORAGE | PRODUCTION STYLE
*/

public class HotelManagementSystem {

    /* ===================== MODELS ===================== */

    static class Room implements Serializable {
        int roomNumber;
        String type;
        double price;
        boolean available;

        Room(int roomNumber, String type, double price) {
            this.roomNumber = roomNumber;
            this.type = type;
            this.price = price;
            this.available = true;
        }

        public String toString() {
            return "Room No: " + roomNumber +
                    " | Type: " + type +
                    " | Price: ₹" + price +
                    " | Available: " + available;
        }
    }

    static class Customer implements Serializable {
        int id;
        String name;
        String phone;

        Customer(int id, String name, String phone) {
            this.id = id;
            this.name = name;
            this.phone = phone;
        }

        public String toString() {
            return "Customer ID: " + id +
                    " | Name: " + name +
                    " | Phone: " + phone;
        }
    }

    static class Booking implements Serializable {
        int roomNumber;
        int customerId;
        LocalDate checkInDate;

        Booking(int roomNumber, int customerId) {
            this.roomNumber = roomNumber;
            this.customerId = customerId;
            this.checkInDate = LocalDate.now();
        }
    }

    /* ===================== FILE UTILITY ===================== */

    static class FileUtil {

        static <T> ArrayList<T> load(String file) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                return (ArrayList<T>) ois.readObject();
            } catch (Exception e) {
                return new ArrayList<>();
            }
        }

        static <T> void save(String file, ArrayList<T> data) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(data);
            } catch (Exception e) {
                System.out.println("File save error");
            }
        }
    }

    /* ===================== SERVICE LAYER ===================== */

    static class HotelService {

        ArrayList<Room> rooms;
        ArrayList<Customer> customers;
        ArrayList<Booking> bookings;

        HotelService() {
            rooms = FileUtil.load("rooms.dat");
            customers = FileUtil.load("customers.dat");
            bookings = FileUtil.load("bookings.dat");
        }

        void addRoom(Room room) {
            rooms.add(room);
            FileUtil.save("rooms.dat", rooms);
            System.out.println("Room added successfully");
        }

        void showRooms() {
            if (rooms.isEmpty()) {
                System.out.println("No rooms found");
                return;
            }
            rooms.forEach(System.out::println);
        }

        void addCustomer(Customer customer) {
            customers.add(customer);
            FileUtil.save("customers.dat", customers);
            System.out.println("Customer added successfully");
        }

        void bookRoom(int roomNo, int customerId) {
            Room room = findRoom(roomNo);
            if (room == null || !room.available) {
                System.out.println("Room not available");
                return;
            }

            room.available = false;
            bookings.add(new Booking(roomNo, customerId));

            FileUtil.save("rooms.dat", rooms);
            FileUtil.save("bookings.dat", bookings);

            System.out.println("Room booked successfully");
        }

        void checkout(int roomNo) {
            Room room = findRoom(roomNo);
            if (room == null) {
                System.out.println("Invalid room number");
                return;
            }

            Booking booking = null;
            for (Booking b : bookings) {
                if (b.roomNumber == roomNo) {
                    booking = b;
                    break;
                }
            }

            if (booking == null) {
                System.out.println("Room is not booked");
                return;
            }

            long days = Math.max(1,
                    java.time.temporal.ChronoUnit.DAYS.between(
                            booking.checkInDate, LocalDate.now()));

            double bill = days * room.price;

            room.available = true;
            bookings.remove(booking);

            FileUtil.save("rooms.dat", rooms);
            FileUtil.save("bookings.dat", bookings);

            System.out.println("Checkout successful");
            System.out.println("Total days: " + days);
            System.out.println("Total bill: ₹" + bill);
        }

        Room findRoom(int roomNo) {
            for (Room r : rooms) {
                if (r.roomNumber == roomNo)
                    return r;
            }
            return null;
        }
    }

    /* ===================== MAIN UI ===================== */

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        HotelService service = new HotelService();

        while (true) {
            System.out.println("\n===== HOTEL MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Room");
            System.out.println("2. View Rooms");
            System.out.println("3. Add Customer");
            System.out.println("4. Book Room");
            System.out.println("5. Checkout & Bill");
            System.out.println("6. Exit");
            System.out.print("Choose option: ");

            int choice;
            try {
                choice = sc.nextInt();
            } catch (Exception e) {
                sc.next();
                System.out.println("Invalid input");
                continue;
            }

            switch (choice) {

                case 1 -> {
                    System.out.print("Room Number: ");
                    int no = sc.nextInt();
                    System.out.print("Room Type: ");
                    String type = sc.next();
                    System.out.print("Price per day: ");
                    double price = sc.nextDouble();
                    service.addRoom(new Room(no, type, price));
                }

                case 2 -> service.showRooms();

                case 3 -> {
                    System.out.print("Customer ID: ");
                    int id = sc.nextInt();
                    System.out.print("Name: ");
                    String name = sc.next();
                    System.out.print("Phone: ");
                    String phone = sc.next();
                    service.addCustomer(new Customer(id, name, phone));
                }

                case 4 -> {
                    System.out.print("Room Number: ");
                    int rno = sc.nextInt();
                    System.out.print("Customer ID: ");
                    int cid = sc.nextInt();
                    service.bookRoom(rno, cid);
                }

                case 5 -> {
                    System.out.print("Room Number: ");
                    service.checkout(sc.nextInt());
                }

                case 6 -> {
                    System.out.println("Thank you for using system");
                    System.exit(0);
                }

                default -> System.out.println("Invalid choice");
            }
        }
    }
}