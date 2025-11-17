import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class FulfillRequestFrame extends Frame {
    TextArea ta;
    TextField txtReqId;

    public FulfillRequestFrame() {
        setTitle("Fulfill Requests");
        setSize(600, 500);
        setLayout(new BorderLayout());

        ta = new TextArea();
        ta.setEditable(false);
        add(ta, BorderLayout.CENTER);

        Panel bottom = new Panel();
        bottom.add(new Label("Request ID:"));
        txtReqId = new TextField(10);
        bottom.add(txtReqId);
        Button btnFulfill = new Button("Fulfill");
        bottom.add(btnFulfill);
        add(bottom, BorderLayout.SOUTH);

        btnFulfill.addActionListener(e -> fulfill());

        loadRequests();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) { dispose(); }
        });

        setVisible(true);
    }

    private void loadRequests() {
        try (Connection conn = DBConnection.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(
                 "SELECT id, blood_group, units_needed, hospital, urgency FROM requests WHERE status='Pending'")) {

            StringBuilder sb = new StringBuilder("ID | Blood | Units | Hospital | Urgency\n");
            while (rs.next()) {
                sb.append(rs.getInt(1)).append(" | ")
                  .append(rs.getString(2)).append(" | ")
                  .append(rs.getInt(3)).append(" | ")
                  .append(rs.getString(4)).append(" | ")
                  .append(rs.getString(5)).append("\n");
            }
            ta.setText(sb.toString());
        } catch (Exception ex) {
            ta.setText("Error: " + ex.getMessage());
        }
    }

    private void fulfill() {
        try (Connection conn = DBConnection.getConnection()) {
            int id = Integer.parseInt(txtReqId.getText());

            PreparedStatement ps = conn.prepareStatement(
                "SELECT blood_group, units_needed FROM requests WHERE id=? AND status='Pending'");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Invalid or already fulfilled!");
                return;
            }

            String bg = rs.getString(1);
            int units = rs.getInt(2);

            ps = conn.prepareStatement("SELECT total_units FROM inventory WHERE blood_group=?");
            ps.setString(1, bg);
            rs = ps.executeQuery();
            if (!rs.next() || rs.getInt(1) < units) {
                javax.swing.JOptionPane.showMessageDialog(this, "Not enough stock!");
                return;
            }

            ps = conn.prepareStatement("UPDATE inventory SET total_units = total_units - ? WHERE blood_group=?");
            ps.setInt(1, units);
            ps.setString(2, bg);
            ps.executeUpdate();

            ps = conn.prepareStatement("UPDATE requests SET status='Fulfilled' WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();

            javax.swing.JOptionPane.showMessageDialog(this, "Request fulfilled!");
            loadRequests();
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
