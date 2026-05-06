package hotel;

import java.io.File;
import java.time.LocalDate;
import java.util.Map;

import cli.ConsoleInputOutput;
import cli.Inputoutput;
import cli.Item;
import cli.Menu;
import cli.SubmenuItem;
import hotel.generator.RandomHotelDataGenerator;
import hotel.interfaces.IBookingFileService;
import hotel.interfaces.IGuestFileService;
import hotel.interfaces.IHotelAnalyticsService;
import hotel.interfaces.IHotelService;
import hotel.interfaces.IRandomHotelDataGenerator;
import hotel.interfaces.IRoomFileService;
import hotel.interfaces.IRoomTypeFileService;
import hotel.items.accountant.ShowAllStatisticsItem;
import hotel.items.accountant.ShowBookingsByCheckInItem;
import hotel.items.accountant.ShowMostPopularRoomForRangeAgeItem;
import hotel.items.accountant.ShowOccupancyForDateItem;
import hotel.items.guest.CancelMyBookingItem;
import hotel.items.guest.CreateBookingItem;
import hotel.items.guest.RegisterGuestItem;
import hotel.items.guest.ShowAvailableRoomsItem;
import hotel.items.guest.ShowMyBookingsItem;
import hotel.items.manager.AddGuestItem;
import hotel.items.manager.AddRoomItem;
import hotel.items.manager.AddRoomTypeItem;
import hotel.items.manager.RemoveBookingItem;
import hotel.items.manager.RemoveGuestItem;
import hotel.items.manager.RemoveRoomItem;
import hotel.items.manager.RemoveRoomTypeItem;
import hotel.items.manager.ShowBookingsItem;
import hotel.items.manager.ShowGuestsItem;
import hotel.items.manager.ShowRoomTypesItem;
import hotel.items.manager.ShowRoomsItem;
import hotel.menu.BackItem;
import hotel.menu.SaveAndExitItem;
import hotel.models.Booking;
import hotel.models.Guest;
import hotel.models.Room;
import hotel.models.RoomType;
import hotel.services.BookingFileService;
import hotel.services.DataStreamService;
import hotel.services.GuestFileService;
import hotel.services.HotelAnalyticsService;
import hotel.services.HotelService;
import hotel.services.RoomFileService;

public class HotelApplCLI {
    private static final String ROOM_TYPES_FILE = "roomtypes.data";
    private static final String ROOMS_FILE = "rooms.data";
    private static final String BOOKINGS_FILE = "bookings.data";
    private static final String GUESTS_FILE = "guests.data";
    private static final String DATE_FORMAT = "yyyy-MM-dd";

    public static void main(String[] args) {
        try {
            IRandomHotelDataGenerator generator = new RandomHotelDataGenerator();
            IRoomTypeFileService roomTypeFileService = new DataStreamService();
            IRoomFileService roomFileService = new RoomFileService();
            IBookingFileService bookingFileService = new BookingFileService();
            IHotelAnalyticsService analyticsService = new HotelAnalyticsService();
            IGuestFileService guestFileService = new GuestFileService();
            IHotelService hotelService = new HotelService();

            String roomTypesPath = new File(ROOM_TYPES_FILE).getAbsolutePath();
            String roomsPath = new File(ROOMS_FILE).getAbsolutePath();
            String bookingsPath = new File(BOOKINGS_FILE).getAbsolutePath();
            String guestsPath = new File(GUESTS_FILE).getAbsolutePath();

            Map<String, RoomType> roomTypes = loadOrGenerateRoomTypes(generator, roomTypeFileService, roomTypesPath);
            Map<Integer, Room> rooms = loadOrGenerateRooms(generator, roomFileService, roomsPath, roomTypes);
            Map<Integer, Guest> guests = loadOrGenerateGuests(generator, guestFileService, guestsPath);
            Map<Integer, Booking> bookings = loadOrGenerateBookings(generator, bookingFileService, bookingsPath, guests,
                    rooms);

            roomTypes.values().forEach(hotelService::addRoomType);
            rooms.values().forEach(hotelService::addRoom);
            guests.values().forEach(hotelService::addGuest);
            bookings.values().forEach(hotelService::addBooking);
            hotelService.rebuildBookingsByCheckInDate();

            Inputoutput inOut = new ConsoleInputOutput();

            HotelApplContext contex = new HotelApplContext(inOut, hotelService, analyticsService, bookingFileService,
                    roomFileService, roomTypeFileService, guestFileService, roomTypesPath, roomsPath, bookingsPath,
                    guestsPath, DATE_FORMAT);

            Menu menu = new Menu(getMainMenuItems(contex), inOut);
            menu.runMenu();

        
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Item[] getMainMenuItems(HotelApplContext contex) {
		
		return new Item[] {
				new SubmenuItem("Guest", contex.getInOut(), getGuestItems(contex)),
				new SubmenuItem("Manager", contex.getInOut(), getManagerItems(contex)),
				new SubmenuItem("Accountant", contex.getInOut(), getAccountantItems(contex)),
				new SaveAndExitItem(contex)
		};
	}

	private static Item[] getAccountantItems(HotelApplContext contex) {
		
		return new Item[] {
				new ShowAllStatisticsItem(contex),
				new ShowBookingsByCheckInItem(contex),
				new ShowMostPopularRoomForRangeAgeItem(contex),
				new ShowOccupancyForDateItem(contex),
				new BackItem()
		};
	}

	private static Item[] getManagerItems(HotelApplContext contex) {
		
		return new Item[] {
				new AddGuestItem(contex),
				new AddRoomItem(contex),
				new AddRoomTypeItem(contex),
				new RemoveBookingItem(contex),
				new RemoveGuestItem(contex),
				new RemoveRoomItem(contex),
				new RemoveRoomTypeItem(contex),
				new ShowBookingsItem(contex),
				new ShowGuestsItem(contex),
				new ShowRoomsItem(contex),
				new ShowRoomTypesItem(contex),
				new BackItem()
		};
	}

	private static Item[] getGuestItems(HotelApplContext contex) {
		
		return new Item[] {
				new RegisterGuestItem(contex),
				new ShowAvailableRoomsItem(contex),
				new CreateBookingItem(contex),
				new CancelMyBookingItem(contex),
				new ShowMyBookingsItem(contex),
				new BackItem()
				
		};
	}

	private static boolean fileExistsAndNotEmpty(String fileName) {
        File file = new File(fileName);
        return file.exists() && file.length() > 0;
    }

    private static Map<String, RoomType> loadOrGenerateRoomTypes(IRandomHotelDataGenerator generator,
            IRoomTypeFileService roomTypeFileService, String fileName) throws Exception {
        if (fileExistsAndNotEmpty(fileName)) {
            try {
                return roomTypeFileService.loadRoomTypes(fileName);
            } catch (Exception e) {
                System.out.println("Failed to load room types, generating defaults: " + e.getMessage());
            }
        }
        Map<String, RoomType> roomTypes = generator.getRoomTypes();
        roomTypeFileService.saveRoomTypes(roomTypes, fileName);
        return roomTypes;
    }

    private static Map<Integer, Room> loadOrGenerateRooms(IRandomHotelDataGenerator generator,
            IRoomFileService roomFileService, String fileName, Map<String, RoomType> roomTypes) throws Exception {
        if (fileExistsAndNotEmpty(fileName)) {
            try {
                return roomFileService.loadRooms(fileName);
            } catch (Exception e) {
                System.out.println("Failed to load rooms, generating defaults: " + e.getMessage());
            }
        }
        Map<Integer, Room> rooms = generator.getRooms(roomTypes);
        roomFileService.saveRooms(rooms, fileName);
        return rooms;
    }

    private static Map<Integer, Guest> loadOrGenerateGuests(IRandomHotelDataGenerator generator,
            IGuestFileService guestFileService, String fileName) throws Exception {
        if (fileExistsAndNotEmpty(fileName)) {
            try {
                return guestFileService.loadGuests(fileName);
            } catch (Exception e) {
                System.out.println("Failed to load guests, generating defaults: " + e.getMessage());
            }
        }
        Map<Integer, Guest> guests = generator.getGuests();
        guestFileService.saveGuests(guests, fileName);
        return guests;
    }

    private static Map<Integer, Booking> loadOrGenerateBookings(IRandomHotelDataGenerator generator,
            IBookingFileService bookingFileService, String fileName, Map<Integer, Guest> guests,
            Map<Integer, Room> rooms) throws Exception {
        if (fileExistsAndNotEmpty(fileName)) {
            try {
                return bookingFileService.loadBookings(fileName);
            } catch (Exception e) {
                System.out.println("Failed to load bookings, generating defaults: " + e.getMessage());
            }
        }
        Map<Integer, Booking> bookings = generator.getBookings(guests, rooms);
        bookingFileService.saveBookings(bookings, fileName);
        return bookings;
    }
}