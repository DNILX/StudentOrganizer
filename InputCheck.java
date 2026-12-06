// Simple checks shared by the classes and the GUI.
public class InputCheck {
    public static String text(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required.");
        }
        if (value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(name + " must be on one line.");
        }
        return value.trim();
    }

    public static String choice(String value, String[] choices, String name) {
        for (int i = 0; i < choices.length; i++) {
            if (choices[i].equals(value)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Choose a valid " + name + ".");
    }

    private static boolean digits(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }

    public static String date(String value) {
        value = text(value, "Date");
        if (value.length() != 10 || value.charAt(4) != '-' || value.charAt(7) != '-') {
            throw new IllegalArgumentException("Use YYYY-MM-DD for the date.");
        }
        String yearPart = value.substring(0, 4);
        String monthPart = value.substring(5, 7);
        String dayPart = value.substring(8, 10);
        if (!digits(yearPart) || !digits(monthPart) || !digits(dayPart)) {
            throw new IllegalArgumentException("The date must contain numbers.");
        }
        int year = Integer.parseInt(yearPart);
        int month = Integer.parseInt(monthPart);
        int day = Integer.parseInt(dayPart);
        int[] days = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        if (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0)) {
            days[1] = 29;
        }
        if (year < 1 || month < 1 || month > 12 || day < 1 || day > days[month - 1]) {
            throw new IllegalArgumentException("Enter a real calendar date.");
        }
        return value;
    }

    public static String time(String value) {
        value = text(value, "Time");
        if (value.length() != 5 || value.charAt(2) != ':'
                || !digits(value.substring(0, 2)) || !digits(value.substring(3, 5))) {
            throw new IllegalArgumentException("Use HH:MM in 24-hour time.");
        }
        int hour = Integer.parseInt(value.substring(0, 2));
        int minute = Integer.parseInt(value.substring(3, 5));
        if (hour > 23 || minute > 59) {
            throw new IllegalArgumentException("Time must be between 00:00 and 23:59.");
        }
        return value;
    }
}
