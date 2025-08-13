// LoginFrame.java
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginFrame extends Frame {
    private TextField usernameField, passwordField;
    private ModernButton loginButton, registerButton,testbtn;
    private Choice userTypeChoice;

    public LoginFrame() {
        setTitle("Quiz System - Login");
        setSize(550, 500);
        setBackground(AppStyles.BACKGROUND_COLOR);
        setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));

        // --- HEADER: System Title and Description ---
        Panel headerPanel = new Panel(new GridLayout(2, 1));
        headerPanel.setBackground(AppStyles.PRIMARY_COLOR);

        Label titleLabel = new Label("Skill Quest- Examination Platform", Label.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        Label descLabel = new Label("Sharpen Skills, Master Concepts.", Label.CENTER);
        descLabel.setFont(new Font("SansSerif", Font.ITALIC, 18));
        descLabel.setForeground(Color.WHITE);
        headerPanel.add(descLabel);

        add(headerPanel, BorderLayout.NORTH);

        // --- MAIN LOGIN PANEL ---
        StyledPanel contentPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 16);
        contentPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(18, 18, 18, 18);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Login Heading
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        Label loginLabel = new Label("User Login", Label.CENTER);
        loginLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        loginLabel.setForeground(AppStyles.PRIMARY_COLOR);
        contentPanel.add(loginLabel, gbc);

        // User Type
        gbc.gridy++;
        gbc.gridwidth = 1;
        Label userTypeLabel = new Label("Login As:");
        userTypeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        contentPanel.add(userTypeLabel, gbc);

        gbc.gridx = 1;
        userTypeChoice = new Choice();
        userTypeChoice.add("Student");
        userTypeChoice.add("Admin");
        userTypeChoice.setFont(new Font("SansSerif", Font.PLAIN, 18));
        contentPanel.add(userTypeChoice, gbc);

        // Username
        gbc.gridx = 0; gbc.gridy++;
        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        contentPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        usernameField = new TextField(18);
        usernameField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        contentPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy++;
        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        contentPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        passwordField = new TextField(18);
        passwordField.setEchoChar('•');
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        contentPanel.add(passwordField, gbc);

        // Buttons
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        gbc.insets = new Insets(28, 18, 8, 18);
        Panel buttonPanel = new Panel(new GridLayout(1, 2, 18, 0));
        loginButton = new ModernButton("Login", AppStyles.PRIMARY_COLOR);
        registerButton = new ModernButton("Register", AppStyles.SUCCESS_COLOR);
        testbtn = new ModernButton("test", AppStyles.SUCCESS_COLOR);
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(testbtn);
        contentPanel.add(buttonPanel, gbc);

        // Center the login panel
        Panel centerPanel = new Panel(new GridBagLayout());
        centerPanel.setBackground(AppStyles.BACKGROUND_COLOR);
        centerPanel.add(contentPanel, new GridBagConstraints());
        add(centerPanel, BorderLayout.CENTER);

        // --- FOOTER ---
        StyledPanel footerPanel = new StyledPanel(AppStyles.BACKGROUND_COLOR, false);
        footerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        Label footerLabel = new Label(" Examination System | Java Project CSE 307");
        footerLabel.setForeground(AppStyles.TEXT_LIGHT_COLOR);
        footerLabel.setFont(AppStyles.SMALL_FONT);
        footerPanel.add(footerLabel);
        add(footerPanel, BorderLayout.SOUTH);

        // --- Event Listeners ---
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> showRegistrationDialog());

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        AppStyles.centerOnScreen(this);
        setVisible(true);
    }

    // --- LOGIN LOGIC ---
    private void login() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String userType = userTypeChoice.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Please enter both username and password");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String table = userType.equals("Admin") ? "admins" : "students";
            String query = "SELECT * FROM " + table + " WHERE username = ? AND password = ?";

            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                if (userType.equals("Admin")) {
                    int adminId = rs.getInt("admin_id");
                    dispose();
                    new AdminDashboard(adminId);
                } else {
                    int studentId = rs.getInt("student_id");
                    String name = rs.getString("name");
                    dispose();
                    new StudentDashboard(studentId, name);
                }
            } else {
                showMessage("Invalid username or password");
            }
        } catch (SQLException ex) {
            showMessage("Database error: " + ex.getMessage());
        }
    }

    // --- MESSAGE DIALOG ---
    private void showMessage(String message) {
        Dialog dialog = new Dialog(this, "Message", true);
        dialog.setBackground(AppStyles.PANEL_COLOR);
        dialog.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));

        Label messageLabel = new Label(message, Label.CENTER);
        AppStyles.styleLabel(messageLabel);
        dialog.add(messageLabel, BorderLayout.CENTER);

        ModernButton okButton = new ModernButton("OK");
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(AppStyles.PANEL_COLOR);
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        okButton.addActionListener(e -> dialog.dispose());

        dialog.setSize(350, 150);
        AppStyles.centerOnScreen(dialog);
        dialog.setVisible(true);
    }

    // --- REGISTRATION DIALOG ---
    private void showRegistrationDialog() {
        Dialog registrationDialog = new Dialog(this, "Student Registration", true);
        registrationDialog.setBackground(AppStyles.BACKGROUND_COLOR);
        registrationDialog.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));

        // Title
        StyledPanel titlePanel = new StyledPanel(AppStyles.PANEL_COLOR, false);
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        Label titleLabel = new Label("Register New Student", Label.CENTER);
        AppStyles.styleTitle(titleLabel);
        titlePanel.add(titleLabel);
        registrationDialog.add(titlePanel, BorderLayout.NORTH);
        
        


        // Form panel
        StyledPanel formPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING);

        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        Label nameLabel = new Label("Name:");
        AppStyles.styleLabel(nameLabel);
        formPanel.add(nameLabel, gbc);
         
        gbc.gridx = 1;
        TextField nameField = new TextField(20);
        AppStyles.styleField(nameField);
        formPanel.add(nameField, gbc);

        // Username
        gbc.gridx = 0; gbc.gridy = 1;
        Label usernameLabel = new Label("Username:");
        AppStyles.styleLabel(usernameLabel);
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        TextField usernameField = new TextField(20);
        AppStyles.styleField(usernameField);
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 2;
        Label passwordLabel = new Label("Password:");
        AppStyles.styleLabel(passwordLabel);
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;

        TextField passwordField = new TextField(20);
        passwordField.setEchoChar('•');
        AppStyles.styleField(passwordField);
        formPanel.add(passwordField, gbc);

        registrationDialog.add(formPanel, BorderLayout.CENTER);

        // Button panel
        StyledPanel buttonPanel = new StyledPanel(AppStyles.PANEL_COLOR, false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, AppStyles.PADDING, AppStyles.PADDING));

        ModernButton registerButton = new ModernButton("Register", AppStyles.SUCCESS_COLOR);
        ModernButton cancelButton = new ModernButton("Cancel", AppStyles.DANGER_COLOR);
        ModernButton testbtn = new ModernButton("testbtn", AppStyles.DANGER_COLOR);


       

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(testbtn);
        registrationDialog.add(buttonPanel, BorderLayout.SOUTH);

        // Event handlers
        testbtn.addActionListener(e->{
            System.out.println("testing the button");
        });
        registerButton.addActionListener(e -> {
            String name = nameField.getText();
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                showMessage("Please fill all fields");
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                String query = "INSERT INTO students (name, username, password) VALUES (?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setString(1, name);
                pstmt.setString(2, username);
                pstmt.setString(3, password);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    showMessage("Registration successful! Please login.");
                    registrationDialog.dispose();
                } else {
                    showMessage("Registration failed. Please try again.");
                }
            } catch (SQLException ex) {
                if (ex.getMessage().contains("Duplicate entry")) {
                    showMessage("Username already exists. Please choose another.");
                } else {
                    showMessage("Database error: " + ex.getMessage());
                }
            }
        });

        cancelButton.addActionListener(e -> registrationDialog.dispose());

        registrationDialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                registrationDialog.dispose();
            }
        });

        registrationDialog.setSize(450, 350);
        AppStyles.centerOnScreen(registrationDialog);
        registrationDialog.setVisible(true);
    }

    public static void main(String[] args) {
        new LoginFrame();
    }
}
