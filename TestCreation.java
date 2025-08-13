// TestCreation.java
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class TestCreation extends Frame {
    private Choice topicChoice;
    private TextField testNameField, durationField, startDateField, endDateField;
    private TextArea descriptionArea;
    private ModernButton createButton, backButton;
    private Vector<Integer> topicIds;
    
    public TestCreation() {
        setTitle("Create Test");
        setSize(700, 500);
        setBackground(AppStyles.BACKGROUND_COLOR);
        setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        // Header panel
        StyledPanel headerPanel = new StyledPanel(AppStyles.PRIMARY_COLOR, false);
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        Label titleLabel = new Label("Create New Test", Label.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);
        
        // Main form panel
        StyledPanel formPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING);
        
        // Topic selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        Label topicLabel = new Label("Select Topic:");
        AppStyles.styleLabel(topicLabel);
        formPanel.add(topicLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        topicChoice = new Choice();
        AppStyles.styleChoice(topicChoice);
        formPanel.add(topicChoice, gbc);
        
        // Test name
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        Label testNameLabel = new Label("Test Name:");
        AppStyles.styleLabel(testNameLabel);
        formPanel.add(testNameLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        testNameField = new TextField();
        AppStyles.styleField(testNameField);
        formPanel.add(testNameField, gbc);
        
        // Description
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        Label descriptionLabel = new Label("Description:");
        AppStyles.styleLabel(descriptionLabel);
        formPanel.add(descriptionLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        descriptionArea = new TextArea(3, 30);
        AppStyles.styleTextArea(descriptionArea);
        formPanel.add(descriptionArea, gbc);
        
        // Duration
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.0;
        Label durationLabel = new Label("Duration (minutes):");
        AppStyles.styleLabel(durationLabel);
        formPanel.add(durationLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        durationField = new TextField();
        AppStyles.styleField(durationField);
        formPanel.add(durationField, gbc);
        
        // Start Date
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.0;
        Label startDateLabel = new Label("Start Date (yyyy-MM-dd HH:mm):");
        AppStyles.styleLabel(startDateLabel);
        formPanel.add(startDateLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        startDateField = new TextField();
        AppStyles.styleField(startDateField);
        formPanel.add(startDateField, gbc);
        
        // End Date
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0.0;
        Label endDateLabel = new Label("End Date (yyyy-MM-dd HH:mm):");
        AppStyles.styleLabel(endDateLabel);
        formPanel.add(endDateLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.weightx = 1.0;
        endDateField = new TextField();
        AppStyles.styleField(endDateField);
        formPanel.add(endDateField, gbc);
        
        add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        StyledPanel buttonPanel = new StyledPanel(AppStyles.PANEL_COLOR, false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, AppStyles.PADDING, AppStyles.PADDING));
        
        createButton = new ModernButton("Create Test & Add Questions", AppStyles.SUCCESS_COLOR);
        backButton = new ModernButton("Back to Dashboard");
        
        buttonPanel.add(createButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Load topics
        loadTopics();
        
        // Add event listeners
        createButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                createTest();
            }
        });
        
        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });
        
        // Center the frame on screen
        AppStyles.centerOnScreen(this);
        
        setVisible(true);
    }
    
    private void loadTopics() {
        topicIds = new Vector<>();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT topic_id, topic_name FROM topics";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                int topicId = rs.getInt("topic_id");
                String topicName = rs.getString("topic_name");
                
                topicChoice.add(topicName);
                topicIds.add(topicId);
            }
        } catch (SQLException ex) {
            showMessage("Error loading topics: " + ex.getMessage());
        }
    }
    
    private void createTest() {
        int selectedIndex = topicChoice.getSelectedIndex();
        if (selectedIndex == -1 || topicIds.isEmpty()) {
            showMessage("Please select a topic");
            return;
        }
        
        String testName = testNameField.getText();
        String description = descriptionArea.getText();
        String durationStr = durationField.getText();
        String startDateStr = startDateField.getText();
        String endDateStr = endDateField.getText();
        
        if (testName.isEmpty() || durationStr.isEmpty()) {
            showMessage("Test name and duration are required");
            return;
        }
        
        int duration;
        try {
            duration = Integer.parseInt(durationStr);
            if (duration <= 0) {
                showMessage("Duration must be a positive number");
                return;
            }
        } catch (NumberFormatException ex) {
            showMessage("Duration must be a valid number");
            return;
        }
        
        // Validate dates if provided
        if (!startDateStr.isEmpty() && !endDateStr.isEmpty()) {
            try {
                java.sql.Timestamp startDate = java.sql.Timestamp.valueOf(startDateStr + ":00");
                java.sql.Timestamp endDate = java.sql.Timestamp.valueOf(endDateStr + ":00");
                
                if (endDate.before(startDate)) {
                    showMessage("End date must be after start date");
                    return;
                }
            } catch (IllegalArgumentException ex) {
                showMessage("Invalid date format. Use yyyy-MM-dd HH:mm");
                return;
            }
        }
        
        int topicId = topicIds.get(selectedIndex);
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO tests (topic_id, test_name, description, duration, start_date, end_date) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, topicId);
            pstmt.setString(2, testName);
            pstmt.setString(3, description);
            pstmt.setInt(4, duration);
            
            if (!startDateStr.isEmpty()) {
                pstmt.setTimestamp(5, java.sql.Timestamp.valueOf(startDateStr + ":00"));
            } else {
                pstmt.setNull(5, java.sql.Types.TIMESTAMP);
            }
            
            if (!endDateStr.isEmpty()) {
                pstmt.setTimestamp(6, java.sql.Timestamp.valueOf(endDateStr + ":00"));
            } else {
                pstmt.setNull(6, java.sql.Types.TIMESTAMP);
            }
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int testId = rs.getInt(1);
                    showMessage("Test created successfully. Now add questions.");
                    dispose();
                    new QuestionCreation(testId, testName);
                }
            } else {
                showMessage("Failed to create test");
            }
        } catch (SQLException ex) {
            showMessage("Error creating test: " + ex.getMessage());
        }
    }
    
    private void showMessage(String message) {
        Dialog dialog = new Dialog(this, "Message", true);
        dialog.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        dialog.setBackground(AppStyles.PANEL_COLOR);
        
        Label messageLabel = new Label(message, Label.CENTER);
        AppStyles.styleLabel(messageLabel);
        dialog.add(messageLabel, BorderLayout.CENTER);
        
        ModernButton okButton = new ModernButton("OK");
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(AppStyles.PANEL_COLOR);
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        dialog.setSize(350, 150);
        AppStyles.centerOnScreen(dialog);
        dialog.setVisible(true);
    }
}
