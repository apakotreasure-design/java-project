import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LecturerDashboard extends JFrame {
    private String lecturerName, lecturerId;
    private JTable table;
    private DefaultTableModel model;
    private final DatabaseOperations db; 

    public LecturerDashboard(String name, String id) {
        this.lecturerName = name;
        this.lecturerId = id;
        this.db = new MySQLDatabase(); 
        db.connect(); 

        setTitle("Lecturer Dashboard - " + name);
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        FrameUtil.setFrameIcon(this);

        // ===== HEADER =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        add(Header.createHeader(), BorderLayout.NORTH);

        JLabel titleLabel = new JLabel("Lecturer Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        // ===== SIDE MENU =====
        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buttonPanel.setBackground(new Color(245, 247, 250));

        JButton uploadMarks = new JButton("Upload Marks");
        JButton createAttendance = new JButton("Create Attendance");
        JButton viewAttendance = new JButton("View Attendance");
        JButton viewClassList = new JButton("View Class Lists");
        JButton postAnnouncement = new JButton("Post Announcement");
        JButton backBtn = new JButton("Logout");

        Font btnFont = new Font("Segoe UI", Font.PLAIN, 15);
        JButton[] buttons = {uploadMarks, createAttendance, viewClassList, postAnnouncement, viewAttendance, backBtn};
        for (JButton b : buttons) {
            b.setFont(btnFont);
            b.setBackground(new Color(66, 133, 244));
            b.setForeground(Color.WHITE);
            b.setFocusPainted(false);
            buttonPanel.add(b);
        }

        add(buttonPanel, BorderLayout.WEST);

        // ===== TABLE AREA =====
        model = new DefaultTableModel(new String[]{"Name", "RegNo", "Course"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ====== BUTTON ACTIONS ======
        uploadMarks.addActionListener(e -> new UploadMarksWindow(db,lecturerId));
        createAttendance.addActionListener(e -> new CreateAttendance(lecturerId));
        postAnnouncement.addActionListener(e -> new PostAnnouncementsWindow(db,lecturerId));
        viewAttendance.addActionListener(e -> new ViewAttendanceWindow(lecturerId));
        viewClassList.addActionListener(e -> loadClassLists());
        backBtn.addActionListener(e -> {
            dispose();
            db.closeConnection(); 
            new LecturerLoginForm().setVisible(true);
        });

        setVisible(true);
    }

    private void loadClassLists() {
        model.setRowCount(0);
        try (ResultSet rs = db.fetchData("SELECT courses FROM lecturers WHERE lecturer_id = ?", lecturerId)) {
            if (rs.next()) {
                String courses = rs.getString("courses");
                if (courses == null || courses.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No courses assigned to this lecturer.");
                    return;
                }

                for (String course : courses.split(",")) {
                    try (ResultSet stuRs = db.fetchData(
                            "SELECT name, regNo, course FROM registered_students WHERE course = ?",
                            course.trim())) {
                        while (stuRs.next()) {
                            model.addRow(new Object[]{
                                    stuRs.getString("name"),
                                    stuRs.getString("regNo"),
                                    stuRs.getString("course")
                            });
                        }
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading class list: " + e.getMessage());
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        db.closeConnection(); 
    }

}
