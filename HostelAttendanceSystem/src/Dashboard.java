import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Dashboard extends JFrame {
    public Dashboard() {
        setTitle("Dashboard");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JButton addStudentBtn = new JButton("Add Student");
        addStudentBtn.setBounds(20, 30, 150, 30);
        addStudentBtn.addActionListener(e -> new AddStudentFrame());
        add(addStudentBtn);

        JButton markAttendanceBtn = new JButton("Mark Attendance");
        markAttendanceBtn.setBounds(200, 30, 150, 30);
        markAttendanceBtn.addActionListener(e -> new MarkAttendanceFrame());
        add(markAttendanceBtn);

        JButton settingsBtn = new JButton("Settings");
        settingsBtn.setBounds(20, 80, 150, 30);
        settingsBtn.addActionListener(e -> new SettingsFrame());
        add(settingsBtn);

        JButton viewExpensesBtn = new JButton("View Student Expenses");
        viewExpensesBtn.setBounds(200, 80, 170, 30);
        viewExpensesBtn.addActionListener(e -> new ViewExpensesFrame());
        add(viewExpensesBtn);

        setVisible(true);
    }
}
