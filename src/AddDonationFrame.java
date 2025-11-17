import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;

public class AddDonationFrame extends Frame {
    TextField txtDonorId;
    Choice bloodGroup;
    Button btnSubmit, btnBack;

    public AddDonationFrame(Frame parent) {
        setTitle("Add Donation");
        setSize(400, 300);
        setLayout(null);

        addLabelAndField("Donor ID:", txtDonorId = new TextField(), 50, 50);
        addLabelAndChoice("Blood Group:", bloodGroup = new Choice(), 50, 100);  // FIXED: removed extra "add"

        String[] groups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        for (String g : groups) bloodGroup.add(g);

        btnSubmit = new Button("Add");
        btnSubmit.setBounds(100, 180, 80, 40);
        add(btnSubmit);

        btnBack = new Button("Back");
        btnBack.setBounds(200, 180, 80, 40);
        add(btnBack);

        btnSubmit.addActionListener(e -> addDonation());
        btnBack.addActionListener(e -> { dispose(); });

        setVisible(true);
    }

    private void addLabelAndField(String l, TextField f, int x, int y) {
        Label lbl = new Label(l); lbl.setBounds(x, y, 120, 30); add(lbl);
        f.setBounds(x + 130, y, 150, 30); add(f);
    }

    private void addLabelAndChoice(String l, Choice c, int x, int y) {
        Label lbl = new Label(l); lbl.setBounds(x, y, 120, 30); add(lbl);
        c.setBounds(x + 130, y, 100, 30); add(c);
    }

    private void addDonation() {
        try (Connection conn = DBConnection.getConnection()) {
            int donorId = Integer.parseInt(txtDonorId.getText());
            String bg = bloodGroup.getSelectedItem();
            String today = LocalDate.now().toString();

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO donations (donor_id, blood_group, units, donation_date, center) VALUES (?, ?, 1, ?, 'Main Center')");
            ps.setInt(1, donorId);
            ps.setString(2, bg);
            ps.setString(3, today);
            ps.executeUpdate();

            ps = conn.prepareStatement("UPDATE donors SET last_donation_date=? WHERE id=?");
            ps.setString(1, today);
            ps.setInt(2, donorId);
            ps.executeUpdate();

            ps = conn.prepareStatement("UPDATE inventory SET total_units = total_units + 1 WHERE blood_group=?");
            ps.setString(1, bg);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                ps = conn.prepareStatement("INSERT INTO inventory (blood_group, total_units) VALUES (?, 1)");
                ps.setString(1, bg);
                ps.executeUpdate();
            }

            javax.swing.JOptionPane.showMessageDialog(this, "Donation added!");
            dispose();
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
