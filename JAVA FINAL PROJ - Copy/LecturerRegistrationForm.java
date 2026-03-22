import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import model.Lecturer;
import java.util.List;

public class LecturerRegistrationForm extends JFrame {
    private JTextField nameField, emailField, phoneField, lecturerIdField;
    private final List<JCheckBox> courseCheckboxes = new ArrayList<>();
    private JButton registerButton, backButton;

    private final DatabaseOperations db; 
    private final LecturerController controller; 

    public LecturerRegistrationForm() {
        this.db = new MySQLDatabase();          // Initialize database
        this.controller = new LecturerController(db); 

        setTitle("Lecturer Registration Form");
        setSize(550, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        FrameUtil.setFrameIcon(this); // optional icon

        // ===== Header =====
        JLabel title = new JLabel("Lecturer Registration Form", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(20, 60, 120));
        add(title, BorderLayout.NORTH);

        // ===== Main Form =====
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(mainPanel, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Telephone:"), gbc);
        gbc.gridx = 1;
        phoneField = new JTextField(20);
        formPanel.add(phoneField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Lecturer ID:"), gbc);
        gbc.gridx = 1;
        lecturerIdField = new JTextField(generateLecturerId(), 20);
        lecturerIdField.setEditable(false);
        formPanel.add(lecturerIdField, gbc);

        mainPanel.add(formPanel, BorderLayout.NORTH);

        // ===== Courses Panel =====
        JPanel coursesPanel = new JPanel();
        coursesPanel.setLayout(new BoxLayout(coursesPanel, BoxLayout.Y_AXIS));
        coursesPanel.setBorder(BorderFactory.createTitledBorder("Select 1–3 courses"));
        JScrollPane sp = new JScrollPane(coursesPanel);
        sp.setPreferredSize(new Dimension(480, 200));
        mainPanel.add(sp, BorderLayout.CENTER);

        loadCourses(coursesPanel);

        // ===== Buttons =====
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        registerButton = new JButton("Register");
        backButton = new JButton("Back to Login");
        buttons.add(registerButton);
        buttons.add(backButton);
        add(buttons, BorderLayout.SOUTH);

        // ===== Event Actions =====
        registerButton.addActionListener(e -> registerLecturer());
        backButton.addActionListener(e -> {
            dispose();
            new LecturerLoginForm().setVisible(true);
        });

        setVisible(true);
    }

    private void loadCourses(JPanel container) {
        courseCheckboxes.clear();
         // Remove any existing components from the container (start fresh)
        container.removeAll();

        List<String> courses = controller.getCourses();
        if (courses.isEmpty()) {
            container.add(new JLabel("No courses available."));
        } else {
            // For each course, create a checkbox and add it to the panel
            for (String c : courses) {
                JCheckBox cb = new JCheckBox(c);
                courseCheckboxes.add(cb);
                container.add(cb);// Add checkbox to the container
            }
        }

    // Refresh layout to reflect added components
        container.revalidate();
    // Repaint the container so the new components are visible
        container.repaint();
    }

    private String generateLecturerId() {
        String prefix = "LID-";
        int next = 1;
        try {
            db.connect();
            java.sql.ResultSet rs = db.fetchData("SELECT lecturer_id FROM lecturers ORDER BY lecturer_id DESC LIMIT 1");
            if (rs.next()) {
                String last = rs.getString("lecturer_id");
                if (last != null && last.startsWith(prefix)) {
                    next = Integer.parseInt(last.substring(prefix.length())) + 1;
                }
            }
            rs.close();
        } catch (Exception ignored) { }
        finally { db.closeConnection(); }
        return String.format("LID-%03d", next);
    }

    private void registerLecturer() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String lecturerId = lecturerIdField.getText().trim();

        if (!name.matches("^[A-Za-z]+(?:\\s+[A-Za-z]+)+$")) {
            JOptionPane.showMessageDialog(this, "Enter full name (at least two words).");
            return;
        }
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address.");
            return;
        }
        if (!phone.matches("^\\d{7,15}$")) {
            JOptionPane.showMessageDialog(this, "Telephone must be digits only.");
            return;
        }

        List<String> selectedCourses = new ArrayList<>();
        for (JCheckBox cb : courseCheckboxes) {
            if (cb.isSelected()) selectedCourses.add(cb.getText());
        }

        if (selectedCourses.size() < 1 || selectedCourses.size() > 3) {
            JOptionPane.showMessageDialog(this, "Select between 1 and 3 courses.");
            return;
        }

        //  Create Lecturer object and send to controller
        Lecturer lecturer = new Lecturer(name, email, lecturerId, phone, selectedCourses);
        controller.registerLecturer(lecturer);
    }
}
