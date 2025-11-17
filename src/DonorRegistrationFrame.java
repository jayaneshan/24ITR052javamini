import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class DonorRegistrationFrame extends Frame {
    TextField txtName, txtAge, txtPhone, txtAddress;
    Choice bloodGroup, gender;
    Button btnRegister, btnBack;

    public DonorRegistrationFrame() {
        setTitle("Register as Donor");
        setSize(500, 400);
        setLayout(null);

        addLabelAndField("Name:", txtName = new TextField(), 50, 50);
        addLabelAndChoice("Blood Group:", bloodGroup = new Choice(), 50, 100);
        addLabelAndField("Age:", txtAge = new TextField(), 50, 150);
        addLabelAndChoice("Gender:", gender = new Choice(), 50, 200);
        addLabelAndField("Phone:", txtPhone = new TextField(), 50, 250);
        addLabelAndField("Address:", txtAddress = new TextField(), 50, 300);

        String[] groups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        for (String g : groups) bloodGroup.add(g);
        gender.add("Male"); gender.add("Female"); gender.add("Other");

        btnRegister = new Button("Register");
        btnRegister.setBounds(150, 350, 100, 40);
        add(btnRegister);

        btnBack = new Button("Back");
        btnBack.setBounds(270, 350, 100, 40);
        add(btnBack);

        btnRegister.addActionListener(e -> register());
        btnBack.addActionListener(e -> { dispose(); new LoginFrame(); });

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) { dispose(); new LoginFrame(); }
        });

        setVisible(true);
    }

    private void addLabelAndField(String label, TextField field, int x, int y) {
        Label l = new Label(label);
        l.setBounds(x, y, 120, 30);
        field.setBounds(x + 130, y, 200, 30);
        add(l); add(field);
    }

    private void addLabelAndChoice(String label, Choice choice, int x, int y) {
        Label l = new Label(label);
        l.setBounds(x, y, 120, 30);
        choice.setBounds(x + 130, y, 100, 30);
        add(l); add(choice);
    }

    private void register() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, role) VALUES (?, ?, 'donor')",
                Statement.RETURN_GENERATED_KEYS);
            String username = txtPhone.getText();
            ps.setString(1, username);
            ps.setString(2, "donor123");
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            int userId = rs.next() ? rs.getInt(1) : -1;

            ps = conn.prepareStatement(
                "INSERT INTO donors (user_id, name, blood_group, age, gender, phone, address) VALUES (?, ?, ?, ?, ?, ?, ?)");
            ps.setInt(1, userId);
            ps.setString(2, txtName.getText());
            ps.setString(3, bloodGroup.getSelectedItem());
            ps.setInt(4, Integer.parseInt(txtAge.getText()));
            ps.setString(5, gender.getSelectedItem());
            ps.setString(6, txtPhone.getText());
            ps.setString(7, txtAddress.getText());
            ps.executeUpdate();

            javax.swing.JOptionPane.showMessageDialog(this,
                "Registered! Login with phone: " + username + "\nPassword: donor123");
            dispose();
            new LoginFrame();
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
