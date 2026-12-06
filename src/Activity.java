public abstract class Activity {
    private String title;
    private String date;
    private String time;
    private String endTime = "";

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String value) {
        if (InputCheck.clean(value).length() > 0) {
            value = InputCheck.time(value);
            if (value.compareTo(time) <= 0) {
                throw new IllegalArgumentException("End time must be after start time.");
            }
        }
        endTime = InputCheck.clean(value);
    }
    private String priority;
    private Course course;
    private boolean completed;

    public Activity(String title, String date, String time, String priority, Course course) {
        this.title = InputCheck.text(title, "Title");
        this.date = InputCheck.date(date);
        this.time = InputCheck.time(time);
        this.priority = InputCheck.choice(priority,
                new String[]{"High", "Medium", "Low"}, "priority");
        this.course = course;
        completed = false;
    }

    public String getTitle() {
        return title;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getPriority() {
        return priority;
    }

    public Course getCourse() {
        return course;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public int getPriorityNumber() {
        if (priority.equals("High")) {
            return 1;
        }
        if (priority.equals("Medium")) {
            return 2;
        }
        return 3;
    }

    // Subclasses provide their own type and extra information.
    public abstract String getType();
    public abstract String getDetails();

    // Most activities save the same detail shown on the dashboard.
    public String getFileDetail() {
        return getDetails();
    }

    @Override
    public String toString() {
        String status = "[Open] ";
        if (completed) {
            status = "[Done] ";
        }
        String courseName = "No course";
        if (course != null) {
            courseName = course.getName();
        }
        return status + date + " " + time + " | " + priority + " | " + getType()
                + " | " + title + " | " + courseName + " | " + getDetails();
    }
}
