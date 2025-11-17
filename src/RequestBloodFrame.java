import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;

public class RequestBloodFrame extends Frame {
    Choice bloodGroup;
    TextField txtUnits, txtHospital;
    Choice urgency;
    Button btnSubmit, btnBack;

    public RequestBloodFrame() {
        setTitle("Request Blood");
        setSize(450, 350);
        setLayout(null);

        addLabelAndChoice("Blood Group:", bloodGroup = new Choice(), 50, 50);
        String[] groups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        for (String g : groups) bloodGroup.add(g);

        addLabelAndField("Units Needed:", txtUnits = new TextField(), 50, 100);
        addLabelAndField("Hospital:", txtHospital = new TextField(), 50, 150);
        addLabelAndChoice("Urgency:", urgency = new Choice(), 50, 200);
        urgency.add("Normal"); urgency.add("Urgent");

        btnSubmit = new Button("Submit");
        btnSubmit.setBounds(100, 260, 100, 40);
        add(btnSubmit);

        btnBack = new Button("Back");
        btnBack.setBounds(220, 260, 100, 40);
        add(btnBack);

        btnSubmit.addActionListener(e -> submitRequest());
        btnBack.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void addLabelAndField(String l, TextField f, int x, int y) {
        Label lbl = new Label(l); lbl.setBounds(x, y, 120, 30); add(lbl);
        f.setBounds(x + 130, y, 200, 30); add(f);
    }

    private void addLabelAndChoice(String l, Choice c, int x, int y) {
        Label lbl = new Label(l); lbl.setBounds(x, y, 120, 30); add(lbl);
        c.setBounds(x + 130, y, 100, 30); add(c);
    }

    private void submitRequest() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO requests (blood_group, units_needed, hospital, urgency, request_date) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, bloodGroup.getSelectedItem());
            ps.setInt(2, Integer.parseInt(txtUnits.getText()));
            ps.setString(3, txtHospital.getText());
            ps.setString(4, urgency.getSelectedItem());
            ps.setString(5, LocalDate.now().toString());
            ps.executeUpdate();
            javax.swing.JOptionPane.showMessageDialog(this, "Request submitted!");
            dispose();
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
