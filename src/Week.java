// Dates use YYYY-MM-DD so they can also be compared as strings.
public class Week {
    private String[] dates = new String[7];

    public Week(String date) {
        show(date);
    }

    private static String moveDay(String date, int step) {
        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));
        int day = Integer.parseInt(date.substring(8)) + step;

        if (day == 0) {
            month--;
            if (month == 0) {
                month = 12;
                year--;
            }
            day = InputCheck.daysInMonth(year, month);
        } else if (day > InputCheck.daysInMonth(year, month)) {
            day = 1;
            month++;
            if (month == 13) {
                month = 1;
                year++;
            }
        }
        if (year < 1 || year > 9999) {
            throw new IllegalArgumentException("Choose a week within years 0001 to 9999.");
        }
        return String.format("%04d-%02d-%02d", year, month, day);
    }

    public void show(String date) {
        date = InputCheck.date(date);
        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));
        int day = Integer.parseInt(date.substring(8));
        // January 1 of year 1 was Monday. Count full years and leap days since then.
        int years = year - 1;
        int count = 365 * years + years / 4 - years / 100 + years / 400;
        for (int m = 1; m < month; m++) {
            count += InputCheck.daysInMonth(year, m);
        }
        int weekday = (count + day) % 7;
        for (int i = 0; i < weekday; i++) {
            date = moveDay(date, -1);
        }
        String[] next = new String[7];
        next[0] = date;
        for (int i = 1; i < 7; i++) {
            next[i] = moveDay(next[i - 1], 1);
        }
        dates = next;
    }

    public String getDate(int day) {
        return dates[day];
    }

    public void previous() {
        show(moveDay(dates[0], -1));
    }

    public void next() {
        show(moveDay(dates[6], 1));
    }
}
