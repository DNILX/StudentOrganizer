import java.io.File;
import java.io.IOException;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class StudentOrganizer extends Application implements EventHandler<ActionEvent> {
    private Organizer organizer = new Organizer();
    private Stage window;
    private File dataFile = new File("organizer.txt");
    private boolean changed = false;
    private boolean priorityFirst = false;
    private Label status = new Label("Add courses first, then add activities. Save to keep your changes.");

    private TextArea dashboard = new TextArea();
    private ListView<Course> courseList = new ListView<Course>();
    private TextField codeField = new TextField();
    private TextField nameField = new TextField();
    private TextField instructorField = new TextField();
    private ListView<Activity> activityList = new ListView<Activity>();
    private TextField titleField = new TextField();
    private TextField dateField = new TextField();
    private TextField timeField = new TextField();
    private TextField durationField = new TextField("60");
    private ComboBox<String> typeBox = new ComboBox<String>();
    private ComboBox<String> detailBox = new ComboBox<String>();
    private ComboBox<String> priorityBox = new ComboBox<String>();
    private ComboBox<Course> courseBox = new ComboBox<Course>();

    private Button addCourse = new Button("Add course");
    private Button editCourse = new Button("Update selected");
    private Button loadCourse = new Button("Copy selected to form");
    private Button deleteCourse = new Button("Delete selected");
    private Button clearCourse = new Button("Clear form");
    private Button addActivity = new Button("Add activity");
    private Button editActivity = new Button("Update selected");
    private Button loadActivity = new Button("Copy selected to form");
    private Button deleteActivity = new Button("Delete selected");
    private Button completeActivity = new Button("Complete / reopen");
    private Button clearActivity = new Button("Clear form");
    private Button clearActivityCourse = new Button("No course");
    private Button save = new Button("Save");
    private Button saveAs = new Button("Save as...");
    private Button load = new Button("Load...");
    private Button byDate = new Button("Sort by date");
    private Button byPriority = new Button("Sort by priority");
    private Button refresh = new Button("Refresh dashboard");

    @Override
    public void start(Stage stage) {
        window = stage;
        GridPane root = grid();
        GridPane fileButtons = grid();
        fileButtons.add(save, 0, 0);
        fileButtons.add(saveAs, 1, 0);
        fileButtons.add(load, 2, 0);
        fileButtons.add(new Label("Data is saved only when you choose Save."), 3, 0);
        root.add(fileButtons, 0, 0);

        TabPane tabs = new TabPane();
        tabs.getTabs().add(tab("Dashboard", dashboardPane()));
        tabs.getTabs().add(tab("Courses", coursePane()));
        tabs.getTabs().add(tab("Activities", activityPane()));
        tabs.setPrefSize(1060, 650);
        root.add(tabs, 0, 1);
        root.add(status, 0, 2);
        registerButtons();
        typeBox.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) { updateDetailChoices(); }
        });
        typeBox.setValue("Exam");
        priorityBox.setValue("Medium");
        refreshViews();

        window.setOnCloseRequest(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent event) {
                if (changed) {
                    Alert question = new Alert(Alert.AlertType.CONFIRMATION,
                            "Save your changes before closing?",
                            ButtonType.YES, ButtonType.NO, ButtonType.CANCEL);
                    ButtonType answer = question.showAndWait().orElse(ButtonType.CANCEL);
                    if (answer == ButtonType.CANCEL || (answer == ButtonType.YES && !saveData(dataFile))) {
                        event.consume();
                    }
                }
            }
        });
        window.setTitle("Student Organizer");
        window.setScene(new Scene(root));
        window.setResizable(false);
        window.show();
        // Offer automatic loading only for the default data file.
        if (dataFile.exists()) {
            try {
                organizer = OrganizerFile.load(dataFile);
                refreshViews();
                status.setText("Loaded " + dataFile.getName());
            } catch (IOException exception) {
                showError(exception.getMessage());
            }
        }
    }

    private GridPane grid() {
        GridPane pane = new GridPane();
        pane.setPadding(new Insets(10));
        pane.setHgap(10);
        pane.setVgap(10);
        return pane;
    }

    private Tab tab(String title, GridPane pane) {
        Tab result = new Tab(title, pane);
        result.setClosable(false);
        return result;
    }

    private GridPane dashboardPane() {
        GridPane pane = grid();
        GridPane buttons = grid();
        buttons.add(byDate, 0, 0);
        buttons.add(byPriority, 1, 0);
        buttons.add(refresh, 2, 0);
        pane.add(buttons, 0, 0);
        dashboard.setEditable(false);
        dashboard.setWrapText(true);
        dashboard.setPrefSize(1010, 520);
        pane.add(dashboard, 0, 1);
        return pane;
    }

    private GridPane coursePane() {
        GridPane pane = grid();
        courseList.setPrefSize(1010, 250);
        courseList.setMinWidth(1010);
        pane.add(courseList, 0, 0, 4, 1);
        pane.add(new Label("Course code"), 0, 1);
        pane.add(codeField, 1, 1);
        pane.add(new Label("Course name"), 0, 2);
        pane.add(nameField, 1, 2, 3, 1);
        pane.add(new Label("Instructor"), 0, 3);
        pane.add(instructorField, 1, 3, 3, 1);
        GridPane buttons = grid();
        buttons.add(addCourse, 0, 0);
        buttons.add(loadCourse, 1, 0);
        buttons.add(editCourse, 2, 0);
        buttons.add(deleteCourse, 3, 0);
        buttons.add(clearCourse, 4, 0);
        pane.add(buttons, 0, 4, 4, 1);
        pane.add(new Label("To edit: select a course, copy it to the form, change the fields, then update."),
                0, 5, 4, 1);
        return pane;
    }

    private GridPane activityPane() {
        GridPane pane = grid();
        activityList.setPrefSize(1010, 220);
        activityList.setMinWidth(1010);
        pane.add(activityList, 0, 0, 4, 1);
        typeBox.getItems().addAll("Exam", "Event", "Study session");
        priorityBox.getItems().addAll("High", "Medium", "Low");
        courseBox.setPrefWidth(390);
        courseBox.setPromptText("No course (allowed for events)");
        titleField.setPrefWidth(340);
        dateField.setPromptText("YYYY-MM-DD");
        timeField.setPromptText("HH:MM, 24-hour");
        pane.add(new Label("Activity type"), 0, 1);
        pane.add(typeBox, 1, 1);
        pane.add(new Label("Exam / event type"), 2, 1);
        pane.add(detailBox, 3, 1);
        pane.add(new Label("Title"), 0, 2);
        pane.add(titleField, 1, 2, 3, 1);
        pane.add(new Label("Date"), 0, 3);
        pane.add(dateField, 1, 3);
        pane.add(new Label("Time"), 2, 3);
        pane.add(timeField, 3, 3);
        pane.add(new Label("Priority"), 0, 4);
        pane.add(priorityBox, 1, 4);
        pane.add(new Label("Study minutes"), 2, 4);
        pane.add(durationField, 3, 4);
        pane.add(new Label("Course"), 0, 5);
        pane.add(courseBox, 1, 5, 2, 1);
        pane.add(clearActivityCourse, 3, 5);
        GridPane buttons = grid();
        buttons.add(addActivity, 0, 0);
        buttons.add(loadActivity, 1, 0);
        buttons.add(editActivity, 2, 0);
        buttons.add(deleteActivity, 3, 0);
        buttons.add(completeActivity, 4, 0);
        buttons.add(clearActivity, 5, 0);
        pane.add(buttons, 0, 6, 4, 1);
        pane.add(new Label("Edit: select, copy to form, change, then update. Deadlines use Event > Deadline."),
                0, 7, 4, 1);
        return pane;
    }

    private void registerButtons() {
        Button[] buttons = {addCourse, editCourse, loadCourse, deleteCourse, clearCourse,
                addActivity, editActivity, loadActivity, deleteActivity, completeActivity,
                clearActivity, clearActivityCourse, save, saveAs, load, byDate, byPriority, refresh};
        for (Button button : buttons) {
            button.setMinWidth(Button.USE_PREF_SIZE);
            button.setOnAction(this);
        }
    }

    private void updateDetailChoices() {
        detailBox.getItems().clear();
        String type = typeBox.getValue();
        boolean study = "Study session".equals(type);
        detailBox.setDisable(study);
        durationField.setDisable(!study);
        if ("Exam".equals(type)) {
            detailBox.getItems().addAll("Quiz", "Midterm", "Final");
        } else if ("Event".equals(type)) {
            detailBox.getItems().addAll("Academic", "Social", "Personal", "Deadline");
        }
        if (!study) { detailBox.getSelectionModel().selectFirst(); }
    }

    private Course selectedCourse() {
        Course course = courseList.getSelectionModel().getSelectedItem();
        if (course == null) { throw new IllegalArgumentException("Select a course from the list."); }
        return course;
    }

    private Activity selectedActivity() {
        Activity activity = activityList.getSelectionModel().getSelectedItem();
        if (activity == null) { throw new IllegalArgumentException("Select an activity from the list."); }
        return activity;
    }

    private Activity activityFromForm() {
        String title = titleField.getText();
        String date = dateField.getText();
        String time = timeField.getText();
        String priority = priorityBox.getValue();
        Course course = courseBox.getValue();
        if ("Exam".equals(typeBox.getValue())) {
            return new Exam(title, date, time, priority, course, detailBox.getValue());
        } else if ("Event".equals(typeBox.getValue())) {
            return new Event(title, date, time, priority, course, detailBox.getValue());
        }
        int minutes;
        try { minutes = Integer.parseInt(durationField.getText().trim()); }
        catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Study minutes must be a positive whole number.");
        }
        return new StudySession(title, date, time, priority, course, minutes);
    }

    @Override
    public void handle(ActionEvent event) {
        Object source = event.getSource();
        try {
            if (source == addCourse) {
                organizer.addCourse(codeField.getText(), nameField.getText(), instructorField.getText());
                markChanged("Course added.");
                clearCourseForm();
            } else if (source == editCourse) {
                organizer.updateCourse(selectedCourse(), codeField.getText(),
                        nameField.getText(), instructorField.getText());
                markChanged("Course updated.");
            } else if (source == deleteCourse) {
                Course course = selectedCourse();
                if (confirm("Delete " + course.getCode() + "?")) {
                    organizer.deleteCourse(course);
                    markChanged("Course deleted.");
                    clearCourseForm();
                }
            } else if (source == loadCourse) {
                Course course = selectedCourse();
                codeField.setText(course.getCode());
                nameField.setText(course.getName());
                instructorField.setText(course.getInstructor());
            } else if (source == clearCourse) {
                clearCourseForm();
            } else if (source == addActivity) {
                organizer.addActivity(activityFromForm());
                markChanged("Activity added.");
                clearActivityForm();
            } else if (source == editActivity) {
                organizer.updateActivity(selectedActivity(), activityFromForm());
                markChanged("Activity updated.");
            } else if (source == deleteActivity) {
                Activity activity = selectedActivity();
                if (confirm("Delete " + activity.getTitle() + "?")) {
                    organizer.deleteActivity(activity);
                    markChanged("Activity deleted.");
                    clearActivityForm();
                }
            } else if (source == completeActivity) {
                Activity activity = selectedActivity();
                activity.setCompleted(!activity.isCompleted());
                markChanged("Activity status changed.");
            } else if (source == loadActivity) {
                fillActivityForm(selectedActivity());
            } else if (source == clearActivity) {
                clearActivityForm();
            } else if (source == clearActivityCourse) {
                courseBox.setValue(null);
            } else if (source == byDate || source == byPriority) {
                priorityFirst = source == byPriority;
                refreshViews();
            } else if (source == refresh) {
                refreshViews();
            } else if (source == save) {
                saveData(dataFile);
            } else if (source == saveAs) {
                File chosen = fileChooser().showSaveDialog(window);
                if (chosen != null) { saveData(chosen); }
            } else if (source == load) {
                loadData();
            }
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void fillActivityForm(Activity activity) {
        typeBox.setValue(activity.getType());
        titleField.setText(activity.getTitle());
        dateField.setText(activity.getDate());
        timeField.setText(activity.getTime());
        priorityBox.setValue(activity.getPriority());
        courseBox.setValue(activity.getCourse());
        if (activity instanceof StudySession) {
            durationField.setText("" + ((StudySession) activity).getDurationMinutes());
        } else {
            detailBox.setValue(activity.getDetails());
        }
    }

    private void clearCourseForm() {
        codeField.clear();
        nameField.clear();
        instructorField.clear();
        courseList.getSelectionModel().clearSelection();
    }

    private void clearActivityForm() {
        titleField.clear();
        dateField.clear();
        timeField.clear();
        durationField.setText("60");
        priorityBox.setValue("Medium");
        typeBox.setValue("Exam");
        updateDetailChoices();
        courseBox.setValue(null);
        activityList.getSelectionModel().clearSelection();
    }

    private void markChanged(String message) {
        changed = true;
        status.setText(message + " Unsaved changes.");
        refreshViews();
    }

    private void refreshViews() {
        Course chosenCourse = courseList.getSelectionModel().getSelectedItem();
        Course formCourse = courseBox.getValue();
        Activity chosenActivity = activityList.getSelectionModel().getSelectedItem();
        courseList.getItems().setAll(organizer.getCourses());
        courseList.getSelectionModel().select(chosenCourse);
        courseBox.getItems().setAll(organizer.getCourses());
        if (organizer.getCourses().contains(formCourse)) { courseBox.setValue(formCourse); }
        else { courseBox.setValue(null); }
        activityList.getItems().setAll(organizer.getSortedActivities(false, priorityFirst));
        if (organizer.getActivities().contains(chosenActivity)) {
            activityList.getSelectionModel().select(chosenActivity);
        }
        dashboard.setText(Dashboard.getText(organizer, priorityFirst));
    }

    private FileChooser fileChooser() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Organizer data");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text files", "*.txt"));
        return chooser;
    }

    private boolean saveData(File file) {
        try {
            OrganizerFile.save(organizer, file);
            dataFile = file;
            changed = false;
            status.setText("Saved to " + file.getAbsolutePath());
            return true;
        } catch (IOException exception) {
            showError("Could not save: " + exception.getMessage());
            return false;
        }
    }

    private void loadData() {
        if (changed && !confirm("Loading will replace your unsaved changes. Continue?")) { return; }
        File chosen = fileChooser().showOpenDialog(window);
        if (chosen == null) { return; }
        try {
            Organizer loaded = OrganizerFile.load(chosen);
            organizer = loaded;
            dataFile = chosen;
            changed = false;
            clearCourseForm();
            clearActivityForm();
            refreshViews();
            status.setText("Loaded " + chosen.getAbsolutePath());
        } catch (IOException exception) {
            showError("Could not load: " + exception.getMessage());
        }
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Please check your input or file");
        alert.showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}
