import java.util.ArrayList;
import java.util.Calendar;

public class Dashboard {
    public static String getText(Organizer organizer, boolean priorityFirst) {
        Calendar now = Calendar.getInstance();
        String today = String.format("%04d-%02d-%02d", now.get(Calendar.YEAR),
                now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH));
        String time = String.format("%02d:%02d", now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE));
        ArrayList<Activity> open = organizer.getSortedActivities(true, priorityFirst);
        String result = "Today: " + today + " " + time + "\n"
                + "Courses: " + organizer.getCourses().size() + "    Open: " + open.size()
                + "    Completed: " + organizer.getCompletedCount() + "\n\n";
        if (priorityFirst) {
            result += "Open activities: High to Low, then date and time\n\n";
        } else {
            result += "Open activities: earliest date and time, then priority\n\n";
        }
        if (open.isEmpty()) { return result + "No open activities.\n"; }
        for (Activity activity : open) {
            if (activity.getDate().compareTo(today) < 0
                    || (activity.getDate().equals(today) && activity.getTime().compareTo(time) < 0)) {
                result += "OVERDUE - ";
            } else if (activity.getDate().equals(today)) {
                result += "TODAY - ";
            }
            result += activity.toString() + "\n\n";
        }
        return result;
    }
}
