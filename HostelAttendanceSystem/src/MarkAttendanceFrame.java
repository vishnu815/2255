import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MarkAttendanceFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JSpinner dateSpinner;

    public MarkAttendanceFrame() {
        setTitle("Mark Attendance");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Select Date:"));
        dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        topPanel.add(dateSpinner);

        JButton loadBtn = new JButton("Load Students");
        topPanel.add(loadBtn);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Student Name", "Attendance"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadBtn.addActionListener(e -> loadStudents((Date) dateSpinner.getValue()));

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.rowAtPoint(evt.getPoint());
                int col = table.columnAtPoint(evt.getPoint());
                if(col == 2) {
                    int studentId = (int) model.getValueAt(row, 0);
                    String currentStatus = (String) model.getValueAt(row, 2);
                    String dateStr = new SimpleDateFormat("yyyy-MM-dd").format((Date) dateSpinner.getValue());
                    toggleAttendance(studentId, dateStr, currentStatus, row);
                }
            }
        });

        setVisible(true);
    }

    private void loadStudents(Date selectedDate) {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM students ORDER BY name");

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String dateStr = sdf.format(selectedDate);

            while(rs.next()) {
                int studentId = rs.getInt("student_id");
                String name = rs.getString("name");

                PreparedStatement ps = conn.prepareStatement(
                    "SELECT status FROM attendance WHERE student_id=? AND date=?"
                );
                ps.setInt(1, studentId);
                ps.setString(2, dateStr);
                ResultSet ars = ps.executeQuery();
                String status = "";
                if(ars.next()) status = ars.getString("status");

                model.addRow(new Object[]{studentId, name, status});
            }

        } catch(SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading students!");
        }
    }

    private void toggleAttendance(int studentId, String date, String currentStatus, int row) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if(currentStatus.equals("Present") || currentStatus.equals("Absent")) {
                PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM attendance WHERE student_id=? AND date=?"
                );
                ps.setInt(1, studentId);
                ps.setString(2, date);
                ps.executeUpdate();
                model.setValueAt("", row, 2);
            } else {
                String[] options = {"Present", "Absent"};
                String choice = (String) JOptionPane.showInputDialog(
                    this,
                    "Mark Attendance",
                    "Select Status",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
                );

                if(choice != null) {
                    PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO attendance(student_id, date, status) VALUES(?,?,?)"
                    );
                    ps.setInt(1, studentId);
                    ps.setString(2, date);
                    ps.setString(3, choice);
                    ps.executeUpdate();
                    model.setValueAt(choice, row, 2);
                }
            }
        } catch(SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating attendance!");
        }
    }

    public static void main(String[] args) {
        new MarkAttendanceFrame();
    }
}
