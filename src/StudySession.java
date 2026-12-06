public class StudySession extends Activity {
    // Old organizer files can contain a duration. Keep it when saving them again.
    private String savedDuration = "";

    public StudySession(String title, String date, String time, String priority,
                        Course course) {
        super(title, date, time, priority, course);
        if (course == null) {
            throw new IllegalArgumentException("A study session needs a course.");
        }
    }

    public void keepSavedDuration(String value) {
        savedDuration = value;
    }

    @Override
    public String getFileDetail() {
        return savedDuration;
    }

    @Override
    public String getType() {
        return "Study session";
    }

    @Override
    public String getDetails() {
        return "";
    }
}
