import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class OrganizerFile {
    public static void save(Organizer organizer, String filename) throws IOException {
        PrintWriter output = new PrintWriter(new FileOutputStream(filename));
        try {
            output.println("STUDENT_ORGANIZER_4");
            output.println(organizer.getCourses().size());
            for (Course course : organizer.getCourses()) {
                output.println(course.getName());
                output.println(course.getInstructor());
                Meeting meeting = course.getMeeting();
                if (meeting == null) {
                    output.println("");
                } else {
                    output.println(meeting.getDays());
                    output.println(meeting.getStart());
                    output.println(meeting.getEnd());
                }
            }
            output.println(organizer.getActivities().size());
            for (Activity activity : organizer.getActivities()) {
                output.println(activity.getType());
                output.println(activity.getTitle());
                output.println(activity.getDate());
                output.println(activity.getTime());
                output.println(activity.getPriority());
                if (activity.getCourse() == null) {
                    output.println("");
                } else {
                    output.println(activity.getCourse().getName());
                }
                output.println(activity.isCompleted());
                output.println(activity.getFileDetail());
                output.println(activity.getEndTime());
            }

        } finally {
            output.close();
        }
        // Reopen the file to check that all records can be read back.
        Organizer saved = load(filename);
        if (saved.getCourses().size() != organizer.getCourses().size()
                || saved.getActivities().size() != organizer.getActivities().size()) {
            throw new IOException("Some organizer records could not be saved.");
        }
    }

    public static Organizer load(String filename) throws IOException {
        Scanner input = new Scanner(new FileInputStream(filename));
        try {
            String version = input.nextLine();
            boolean namesOnly = version.equals("STUDENT_ORGANIZER_3") || version.equals("STUDENT_ORGANIZER_4");
            boolean hasSchedule = namesOnly || version.equals("STUDENT_ORGANIZER_2");
            if (!hasSchedule && !version.equals("STUDENT_ORGANIZER_1")) {
                throw new IllegalArgumentException("Unrecognized file format.");
            }
            // Build a separate organizer. A bad file does not erase current data.
            Organizer loaded = new Organizer();
            int courseCount = readCount(input);
            String[] oldCodes = new String[courseCount];
            Course[] courses = new Course[courseCount];
            for (int i = 0; i < courseCount; i++) {
                if (!namesOnly) {
                    oldCodes[i] = input.nextLine();
                }
                String name = input.nextLine();
                String originalName = name;
                int number = 2;
                while (!namesOnly && loaded.findCourse(name) != null) {
                    name = originalName + " (" + number + ")";
                    number++;
                }
                loaded.addCourse(name, input.nextLine());
                courses[i] = loaded.findCourse(name);
                if (hasSchedule) {
                    String days = input.nextLine();
                    if (days.length() > 0) {
                        courses[i].setMeeting(new Meeting(days, input.nextLine(), input.nextLine()));
                    }
                }
            }
            int activityCount = readCount(input);
            for (int i = 0; i < activityCount; i++) {
                String type = input.nextLine();
                String title = input.nextLine();
                String date = input.nextLine();
                String time = input.nextLine();
                String priority = input.nextLine();
                String reference = input.nextLine();
                Course course = null;
                if (namesOnly) {
                    course = loaded.findCourse(reference);
                } else {
                    for (int j = 0; j < oldCodes.length; j++) {
                        if (oldCodes[j].equalsIgnoreCase(reference)) {
                            course = courses[j];
                        }
                    }
                }
                if (reference.length() > 0 && course == null) {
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
                    StudySession study = new StudySession(title, date, time, priority, course);
                    study.keepSavedDuration(details);
                    activity = study;
                } else {
                    throw new IllegalArgumentException("Unknown activity type.");
                }
                if (hasSchedule) {
                    activity.setEndTime(input.nextLine());
                }
                activity.setCompleted(completed.equals("true"));
                loaded.addActivity(activity);
            }
            if (input.hasNextLine()) {
                throw new IllegalArgumentException("Unexpected extra data.");
            }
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
