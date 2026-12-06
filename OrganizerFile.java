import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class OrganizerFile {
    public static void save(Organizer organizer, File file) throws IOException {
        PrintWriter output = new PrintWriter(file, "UTF-8");
        try {
            output.println("STUDENT_ORGANIZER_1");
            output.println(organizer.getCourses().size());
            for (Course course : organizer.getCourses()) {
                output.println(course.getCode());
                output.println(course.getName());
                output.println(course.getInstructor());
            }
            output.println(organizer.getActivities().size());
            for (Activity activity : organizer.getActivities()) {
                output.println(activity.getType());
                output.println(activity.getTitle());
                output.println(activity.getDate());
                output.println(activity.getTime());
                output.println(activity.getPriority());
                if (activity.getCourse() == null) { output.println(""); }
                else { output.println(activity.getCourse().getCode()); }
                output.println(activity.isCompleted());
                if (activity instanceof StudySession) {
                    output.println(((StudySession) activity).getDurationMinutes());
                } else {
                    output.println(activity.getDetails());
                }
            }
            if (output.checkError()) { throw new IOException("The data could not be fully written."); }
        } finally {
            output.close();
        }
    }

    public static Organizer load(File file) throws IOException {
        Scanner input = new Scanner(file, "UTF-8");
        try {
            if (!input.nextLine().equals("STUDENT_ORGANIZER_1")) {
                throw new IllegalArgumentException("Unrecognized file format.");
            }
            // Build a separate organizer. A bad file does not erase current data.
            Organizer loaded = new Organizer();
            int courseCount = readCount(input);
            for (int i = 0; i < courseCount; i++) {
                loaded.addCourse(input.nextLine(), input.nextLine(), input.nextLine());
            }
            int activityCount = readCount(input);
            for (int i = 0; i < activityCount; i++) {
                String type = input.nextLine();
                String title = input.nextLine();
                String date = input.nextLine();
                String time = input.nextLine();
                String priority = input.nextLine();
                String code = input.nextLine();
                Course course = loaded.findCourse(code);
                if (!code.isEmpty() && course == null) {
                    throw new IllegalArgumentException("An activity has an unknown course.");
                }
                String completed = input.nextLine();
                if (!completed.equals("true") && !completed.equals("false")) {
                    throw new IllegalArgumentException("Invalid completion status.");
                }
                String details = input.nextLine();
                Activity activity;
                if (type.equals("Exam")) {
                    activity = new Exam(title, date, time, priority, course, details);
                } else if (type.equals("Event")) {
                    activity = new Event(title, date, time, priority, course, details);
                } else if (type.equals("Study session")) {
                    activity = new StudySession(title, date, time, priority,
                            course, Integer.parseInt(details));
                } else {
                    throw new IllegalArgumentException("Unknown activity type.");
                }
                activity.setCompleted(completed.equals("true"));
                loaded.addActivity(activity);
            }
            if (input.hasNextLine()) { throw new IllegalArgumentException("Unexpected extra data."); }
            if (input.ioException() != null) { throw input.ioException(); }
            return loaded;
        } catch (RuntimeException exception) {
            throw new IOException("Invalid organizer file: " + exception.getMessage(), exception);
        } finally {
            input.close();
        }
    }

    private static int readCount(Scanner input) {
        int count = Integer.parseInt(input.nextLine());
        if (count < 0 || count > 100000) {
            throw new IllegalArgumentException("Invalid record count.");
        }
        return count;
    }
}
