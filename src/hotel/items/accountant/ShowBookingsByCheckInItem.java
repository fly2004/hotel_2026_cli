package hotel.items.accountant;

import java.time.LocalDate;
import java.util.List;

import hotel.HotelApplContext;
import hotel.items.HotelItem;
import hotel.models.Booking;

public class ShowBookingsByCheckInItem extends HotelItem{

	public ShowBookingsByCheckInItem(HotelApplContext context) {
		super(context);
		// TODO Auto-generated constructor stub
	}

	@Override
	public String displayName() {
		
		return "Show bookings for selected day";
	}

	@Override
	public void perform() {
		LocalDate selected = inOut.inputDate("Enter date in format", dateFormate);
		if(selected==null)
			return;
		List<Booking> bookings = hotelService.getBookingsStartOn(selected);
		showBookings(bookings, "No bookings found for "+ selected);
		
	}

}
