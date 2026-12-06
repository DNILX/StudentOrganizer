// One button in the week refers to either a recurring course or a dated activity.
public class CalendarEntry {
    private int day;
    private String time;
    private Course course;
    private Activity activity;

    public CalendarEntry(int day, Course course) {
        this.day = day;
        this.course = course;
        time = course.getMeeting().getStart();
    }

    public CalendarEntry(int day, Activity activity) {
        this.day = day;
        this.activity = activity;
        time = activity.getTime();
    }

    public int getDay() {
        return day;
    }

    public String getTime() {
        return time;
    }

    public Course getCourse() {
        return course;
    }

    public Activity getActivity() {
        return activity;
    }

    public String getLabel() {
        if (course != null) {
            String name = course.getName();
            if (name.length() > 15) {
                return name.substring(0, 14) + "…";
            }
            return name;
        }
        String title = activity.getTitle();
        if (activity.isCompleted()) {
            title = "✓ " + title;
        }
        if (title.length() > 15) {
            title = title.substring(0, 14) + "…";
        }
        return title;
    }

    public String getHours() {
        if (course != null) {
            return time + "–" + course.getMeeting().getEnd();
        }
        String times = time;
        if (activity.getEndTime().length() > 0) {
            times += "–" + activity.getEndTime();
        } else if (activity instanceof StudySession) {
            times += " · " + ((StudySession) activity).getDurationMinutes() + " min";
        }
        return times;
    }
}
