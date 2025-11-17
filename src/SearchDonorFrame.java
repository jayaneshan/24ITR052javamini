import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class SearchDonorFrame extends Frame {
    Choice bloodGroup;
    TextArea ta;

    public SearchDonorFrame() {
        setTitle("Search Eligible Donors");
        setSize(600, 500);
        setLayout(new BorderLayout());

        Panel top = new Panel();
        top.add(new Label("Blood Group:"));
        bloodGroup = new Choice();
        String[] groups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        for (String g : groups) bloodGroup.add(g);
        top.add(bloodGroup);
        Button btnSearch = new Button("Search");
        top.add(btnSearch);
        add(top, BorderLayout.NORTH);

        ta = new TextArea();
        ta.setEditable(false);
        add(ta, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> search());

        setVisible(true);
    }

    private void search() {
        String bg = bloodGroup.getSelectedItem();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT name, phone, last_donation_date FROM donors WHERE blood_group=? " +
                 "AND (last_donation_date IS NULL OR last_donation_date <= DATE_SUB(CURDATE(), INTERVAL 3 MONTH))")) {
            ps.setString(1, bg);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder("Name\tPhone\tLast Donation\n");
            while (rs.next()) {
                sb.append(rs.getString(1)).append("\t")
                  .append(rs.getString(2)).append("\t")
                  .append(rs.getString(3) != null ? rs.getString(3) : "Never").append("\n");
            }
            ta.setText(sb.toString());
        } catch (Exception ex) {
            ta.setText("Error: " + ex.getMessage());
        }
    }
}
