import java.awt.*;
import java.sql.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ViewInventoryFrame extends Frame {
    public ViewInventoryFrame() {
        setTitle("Blood Inventory");
        setSize(500, 400);
        setLayout(new BorderLayout());

        TextArea ta = new TextArea();
        ta.setEditable(false);
        add(ta, BorderLayout.CENTER);

        try (Connection conn = DBConnection.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM inventory ORDER BY blood_group")) {

            StringBuilder sb = new StringBuilder("BLOOD GROUP\tUNITS\n");
            sb.append("-----------\t-----\n");
            while (rs.next()) {
                sb.append(rs.getString(1)).append("\t\t")
                  .append(rs.getInt(2)).append("\n");
            }
            ta.setText(sb.toString());
        } catch (Exception ex) {
            ta.setText("Error: " + ex.getMessage());
        }

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        setVisible(true);
    }
}
