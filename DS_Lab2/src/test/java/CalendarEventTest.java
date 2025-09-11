import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

import java.util.Calendar;
import java.util.GregorianCalendar;
import org.junit.jupiter.api.Test;

import calendar.Meeting;
import calendar.MeetingCalendar;

class CalendarEventTest {
	
	String desc;
	String location;
	GregorianCalendar startTime;
	GregorianCalendar endTime;
	GregorianCalendar midTime;
	GregorianCalendar outOfRangeTime;
	MeetingCalendar testCalendar;

	String descThere;
	String locationThere;
	GregorianCalendar startTimeThere;
	GregorianCalendar endTimeThere;
	GregorianCalendar midTimeThere;

	@BeforeEach
	void setUp() {
		desc = "Birthday Party";
		location = "Bob's House";

		startTime = new GregorianCalendar(2025, 9, 19, 14, 0);
		endTime = new GregorianCalendar(2025, 9, 19, 16, 0);
		midTime = new GregorianCalendar(2025, 9, 19, 15, 0);
		outOfRangeTime = new GregorianCalendar(2025, 9, 19, 17, 0);

		descThere = "Something There";
		locationThere = "Somewhere";
		startTimeThere = new GregorianCalendar(2025, 9, 20, 14, 0);
		endTimeThere = new GregorianCalendar(2025, 9, 20, 16, 0);
		midTimeThere = new GregorianCalendar(2025, 9, 20, 15, 0);

		testCalendar = new MeetingCalendar();
	}


	@Test
	void testOneTimeEvent() {
		assertNull(testCalendar.findMeeting(midTime));
		assertNull(testCalendar.findMeeting(outOfRangeTime));

		OneTimeEvent birthDay = new OneTimeEvent(desc, location, startTime, endTime);
		birthDay.scheduleEvent(testCalendar);

		Meeting expectedMeeting = new Meeting(desc, location, startTime, endTime);

		assertEquals(expectedMeeting, testCalendar.findMeeting(midTime));
		assertNull(testCalendar.findMeeting(outOfRangeTime));

		birthDay.scheduleEvent(testCalendar);
		assertEquals(expectedMeeting, testCalendar.findMeeting(midTime));

		//If event already there
		assertNull(testCalendar.findMeeting(midTimeThere));

		Meeting somethingThere = new Meeting(descThere, locationThere, startTimeThere, endTimeThere);
		testCalendar.addMeeting(somethingThere);
		assertEquals(somethingThere, testCalendar.findMeeting(midTimeThere));

		OneTimeEvent conflictEvent = new OneTimeEvent("Same Time Event", "No way man", startTimeThere, endTimeThere);
		conflictEvent.scheduleEvent(testCalendar);
		assertEquals(somethingThere, testCalendar.findMeeting(midTimeThere));
	}

	@Test
	void testPriorityEvent() {
		assertNull(testCalendar.findMeeting(midTime));
		assertNull(testCalendar.findMeeting(outOfRangeTime));

		Meeting somethingThere = new Meeting("Something There", "Somewhere", startTime, endTime);

		testCalendar.addMeeting(somethingThere);
		assertEquals(somethingThere, testCalendar.findMeeting(midTime));

		PriorityEvent urgentMeeting = new PriorityEvent("Urgent Meeting", "Grant", startTime, endTime);
		urgentMeeting.scheduleEvent(testCalendar);
		Meeting expectedMeeting = new Meeting("Urgent Meeting", "Grant", startTime, endTime);


		assertEquals(expectedMeeting, testCalendar.findMeeting(midTime));
		assertNotEquals(somethingThere, testCalendar.findMeeting(midTime));
	}

	@Test
	void testWeeklyEvent() {
		assertNull(testCalendar.findMeeting(midTime));
		assertNull(testCalendar.findMeeting(outOfRangeTime));

		GregorianCalendar repeatUntil = new GregorianCalendar(2025, 9, 27, 16, 0);

		WeeklyEvent weeklyMeeting = new WeeklyEvent("Weekly Meeting", "Young", startTime, endTime, repeatUntil);
		weeklyMeeting.scheduleEvent(testCalendar);
		Meeting expectedMeeting = new Meeting("Weekly Meeting", "Young", startTime, endTime);
		assertEquals(expectedMeeting, testCalendar.findMeeting(midTime));
		assertNull(testCalendar.findMeeting(outOfRangeTime));

		GregorianCalendar nextWeekMidTime = new GregorianCalendar(2025, 9, 26, 15, 0);
		Meeting expectedMeetingNextWeek = new Meeting("Weekly Meeting", "Young", new GregorianCalendar(2025, 9, 26, 14, 0), new GregorianCalendar(2025, 9, 26, 16, 0));

		assertEquals(expectedMeetingNextWeek, testCalendar.findMeeting(nextWeekMidTime));
		GregorianCalendar outsideMidTime = new GregorianCalendar(2025, 10, 2, 15, 0);
		assertNull(testCalendar.findMeeting(outsideMidTime));

		//If event already there
		assertNull(testCalendar.findMeeting(midTimeThere));

		Meeting somethingThere = new Meeting(descThere, locationThere, startTimeThere, endTimeThere);
		testCalendar.addMeeting(somethingThere);
		assertEquals(somethingThere, testCalendar.findMeeting(midTimeThere));

		WeeklyEvent conflictEvent = new WeeklyEvent("Same Time Event", "No way man", new GregorianCalendar(2025, 9, 13, 14, 0), new GregorianCalendar(2025, 9, 13, 16, 0), new GregorianCalendar(2025, 9, 21, 16, 0));
		conflictEvent.scheduleEvent(testCalendar);
		assertEquals(somethingThere, testCalendar.findMeeting(midTimeThere));
	}

	@Test
	void MultiDayPerWeekEvent() {
		assertNull(testCalendar.findMeeting(midTime));
		assertNull(testCalendar.findMeeting(outOfRangeTime));

		int[] days = {GregorianCalendar.MONDAY, GregorianCalendar.WEDNESDAY, GregorianCalendar.FRIDAY};
		GregorianCalendar repeatUntil = new GregorianCalendar(2025, 9, 26, 16, 0);
		MultiDayPerWeekEvent multiDayEvent = new MultiDayPerWeekEvent("Multi Day Event", "Olin", startTime, endTime, repeatUntil, days);
		multiDayEvent.scheduleEvent(testCalendar);

		Meeting expectedMeetingMonday = new Meeting("Multi Day Event", "Olin", new GregorianCalendar(2025, 9, 20, 14, 0), new GregorianCalendar(2025, 9, 20, 16, 0));
		Meeting expectedMeetingWednesday = new Meeting("Multi Day Event", "Olin", new GregorianCalendar(2025, 9, 22, 14, 0), new GregorianCalendar(2025, 9, 22, 16, 0));
		Meeting expectedMeetingFriday = new Meeting("Multi Day Event", "Olin", new GregorianCalendar(2025, 9, 24, 14, 0), new GregorianCalendar(2025, 9, 24, 16, 0));
		assertNull(testCalendar.findMeeting(midTime));
		assertNull(testCalendar.findMeeting(outOfRangeTime));

		GregorianCalendar nextMondayMidTime = new GregorianCalendar(2025, 9, 20, 15, 0);
		assertEquals(expectedMeetingMonday, testCalendar.findMeeting(nextMondayMidTime));
		GregorianCalendar nextTuesdayMidTime = new GregorianCalendar(2025, 9, 21, 15, 0);
		assertNull(testCalendar.findMeeting(nextTuesdayMidTime));
		GregorianCalendar nextWednesdayMidTime = new GregorianCalendar(2025, 9, 22, 15, 0);
		assertEquals(expectedMeetingWednesday, testCalendar.findMeeting(nextWednesdayMidTime));
		GregorianCalendar nextFridayMidTime = new GregorianCalendar(2025, 9, 24, 15, 0);
		assertEquals(expectedMeetingFriday, testCalendar.findMeeting(nextFridayMidTime));
		GregorianCalendar outsideMidTime = new GregorianCalendar(2025, 10, 25, 15, 0);
		assertNull(testCalendar.findMeeting(outsideMidTime));
		GregorianCalendar outsideNextMondayMidTime = new GregorianCalendar(2025, 9, 27, 15, 0);
		assertNull(testCalendar.findMeeting(outsideNextMondayMidTime));

		//If event already there
		startTimeThere = new GregorianCalendar(2025, 8, 22, 14, 0);
		endTimeThere = new GregorianCalendar(2025, 8, 22, 16, 0);
		midTimeThere = new GregorianCalendar(2025, 8, 22, 15, 0);

		assertNull(testCalendar.findMeeting(midTimeThere));
		Meeting somethingThere = new Meeting(descThere, locationThere, startTimeThere, endTimeThere);
		testCalendar.addMeeting(somethingThere);
		assertEquals(somethingThere, testCalendar.findMeeting(midTimeThere));

		MultiDayPerWeekEvent conflictEvent = new MultiDayPerWeekEvent("Same Time Event", "No way man", new GregorianCalendar(2025, 8, 18, 14, 0), new GregorianCalendar(2025, 8, 18, 16, 0), new GregorianCalendar(2025, 8, 23, 16, 0), days);
		conflictEvent.scheduleEvent(testCalendar);
		assertEquals(somethingThere, testCalendar.findMeeting(midTimeThere));

		Meeting expectedMeetingFridayConflict = new Meeting("Same Time Event", "No way man", new GregorianCalendar(2025, 8, 19, 14, 0), new GregorianCalendar(2025, 8, 19, 16, 0));
		assertEquals(expectedMeetingFridayConflict, testCalendar.findMeeting(new GregorianCalendar(2025, 8, 19, 15, 0)));
	}
}
