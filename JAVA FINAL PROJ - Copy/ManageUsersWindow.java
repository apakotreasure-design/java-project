import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ManageUsersWindow extends JFrame {
    private JTable studentTable, lecturerTable;
    private DefaultTableModel studentModel, lecturerModel;
    private final DatabaseOperations db = new MySQLDatabase(); // database interface

    public ManageUsersWindow() {
        setTitle("Manage Users");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        FrameUtil.setFrameIcon(this);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> {
            new AdminDashboard().setVisible(true);
            dispose();
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // Tabs for Students and Lecturers
        JTabbedPane tabs = new JTabbedPane();

        // Students Tab
        studentModel = new DefaultTableModel(new Object[]{"Paycode", "Name", "Reg No", "Course"}, 0);
        studentTable = new JTable(studentModel);
        loadStudents();

        JButton addStudentBtn = new JButton("Add Student");
        JButton deleteStudentBtn = new JButton("Delete Student");

        JPanel studentPanel = new JPanel(new BorderLayout());
        studentPanel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        JPanel studentBtnPanel = new JPanel();
        studentBtnPanel.add(addStudentBtn);
        studentBtnPanel.add(deleteStudentBtn);
        studentPanel.add(studentBtnPanel, BorderLayout.SOUTH);

        tabs.addTab("Students", studentPanel);

        // Lecturers Tab
        lecturerModel = new DefaultTableModel(new Object[]{"Lecturer ID", "Name", "Email", "Courses", "Telephone"}, 0);
        lecturerTable = new JTable(lecturerModel);
        loadLecturers();

        JButton addLecturerBtn = new JButton("Add Lecturer");
        JButton deleteLecturerBtn = new JButton("Delete Lecturer");

        JPanel lecturerPanel = new JPanel(new BorderLayout());
        lecturerPanel.add(new JScrollPane(lecturerTable), BorderLayout.CENTER);

        JPanel lecturerBtnPanel = new JPanel();
        lecturerBtnPanel.add(addLecturerBtn);
        lecturerBtnPanel.add(deleteLecturerBtn);
        lecturerPanel.add(lecturerBtnPanel, BorderLayout.SOUTH);

        tabs.addTab("Lecturers", lecturerPanel);

        add(tabs, BorderLayout.CENTER);

        // --- BUTTON ACTIONS ---
        addStudentBtn.addActionListener(e -> addStudent());
        deleteStudentBtn.addActionListener(e -> deleteStudent());
        addLecturerBtn.addActionListener(e -> addLecturer());
        deleteLecturerBtn.addActionListener(e -> deleteLecturer());
    }

    // ------------------ DATABASE METHODS ------------------

    private void loadStudents() {
        studentModel.setRowCount(0);
        String query = "SELECT paycode, Name, regNo, course FROM registered_students";

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                studentModel.addRow(new Object[]{
                        rs.getString("paycode"),
                        rs.getString("Name"),
                        rs.getString("regNo"),
                        rs.getString("course")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
        }
    }

    private void loadLecturers() {
        lecturerModel.setRowCount(0);
        String query = "SELECT lecturer_id, name, email, courses, telephone FROM lecturers";

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lecturerModel.addRow(new Object[]{
                        rs.getString("lecturer_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("courses"),
                        rs.getString("telephone")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading lecturers: " + e.getMessage());
        }
    }

    private void addStudent() {
        JTextField paycodeField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField regField = new JTextField();
        JComboBox<String> courseCombo = new JComboBox<>();

        // Load courses dynamically
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT course_name FROM courses");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courseCombo.addItem(rs.getString("course_name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
            return;
        }

        Object[] fields = {
                "Paycode:", paycodeField,
                "Name:", nameField,
                "Reg No:", regField,
                "Course:", courseCombo
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Add Student", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) return;

        String paycode = paycodeField.getText().trim();
        String name = nameField.getText().trim();
        String regNo = regField.getText().trim();
        String course = (String) courseCombo.getSelectedItem();

        if (paycode.isEmpty() || name.isEmpty() || regNo.isEmpty() || course == null) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        try (Connection conn = db.connect()) {
            // Check for duplicates
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT 1 FROM registered_students WHERE regNo = ? OR paycode = ?")) {
                check.setString(1, regNo);
                check.setString(2, paycode);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "A student with this RegNo or Paycode already exists!");
                        return;
                    }
                }
            }

            // Insert new record
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO registered_students (paycode, Name, regNo, course) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, paycode);
                ps.setString(2, name);
                ps.setString(3, regNo);
                ps.setString(4, course);
                ps.executeUpdate();
            }

            LoggerUtil.log("admin256", "Admin", "Added new student: " + name);
            JOptionPane.showMessageDialog(this, "Student added successfully!");
            loadStudents();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding student: " + e.getMessage());
        }
    }

    private String generateLecturerId() {
        String prefix = "LID-";
        int next = 1;

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT lecturer_id FROM lecturers ORDER BY lecturer_id DESC LIMIT 1");
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String last = rs.getString("lecturer_id");
                if (last != null && last.startsWith(prefix)) {
                    try {
                        int num = Integer.parseInt(last.substring(prefix.length()));
                        next = num + 1;
                    } catch (NumberFormatException ignored) { }
                }
            }

        } catch (SQLException ex) {
            try (Connection conn = db.connect();
                 PreparedStatement ps2 = conn.prepareStatement("SELECT COUNT(*) AS cnt FROM lecturers");
                 ResultSet rs2 = ps2.executeQuery()) {
                if (rs2.next()) next = rs2.getInt("cnt") + 1;
            } catch (SQLException ignore) { }
        }

        return String.format("LID-%03d", next);
    }

    private void deleteStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to delete!");
            return;
        }

        String regNo = (String) studentModel.getValueAt(row, 2);

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM registered_students WHERE regNo = ?")) {

            ps.setString(1, regNo);
            ps.executeUpdate();

            LoggerUtil.log("admin256", "Admin", "Deleted student with Reg No: " + regNo);
            JOptionPane.showMessageDialog(this, "Student deleted successfully!");
            loadStudents();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting student: " + e.getMessage());
        }
    }

    private void addLecturer() {
        String generatedId = generateLecturerId();

        JTextField idField = new JTextField(generatedId);
        idField.setEditable(false);
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        JPanel coursesPanel = new JPanel(new GridLayout(0, 1));
        List<JCheckBox> courseCheckboxes = new ArrayList<>();

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT course_name FROM courses");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                JCheckBox cb = new JCheckBox(rs.getString("course_name"));
                courseCheckboxes.add(cb);
                coursesPanel.add(cb);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
            return;
        }

        Object[] fields = {
                "Lecturer ID (Auto):", idField,
                "Name:", nameField,
                "Email:", emailField,
                "Telephone:", phoneField,
                "Select Courses:", new JScrollPane(coursesPanel)
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Add Lecturer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) return;

        String id = generatedId;
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        List<String> selectedCourses = new ArrayList<>();
        for (JCheckBox cb : courseCheckboxes) {
            if (cb.isSelected()) selectedCourses.add(cb.getText());
        }

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        if (selectedCourses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one course!");
            return;
        }

        String coursesJoined = String.join(", ", selectedCourses);

        try (Connection conn = db.connect()) {
            try (PreparedStatement check = conn.prepareStatement("SELECT 1 FROM lecturers WHERE email = ? OR telephone = ?")) {
                check.setString(1, email);
                check.setString(2, phone);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "A lecturer with this email or phone already exists!");
                        return;
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO lecturers (lecturer_id, name, email, courses, telephone) VALUES (?, ?, ?, ?, ?)")) {
                ps.setString(1, id);
                ps.setString(2, name);
                ps.setString(3, email);
                ps.setString(4, coursesJoined);
                ps.setString(5, phone);
                ps.executeUpdate();
            }

            LoggerUtil.log("admin256", "Admin", "Added new lecturer: " + name);
            JOptionPane.showMessageDialog(this, "Lecturer added successfully!\nGenerated ID: " + id);
            loadLecturers();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding lecturer: " + e.getMessage());
        }
    }

    private void deleteLecturer() {
        int row = lecturerTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a lecturer to delete!");
            return;
        }

        String id = (String) lecturerModel.getValueAt(row, 0);

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM lecturers WHERE lecturer_id = ?")) {

            ps.setString(1, id);
            ps.executeUpdate();

            LoggerUtil.log("admin256", "Admin", "Deleted lecturer with ID: " + id);
            JOptionPane.showMessageDialog(this, "Lecturer deleted successfully!");
            loadLecturers();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting lecturer: " + e.getMessage());
        }
    }
}
