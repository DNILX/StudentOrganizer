public class Course {
    private String name;
    private String instructor;

    private Meeting meeting;

    public Meeting getMeeting() {
        return meeting;
    }

    public void setMeeting(Meeting meeting) {
        this.meeting = meeting;
    }

    public Course(String name, String instructor) {
        update(name, instructor);
    }

    public void update(String name, String instructor) {
        // Check everything before changing the object.
        String checkedName = InputCheck.text(name, "Course name");
        String checkedInstructor = InputCheck.text(instructor, "Instructor");
        this.name = checkedName;
        this.instructor = checkedInstructor;
    }

    public String getName() {
        return name;
    }

    public String getInstructor() {
        return instructor;
    }

    @Override
    public String toString() {
        return name;
    }
}
