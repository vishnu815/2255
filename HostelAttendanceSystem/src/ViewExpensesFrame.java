import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewExpensesFrame extends JFrame {

    public ViewExpensesFrame() {
        setTitle("Student Expenses");
        setSize(700, 400);
        setLocationRelativeTo(null);

        String[] columns = {"Student Name", "Present Days", "Absent Days", "Monthly Rent", "Total Food", "Total Expense"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        add(new JScrollPane(table));

        loadData(model);
        setVisible(true);
    }

    private void loadData(DefaultTableModel model) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery("SELECT * FROM settings LIMIT 1");
            double monthlyRent = 0, dailyFoodPrice = 0;
            if(rs.next()) {
                monthlyRent = rs.getDouble("monthly_rent");
                dailyFoodPrice = rs.getDouble("daily_food_price");
            }

            rs = stmt.executeQuery("SELECT * FROM students");
            while(rs.next()) {
                int studentId = rs.getInt("student_id");
                String name = rs.getString("name");

                PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) AS present_days FROM attendance WHERE student_id=? AND status='Present'"
                );
                ps.setInt(1, studentId);
                ResultSet ars = ps.executeQuery();
                int presentDays = ars.next() ? ars.getInt("present_days") : 0;

                ps = conn.prepareStatement(
                    "SELECT COUNT(*) AS absent_days FROM attendance WHERE student_id=? AND status='Absent'"
                );
                ps.setInt(1, studentId);
                ars = ps.executeQuery();
                int absentDays = ars.next() ? ars.getInt("absent_days") : 0;

                double totalFood = presentDays * dailyFoodPrice;
                double totalExpense = monthlyRent + totalFood;

                model.addRow(new Object[]{name, presentDays, absentDays, monthlyRent, totalFood, totalExpense});
            }

        } catch(SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error occurred!");
        }
    }

    public static void main(String[] args) {
        new ViewExpensesFrame();
    }
}
