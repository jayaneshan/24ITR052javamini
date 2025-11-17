import java.awt.*;
import java.sql.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class DonorHistoryFrame extends Frame {
    public DonorHistoryFrame(int donorId) {
        setTitle("My Donation History");
        setSize(600, 400);
        setLayout(new BorderLayout());

        TextArea ta = new TextArea();
        ta.setEditable(false);
        add(ta, BorderLayout.CENTER);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT donation_date, blood_group, units FROM donations WHERE donor_id=? ORDER BY donation_date DESC")) {
            ps.setInt(1, donorId);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder("Date\t\tBlood\tUnits\n");
            while (rs.next()) {
                sb.append(rs.getString(1)).append("\t")
                  .append(rs.getString(2)).append("\t")
                  .append(rs.getInt(3)).append("\n");
            }
            ta.setText(sb.toString());
        } catch (Exception ex) {
            ta.setText("Error: " + ex.getMessage());
        }

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                new LoginFrame();
            }
        });

        setVisible(true);
    }
}
