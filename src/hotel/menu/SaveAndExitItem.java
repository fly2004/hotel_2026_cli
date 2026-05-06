package hotel.menu;

import java.io.IOException;

import hotel.HotelApplContext;
import hotel.items.HotelItem;

public class SaveAndExitItem extends HotelItem{

	public SaveAndExitItem(HotelApplContext context) {
		super(context);
	
	}

	@Override
	public String displayName() {
		
		return "Save and exit";
	}

	@Override
	public void perform() {
		try {
			context.saveAll();
			inOut.outputlLine("Data saved successfully");
		} catch (Exception e) {
			
			throw new IllegalStateException("Failed to save data: "+ e.getMessage());
		}
		
	}

	@Override
	public boolean isExit() {
		
		return true;
	}
}
