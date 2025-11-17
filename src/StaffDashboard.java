import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StaffDashboard extends Frame {
    public StaffDashboard() {
        setTitle("Staff Dashboard");
        setSize(600, 500);
        setLayout(new GridLayout(8, 1, 10, 10));

        addButton("Add Donation", e -> new AddDonationFrame(this));
        addButton("View Inventory", e -> new ViewInventoryFrame());
        addButton("Request Blood", e -> new RequestBloodFrame());
        addButton("Fulfill Requests", e -> new FulfillRequestFrame());
        addButton("Search Donor", e -> new SearchDonorFrame());
        addButton("Register New Donor", e -> new DonorRegistrationFrame());
        addButton("View Stats", e -> showStats());
        addButton("Logout", e -> { dispose(); new LoginFrame(); });

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) { dispose(); new LoginFrame(); }
        });

        setVisible(true);
    }

    private void addButton(String text, ActionListener listener) {
        Button b = new Button(text);
        b.setFont(new Font("Arial", Font.BOLD, 16));
        b.addActionListener(listener);
        add(b);
    }

    private void showStats() {
        try (Connection conn = DBConnection.getConnection();
             Statement s = conn.createStatement()) {
            ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM donors");
            rs.next(); int donors = rs.getInt(1);
            rs = s.executeQuery("SELECT SUM(units) FROM donations");
            rs.next(); int total = rs.getInt(1);
            rs = s.executeQuery("SELECT COUNT(*) FROM requests WHERE status='Pending'");
            rs.next(); int pending = rs.getInt(1);

            javax.swing.JOptionPane.showMessageDialog(this,
                "Total Donors: " + donors +
                "\nTotal Units Donated: " + total +
                "\nPending Requests: " + pending);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
