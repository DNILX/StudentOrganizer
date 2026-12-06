// A course repeats on the selected weekdays at the same time.
public class Meeting {
    public static final String[] DAYS = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    private String days;
    private String start;
    private String end;

    // Seven flags in Sunday-to-Saturday order also fit on one line in the file.
    public Meeting(String days, String start, String end) {
        if (days.length() != 7 || days.indexOf("1") < 0) {
            throw new IllegalArgumentException("Select at least one meeting day.");
        }
        for (int i = 0; i < days.length(); i++) {
            if (days.charAt(i) != '0' && days.charAt(i) != '1') {
                throw new IllegalArgumentException("Invalid meeting day.");
            }
        }
        this.start = InputCheck.time(start);
        this.end = InputCheck.time(end);
        if (this.end.compareTo(this.start) <= 0) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        this.days = days;
    }

    public boolean meetsOn(int day) {
        return days.charAt(day) == '1';
    }

    public String getDays() {
        return days;
    }

    public String getStart() {
        return start;
    }

    public String getEnd() {
        return end;
    }
}
