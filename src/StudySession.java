public class StudySession extends Activity {
    private int durationMinutes;

    public StudySession(String title, String date, String time, String priority,
                        Course course, int durationMinutes) {
        super(title, date, time, priority, course);
        if (course == null) {
            throw new IllegalArgumentException("A study session needs a course.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Study duration must be a positive whole number.");
        }
        this.durationMinutes = durationMinutes;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    // The file stores just the number so it can be read back as an int.
    @Override
    public String getFileDetail() {
        return Integer.toString(durationMinutes);
    }

    @Override
    public String getType() {
        return "Study session";
    }

    @Override
    public String getDetails() {
        return durationMinutes + " minutes";
    }
}
