package View;

import Controller.LoginController;
import Model.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    private LoginController loginController;

    public LoginFrame() {
        loginController = new LoginController();

        setTitle("MovieCritics - LoginFrame");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("MovieCritics Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));

        JLabel usernameLabel = new JLabel("Username:");
        usernameField = new JTextField();

        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField();

        formPanel.add(usernameLabel);
        formPanel.add(usernameField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);

        add(formPanel, BorderLayout.CENTER);

        loginButton = new JButton("Login");
        add(loginButton, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> login());
    }

    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        User user = loginController.login(username, password);

        if (user == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password!",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Login successful. Welcome, " + user.getUsername() + "!"
        );

        if (user.getRole() == 1) {
            new Type1MainFrame(user).setVisible(true);
        } else if (user.getRole() == 2) {
            new Type2MainFrame(user).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Unknown user role.");
            return;
        }

        dispose();
    }
}
