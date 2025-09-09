import static org.junit.jupiter.api.Assertions.*;

import java.util.GregorianCalendar;
import org.junit.jupiter.api.Test;

import calendar.Meeting;
import calendar.MeetingCalendar;

class CalendarEventTest {
	
	String descOne = "Something";
	String location = "Olin";
	GregorianCalendar startTime = new GregorianCalendar(2024, 9, 19, 14, 0);
	GregorianCalendar endTime = new GregorianCalendar(2024, 9, 19, 16, 0);
	GregorianCalendar midTime = new GregorianCalendar(2024, 9, 19, 15, 0);
	

	@Test
	void testOneTimeEvent() {
		CalendarEvent birthDay = new OneTimeEvent(descOne, location, startTime, endTime);
		MeetingCalendar bobCalendar = new MeetingCalendar();
		Meeting bobTest = new Meeting(descOne, location, startTime,endTime);
		
		birthDay.scheduleEvent(bobCalendar);
		
		assertEquals(bobTest, bobCalendar.findMeeting(midTime)); 
	}
}
