public class Exam extends Activity {
    private String examType;

    public Exam(String title, String date, String time, String priority,
                Course course, String examType) {
        super(title, date, time, priority, course);
        if (course == null) {
            throw new IllegalArgumentException("An exam needs a course.");
        }
        this.examType = InputCheck.choice(examType,
                new String[]{"Quiz", "Midterm", "Final"}, "exam type");
    }

    @Override
    public String getType() {
        return "Exam";
    }

    @Override
    public String getDetails() {
        return examType;
    }
}
