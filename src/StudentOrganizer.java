import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class StudentOrganizer extends Application {
    private static final int PAGE_SIZE = 5;
    private Organizer organizer = new Organizer();
    private Week week = new Week("2026-12-06");
    private GridPane calendar = new GridPane();
    private int page;
    private Label status = new Label("Enter a date to show its week.");
    private TextField weekDate = field("2026-12-06", 9);
    private TextField filename = field("organizer.txt", 14);

    private ComboBox<String> kind = new ComboBox<String>();
    private GridPane form = grid();
    private GridPane courses = grid();
    private GridPane activities = grid();
    private TextField courseName = field("", 15);
    private TextField instructor = field("", 10);
    private MenuButton days = new MenuButton("Choose days");
    private CheckMenuItem[] dayItems = new CheckMenuItem[7];
    private ComboBox<String> activityDay = new ComboBox<String>();
    private TextField classStart = field("", 5);
    private TextField classEnd = field("", 5);
    private Course selectedCourse;

    private TextField title = field("", 15);
    private TextField start = field("", 5);
    private TextField end = field("", 5);
    private TextField priority = field("Medium", 7);
    private TextField category = field("Academic", 10);
    private ComboBox<Course> linkedCourse = new ComboBox<Course>();
    private Activity selectedActivity;
    private Image[] markers = new Image[4];
    private boolean changed;
    private String confirmAction = "";

    private TextField field(String value, int columns) {
        TextField input = new TextField();
        input.setPrefColumnCount(columns);
        input.setText(value);
        return input;
    }

    private Button button(final String name) {
        Button button = new Button(name);
        button.setOnAction(new EventHandler<ActionEvent>() {
            public void handle(ActionEvent event) {
                try {
                    act(name);
                } catch (IllegalArgumentException error) {
                    status.setText(error.getMessage());
                } catch (IOException error) {
                    status.setText("File error: " + error.getMessage());
                }
            }
        });
        return button;
    }

    private GridPane grid() {
        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(4);
        return grid;
    }

    private void addField(GridPane grid, int col, int row, String label, TextField input) {
        grid.add(new Label(label), col, row);
        grid.add(input, col, row + 1);
    }

    public void start(Stage window) {
        String[] names = {"course", "event", "exam", "study"};
        for (int i = 0; i < names.length; i++) {
            markers[i] = new Image("file:icons/" + names[i] + ".png");
        }
        GridPane root = grid();
        root.setPadding(new Insets(12, 12, 12, 12));
        GridPane top = grid();
        top.add(new Label("Week of"), 0, 0);
        top.add(weekDate, 1, 0);
        top.add(button("Show week"), 2, 0);
        top.add(button("Previous week"), 3, 0);
        top.add(button("Next week"), 4, 0);
        top.add(new Label("File"), 5, 0);
        top.add(filename, 6, 0);
        top.add(button("Load"), 7, 0);
        top.add(button("Save"), 8, 0);
        root.add(top, 0, 0);
        root.add(calendar, 0, 1);
        GridPane pages = grid();
        pages.add(button("Earlier times"), 0, 0);
        pages.add(button("Later times"), 1, 0);
        root.add(pages, 0, 2);
        GridPane choose = grid();
        choose.add(new Label("What do you want to add?"), 0, 0);
        kind.getItems().addAll("Course", "Event", "Exam", "Study session");
        kind.setPromptText("Choose a type");
        choose.add(kind, 1, 0);
        root.add(choose, 0, 3);
        root.add(form, 0, 4);
        root.add(status, 0, 5);
        addField(courses, 0, 0, "Course name", courseName);
        addField(courses, 1, 0, "Instructor", instructor);
        courses.add(new Label("Meeting days"), 2, 0);
        courses.add(days, 2, 1);
        for (int i = 0; i < 7; i++) {
            dayItems[i] = new CheckMenuItem(Meeting.DAYS[i]);
            dayItems[i].setOnAction(new EventHandler<ActionEvent>() {
                public void handle(ActionEvent event) {
                    updateDayLabel();
                }
            });
            days.getItems().add(dayItems[i]);
        }
        addField(courses, 3, 0, "Start (HH:MM)", classStart);
        addField(courses, 4, 0, "End (HH:MM)", classEnd);
        String[] courseActions = {"Add course", "Find by name", "Update course", "Delete course"};
        for (int i = 0; i < courseActions.length; i++) {
            courses.add(button(courseActions[i]), i, 2);
        }
        addField(activities, 0, 0, "Name", title);
        activities.add(new Label("Day of shown week"), 1, 0);
        activityDay.getItems().addAll(Meeting.DAYS);
        activityDay.setPromptText("Choose a day");
        activities.add(activityDay, 1, 1);
        addField(activities, 2, 0, "Start", start);
        addField(activities, 3, 0, "End (optional)", end);
        addField(activities, 0, 2, "Priority", priority);
        addField(activities, 1, 2, "Category / study minutes", category);
        activities.add(new Label("Course name"), 2, 2);
        linkedCourse.setPromptText("Choose a course");
        activities.add(linkedCourse, 2, 3);
        activities.add(button("No course"), 3, 3);
        String[] activityActions = {"Add activity", "Update activity", "Complete / reopen", "Delete activity"};
        for (int i = 0; i < activityActions.length; i++) {
            activities.add(button(activityActions[i]), i, 4);
        }
        kind.setOnAction(new EventHandler<ActionEvent>() {
            public void handle(ActionEvent event) {
                showForm();
            }
        });
        try {
            organizer = OrganizerFile.load(filename.getText());
            status.setText("Loaded " + filename.getText());
        } catch (FileNotFoundException missing) {
            status.setText("Add a course or load sample-data.txt.");
        } catch (IOException error) {
            status.setText(error.getMessage());
        }
        draw();
        window.setScene(new Scene(root, 1090, 730));
        window.setTitle("Student Organizer");
        window.show();
    }

    private void showForm() {
        form.getChildren().clear();
        selectedCourse = null;
        selectedActivity = null;
        confirmAction = "";
        String choice = kind.getValue();
        if ("Course".equals(choice)) {
            form.add(courses, 0, 0);
        } else if (choice != null) {
            form.add(activities, 0, 0);
            boolean study = choice.equals("Study session");
            end.setDisable(study);
            if (study) {
                end.setText("");
                category.setText("60");
            } else if (choice.equals("Exam")) {
                category.setText("Quiz");
            } else {
                category.setText("Academic");
            }
        }
    }

    private void updateDayLabel() {
        String text = "";
        for (CheckMenuItem day : dayItems) {
            if (day.isSelected()) {
                text += day.getText() + " ";
            }
        }
        if (text.length() == 0) {
            text = "Choose days";
        }
        days.setText(text);
    }

    private void selectCourse(Course course) {
        kind.setValue("Course");
        selectedCourse = course;
        courseName.setText(course.getName());
        instructor.setText(course.getInstructor());
        classStart.setText("");
        classEnd.setText("");
        Meeting meeting = course.getMeeting();
        if (meeting != null) {
            classStart.setText(meeting.getStart());
            classEnd.setText(meeting.getEnd());
        }
        for (int i = 0; i < 7; i++) {
            dayItems[i].setSelected(meeting != null && meeting.meetsOn(i));
        }
        updateDayLabel();
        status.setText("Selected course: " + course.getName());
    }

    private void selectActivity(Activity activity) {
        kind.setValue(activity.getType());
        selectedActivity = activity;
        title.setText(activity.getTitle());
        for (int i = 0; i < 7; i++) {
            if (week.getDate(i).equals(activity.getDate())) {
                activityDay.setValue(Meeting.DAYS[i]);
            }
        }
        start.setText(activity.getTime());
        end.setText(activity.getEndTime());
        priority.setText(activity.getPriority());
        category.setText(activity.getFileDetail());
        linkedCourse.setValue(activity.getCourse());
        status.setText(activity.toString());
    }

    private GridPane entryCell(final CalendarEntry entry) {
        int color = 0;
        if (entry.getActivity() instanceof Event) {
            color = 1;
        } else if (entry.getActivity() instanceof Exam) {
            color = 2;
        } else if (entry.getActivity() instanceof StudySession) {
            color = 3;
        }
        GridPane cell = grid();
        cell.add(new ImageView(markers[color]), 0, 0);
        Button block = new Button(entry.getLabel());
        block.setOnAction(new EventHandler<ActionEvent>() {
            public void handle(ActionEvent event) {
                confirmAction = "";
                if (entry.getCourse() != null) {
                    selectCourse(entry.getCourse());
                } else {
                    selectActivity(entry.getActivity());
                }
            }
        });
        cell.add(block, 1, 0);
        cell.add(new Label(entry.getHours()), 1, 1);
        if (entry.getActivity() != null) {
            cell.add(new Label(entry.getActivity().getPriority() + " priority"), 1, 2);
        }
        return cell;
    }

    // Place matching start times on the same row. A simultaneous second item
    // on the same day gets an extra row so both buttons remain accessible.
    private void draw() {
        Course link = linkedCourse.getValue();
        linkedCourse.getItems().setAll(organizer.getCourses());
        if (linkedCourse.getItems().contains(link)) {
            linkedCourse.setValue(link);
        } else {
            linkedCourse.setValue(null);
        }
        ArrayList<CalendarEntry> entries = new ArrayList<CalendarEntry>();
        ArrayList<String> times = new ArrayList<String>();
        for (int d = 0; d < 7; d++) {
            for (Course course : organizer.getCourses()) {
                if (course.getMeeting() != null && course.getMeeting().meetsOn(d)) {
                    entries.add(new CalendarEntry(d, course));
                }
            }
            for (Activity activity : organizer.getSortedActivities(false, false)) {
                if (week.getDate(d).equals(activity.getDate())) {
                    entries.add(new CalendarEntry(d, activity));
                }
            }
        }
        for (CalendarEntry entry : entries) {
            String time = entry.getTime();
            int i = 0;
            while (i < times.size() && times.get(i).compareTo(time) < 0) {
                i++;
            }
            if (i == times.size() || !times.get(i).equals(time)) {
                times.add(i, time);
            }
        }
        ArrayList<CalendarEntry[]> rows = new ArrayList<CalendarEntry[]>();
        for (String time : times) {
            int first = rows.size();
            for (CalendarEntry entry : entries) {
                if (time.equals(entry.getTime())) {
                    int r = first;
                    while (r < rows.size() && rows.get(r)[entry.getDay()] != null) {
                        r++;
                    }
                    if (r == rows.size()) {
                        rows.add(new CalendarEntry[7]);
                    }
                    rows.get(r)[entry.getDay()] = entry;
                }
            }
        }
        page = Math.max(0, Math.min(page, (rows.size() - 1) / PAGE_SIZE));
        weekDate.setText(week.getDate(0));
        calendar.getChildren().clear();
        calendar.setHgap(8);
        calendar.setVgap(3);
        for (int d = 0; d < 7; d++) {
            calendar.add(new Label(Meeting.DAYS[d] + "   " + week.getDate(d)), d, 0);
        }
        for (int i = 0; i < PAGE_SIZE; i++) {
            int r = page * PAGE_SIZE + i;
            for (int d = 0; d < 7; d++) {
                if (r < rows.size() && rows.get(r)[d] != null) {
                    calendar.add(entryCell(rows.get(r)[d]), d, i + 1);
                } else {
                    calendar.add(new Label("\n"), d, i + 1);
                }
            }
        }
        if (rows.size() == 0) {
            calendar.add(new Label("No entries this week."), 0, PAGE_SIZE + 1);
        }
    }

    private Meeting readMeeting() {
        String flags = "";
        for (CheckMenuItem day : dayItems) {
            if (day.isSelected()) {
                flags += "1";
            } else {
                flags += "0";
            }
        }
        return new Meeting(flags, classStart.getText(), classEnd.getText());
    }

    private Activity readActivity() {
        Course course = linkedCourse.getValue();
        String name = title.getText();
        int weekday = activityDay.getSelectionModel().getSelectedIndex();
        if (weekday < 0) {
            throw new IllegalArgumentException("Choose a day for this activity.");
        }
        String day = week.getDate(weekday);
        String time = start.getText();
        String rank = InputCheck.choice(priority.getText(), new String[]{"High", "Medium", "Low"}, "priority");
        String type = kind.getValue();
        Activity activity;
        if ("Event".equalsIgnoreCase(type)) {
            activity = new Event(name, day, time, rank, course, category.getText());
        } else if ("Exam".equalsIgnoreCase(type)) {
            activity = new Exam(name, day, time, rank, course, category.getText());
        } else if ("Study session".equalsIgnoreCase(type)) {
            if (InputCheck.clean(end.getText()).length() > 0) {
                throw new IllegalArgumentException("For a study session, leave End empty and enter its duration in minutes.");
            }
            try {
                return new StudySession(name, day, time, rank, course,
                        Integer.parseInt(InputCheck.clean(category.getText())));
            } catch (NumberFormatException error) {
                throw new IllegalArgumentException("Enter study minutes in the category field.");
            }
        } else {
            throw new IllegalArgumentException("Use Event, Exam or Study session for the type.");
        }
        activity.setEndTime(end.getText());
        return activity;
    }

    private boolean confirmed(String action) {
        if (!action.equals(confirmAction)) {
            confirmAction = action;
            status.setText("Click " + action + " again to confirm.");
            return false;
        }
        confirmAction = "";
        return true;
    }

    private void act(String action) throws IOException {
        if (!action.equals(confirmAction)) {
            confirmAction = "";
        }
        if (action.equals("No course")) {
            linkedCourse.setValue(null);
            return;
        }
        if (action.equals("Show week")) {
            week.show(weekDate.getText());
            page = 0;
        } else if (action.equals("Previous week")) {
            week.previous();
            page = 0;
        } else if (action.equals("Next week")) {
            week.next();
            page = 0;
        } else if (action.equals("Earlier times")) {
            page--;
        } else if (action.equals("Later times")) {
            page++;
        } else if (action.equals("Load")) {
            if (changed && !confirmed(action)) {
                return;
            }
            organizer = OrganizerFile.load(InputCheck.text(filename.getText(), "Filename"));
            selectedCourse = null;
            selectedActivity = null;
            changed = false;
            page = 0;
            status.setText("Loaded " + filename.getText());
        } else if (action.equals("Save")) {
            OrganizerFile.save(organizer, InputCheck.text(filename.getText(), "Filename"));
            changed = false;
            status.setText("Saved " + filename.getText());
        } else if (action.equals("Find by name")) {
            Course course = organizer.findCourse(InputCheck.clean(courseName.getText()));
            if (course == null) {
                throw new IllegalArgumentException("Course name was not found.");
            }
            selectCourse(course);
        } else {
            edit(action);
            return;
        }
        draw();
    }

    private void edit(String action) {
        if (action.equals("Add course") || action.equals("Update course")) {
            Meeting meeting = readMeeting();
            if (action.equals("Add course")) {
                organizer.addCourse(courseName.getText(), instructor.getText());
                selectedCourse = organizer.findCourse(InputCheck.clean(courseName.getText()));
            } else {
                organizer.updateCourse(selectedCourse, courseName.getText(), instructor.getText());
            }
            selectedCourse.setMeeting(meeting);
        } else if (action.equals("Delete course")) {
            if (!confirmed(action)) {
                return;
            }
            organizer.deleteCourse(selectedCourse);
            selectedCourse = null;
        } else if (action.equals("Add activity") || action.equals("Update activity")) {
            Activity activity = readActivity();
            Week target = new Week(activity.getDate());
            if (action.equals("Add activity")) {
                organizer.addActivity(activity);
            } else {
                organizer.updateActivity(selectedActivity, activity);
            }
            selectedActivity = activity;
            week = target;
            page = 0;
        } else if (action.equals("Complete / reopen")) {
            if (selectedActivity == null) {
                throw new IllegalArgumentException("Click an activity on the calendar first.");
            }
            selectedActivity.setCompleted(!selectedActivity.isCompleted());
        } else if (action.equals("Delete activity")) {
            if (!confirmed(action)) {
                return;
            }
            organizer.deleteActivity(selectedActivity);
            selectedActivity = null;
        }
        changed = true;
        status.setText("Updated. Click Save to keep your changes.");
        draw();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
