import javax.swing.*;
import java.sql.*;

public class AddStudentFrame extends JFrame {
    private JTextField nameField, roomField;

    public AddStudentFrame() {
        setTitle("Add Student");
        setSize(350, 200);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(20, 30, 80, 25);
        add(nameLabel);
        nameField = new JTextField();
        nameField.setBounds(120, 30, 180, 25);
        add(nameField);

        JLabel roomLabel = new JLabel("Room No:");
        roomLabel.setBounds(20, 70, 80, 25);
        add(roomLabel);
        roomField = new JTextField();
        roomField.setBounds(120, 70, 180, 25);
        add(roomField);

        JButton addBtn = new JButton("Add Student");
        addBtn.setBounds(100, 120, 150, 30);
        add(addBtn);

        addBtn.addActionListener(e -> addStudent());

        setVisible(true);
    }

    private void addStudent() {
        String name = nameField.getText();
        String room = roomField.getText();
        if(name.isEmpty() || room.isEmpty()){
            JOptionPane.showMessageDialog(this, "Fill all fields!");
            return;
        }

        try(Connection conn = DatabaseConnection.getConnection()){
            String sql = "INSERT INTO students (name, room_no) VALUES (?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, room);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student added successfully!");
            nameField.setText(""); roomField.setText("");
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
}
