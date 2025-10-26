import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class SettingsFrame extends JFrame {
    private JTextField rentField, foodField;

    public SettingsFrame() {
        setTitle("Settings");
        setSize(350, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        // Labels
        JLabel rentLabel = new JLabel("Monthly Rent:");
        rentLabel.setBounds(20, 30, 100, 25);
        add(rentLabel);

        JLabel foodLabel = new JLabel("Daily Food Price:");
        foodLabel.setBounds(20, 70, 120, 25);
        add(foodLabel);

        // Text fields
        rentField = new JTextField();
        rentField.setBounds(130, 30, 150, 25);
        add(rentField);

        foodField = new JTextField();
        foodField.setBounds(130, 70, 150, 25);
        add(foodField);

        // Save button
        JButton saveBtn = new JButton("Save");
        saveBtn.setBounds(100, 120, 120, 30);
        add(saveBtn);

        saveBtn.addActionListener(e -> saveSettings());

        // Load current settings from database
        loadSettings();

        setVisible(true);
    }

    // Load current settings
    private void loadSettings() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM settings LIMIT 1");
            if (rs.next()) {
                rentField.setText(rs.getString("monthly_rent"));
                foodField.setText(rs.getString("daily_food_price"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading settings!");
        }
    }

    // Save settings to database
    private void saveSettings() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String rentText = rentField.getText().trim();
            String foodText = foodField.getText().trim();

            if (rentText.isEmpty() || foodText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            // Allow comma or dot as decimal
            rentText = rentText.replace(",", ".");
            foodText = foodText.replace(",", ".");

            double rentValue = Double.parseDouble(rentText);
            double foodValue = Double.parseDouble(foodText);

            String sql = "UPDATE settings SET monthly_rent=?, daily_food_price=? WHERE setting_id=1";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, rentValue);
            ps.setDouble(2, foodValue);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Settings updated successfully!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers using dot (.) for decimals!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error occurred!");
        }
    }

    public static void main(String[] args) {
        new SettingsFrame();
    }
}
