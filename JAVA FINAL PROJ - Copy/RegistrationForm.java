import javax.swing.*;
import model.Student;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class RegistrationForm extends JFrame {
    private JTextField nameField, regNoField, paycodeField;
    private JComboBox<String> courseBox;
    private JButton registerButton, backButton;

    private final DatabaseOperations db;
    private final StudentController controller;

    public RegistrationForm(DatabaseOperations db) {
        this.db = db;
        this.controller = new StudentController(db); // connect to controller

        setTitle("Student Registration");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("Student Registration Form", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(20, 60, 120));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(18);
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Registration No:"), gbc);
        gbc.gridx = 1;
        regNoField = new JTextField(18);
        formPanel.add(regNoField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Course:"), gbc);
        gbc.gridx = 1;
        courseBox = new JComboBox<>(getCoursesFromDB());
        formPanel.add(courseBox, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Paycode:"), gbc);
        gbc.gridx = 1;
        paycodeField = new JTextField(18);
        formPanel.add(paycodeField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        registerButton = new JButton("Register");
        registerButton.setBackground(new Color(30, 144, 255));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        backButton = new JButton("Back to Login");
        backButton.setBackground(new Color(200, 200, 200));
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backButton.setFocusPainted(false);

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // Register button action
        registerButton.addActionListener(e -> registerStudent());
        backButton.addActionListener(e -> {
            dispose();
            new LoginForm().setVisible(true);
        });

        setVisible(true);
    }

    private String[] getCoursesFromDB() {
        ArrayList<String> courses = new ArrayList<>();
        try (Connection conn = db.connect()) {
            String query = "SELECT course_name FROM courses";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                courses.add(rs.getString("course_name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
        }

        if (courses.isEmpty()) courses.add("No courses available");
        return courses.toArray(new String[0]);
    }

    private void registerStudent() {
        String name = nameField.getText().trim();
        String regNo = regNoField.getText().trim();
        String course = (String) courseBox.getSelectedItem();
        String paycode = paycodeField.getText().trim();

        if (!name.matches("^[A-Za-z]+(\\s+[A-Za-z]+)+$")) {
    JOptionPane.showMessageDialog(this, "Enter full name (at least two words).");
    return;
}

        if (!regNo.matches("^\\d{2}/\\d/\\d{3}/[A-Z]/\\d{3}$")) {
            JOptionPane.showMessageDialog(this, "RegNo format: 24/1/370/D/040");
            return;
        }
        if (!paycode.matches("^\\d{10}$")) {
            JOptionPane.showMessageDialog(this, "Paycode must be exactly 10 digits.");
            return;
        }

        // Create a student object
        Student student = new Student(name, regNo, paycode,course);

        // Pass to controller
        controller.registerStudent(student);
    }

    
}
