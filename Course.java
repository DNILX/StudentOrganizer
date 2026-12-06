public class Course {
    private String code;
    private String name;
    private String instructor;

    public Course(String code, String name, String instructor) {
        update(code, name, instructor);
    }

    public void update(String code, String name, String instructor) {
        // Check everything before changing the object.
        String checkedCode = InputCheck.text(code, "Course code");
        String checkedName = InputCheck.text(name, "Course name");
        String checkedInstructor = InputCheck.text(instructor, "Instructor");
        this.code = checkedCode;
        this.name = checkedName;
        this.instructor = checkedInstructor;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getInstructor() { return instructor; }

    @Override
    public String toString() {
        return code + " - " + name + " (" + instructor + ")";
    }
}
