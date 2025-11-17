import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginFrame extends Frame {
    TextField txtUser, txtPass;
    Button btnLogin;
    Label lblMsg;

    public LoginFrame() {
        setTitle("Blood Donation - Login");
        setSize(400, 300);
        setLayout(null);

        Label lbl1 = new Label("Username:");
        lbl1.setBounds(50, 70, 100, 30);
        add(lbl1);

        txtUser = new TextField();
        txtUser.setBounds(160, 70, 180, 30);
        add(txtUser);

        Label lbl2 = new Label("Password:");
        lbl2.setBounds(50, 120, 100, 30);
        add(lbl2);

        txtPass = new TextField();
        txtPass.setEchoChar('*');
        txtPass.setBounds(160, 120, 180, 30);
        add(txtPass);

        btnLogin = new Button("Login");
        btnLogin.setBounds(160, 180, 100, 40);
        add(btnLogin);

        lblMsg = new Label("");
        lblMsg.setBounds(50, 230, 300, 30);
        lblMsg.setForeground(Color.RED);
        add(lblMsg);

        btnLogin.addActionListener(e -> login());

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                System.exit(0);
            }
        });

        setVisible(true);
    }

    private void login() {
        String user = txtUser.getText();
        String pass = txtPass.getText();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM users WHERE username=? AND password=?")) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                dispose();
                if ("staff".equals(role)) {
                    new StaffDashboard();
                } else {
                    int donorId = getDonorId(user);
                    new DonorHistoryFrame(donorId);
                }
            } else {
                lblMsg.setText("Invalid login!");
            }
        } catch (Exception ex) {
            lblMsg.setText("Error: " + ex.getMessage());
        }
    }

    private int getDonorId(String username) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT d.id FROM donors d JOIN users u ON d.user_id=u.id WHERE u.username=?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {}
        return -1;
    }

    public static void main(String[] args) {
        new LoginFrame();
    }
}
