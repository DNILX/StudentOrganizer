import java.util.ArrayList;

public class Organizer {
    private ArrayList<Course> courses;
    private ArrayList<Activity> activities;

    public Organizer() {
        courses = new ArrayList<Course>();
        activities = new ArrayList<Activity>();
    }

    // Return copies so other classes cannot directly add or remove list elements.
    public ArrayList<Course> getCourses() {
        return new ArrayList<Course>(courses);
    }

    public ArrayList<Activity> getActivities() {
        return new ArrayList<Activity>(activities);
    }

    public Course findCourse(String name) {
        for (Course course : courses) {
            if (course.getName().equalsIgnoreCase(name)) {
                return course;
            }
        }
        return null;
    }

    public void addCourse(String name, String instructor) {
        name = InputCheck.text(name, "Course name");
        if (findCourse(name) != null) {
            throw new IllegalArgumentException("That course name already exists.");
        }
        courses.add(new Course(name, instructor));
    }

    public void updateCourse(Course course, String name, String instructor) {
        if (!courses.contains(course)) {
            throw new IllegalArgumentException("Select a course first.");
        }
        name = InputCheck.text(name, "Course name");
        Course match = findCourse(name);
        if (match != null && match != course) {
            throw new IllegalArgumentException("That course name already exists.");
        }
        // Activities refer to this same Course, so they show the updated information.
        course.update(name, instructor);
    }

    public void deleteCourse(Course course) {
        if (!courses.contains(course)) {
            throw new IllegalArgumentException("Select a course first.");
        }
        for (Activity activity : activities) {
            if (activity.getCourse() == course) {
                throw new IllegalArgumentException("Remove or reassign this course's activities first.");
            }
        }
        courses.remove(course);
    }

    private void checkCourse(Activity activity) {
        if (activity.getCourse() != null && !courses.contains(activity.getCourse())) {
            throw new IllegalArgumentException("Choose a course in this organizer.");
        }
    }

    public void addActivity(Activity activity) {
        checkCourse(activity);
        activities.add(activity);
    }

    public void updateActivity(Activity oldActivity, Activity newActivity) {
        int index = activities.indexOf(oldActivity);
        if (index < 0) {
            throw new IllegalArgumentException("Select an activity first.");
        }
        checkCourse(newActivity);
        newActivity.setCompleted(oldActivity.isCompleted());
        activities.set(index, newActivity);
    }

    public void deleteActivity(Activity activity) {
        if (!activities.remove(activity)) {
            throw new IllegalArgumentException("Select an activity first.");
        }
    }

    public int getCompletedCount() {
        int count = 0;
        for (Activity activity : activities) {
            if (activity.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    public ArrayList<Activity> getSortedActivities(boolean openOnly, boolean priorityFirst) {
        ArrayList<Activity> sorted = new ArrayList<Activity>();
        for (Activity activity : activities) {
            if (!openOnly || !activity.isCompleted()) {
                sorted.add(activity);
            }
        }
        // Select the next activity for each position in the dashboard list.
        for (int i = 0; i < sorted.size() - 1; i++) {
            int first = i;
            for (int j = i + 1; j < sorted.size(); j++) {
                if (compare(sorted.get(j), sorted.get(first), priorityFirst) < 0) {
                    first = j;
                }
            }
            Activity temp = sorted.get(i);
            sorted.set(i, sorted.get(first));
            sorted.set(first, temp);
        }
        return sorted;
    }

    private int compare(Activity a, Activity b, boolean priorityFirst) {
        int priorityResult = a.getPriorityNumber() - b.getPriorityNumber();
        if (priorityFirst && priorityResult != 0) {
            return priorityResult;
        }
        int dateResult = a.getDate().compareTo(b.getDate());
        if (dateResult != 0) {
            return dateResult;
        }
        int timeResult = a.getTime().compareTo(b.getTime());
        if (timeResult != 0) {
            return timeResult;
        }
        return priorityResult;
    }
}
