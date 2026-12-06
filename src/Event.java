public class Event extends Activity {
    private String eventType;

    public Event(String title, String date, String time, String priority,
                 Course course, String eventType) {
        super(title, date, time, priority, course);
        this.eventType = InputCheck.text(eventType, "Event category");
    }

    @Override
    public String getType() {
        return "Event";
    }

    @Override
    public String getDetails() {
        return eventType;
    }
}
