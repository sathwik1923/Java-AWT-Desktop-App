// QuestionCreation.java
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class QuestionCreation extends Frame {
    private int testId;
    private String testName;
    private TextArea questionTextArea, explanationArea;
    private TextField optionAField, optionBField, optionCField, optionDField;
    private Choice correctAnswerChoice;
    private ModernButton addButton, finishButton;
    private Label questionCountLabel;
    private int questionCount = 0;
    
    public QuestionCreation(int testId, String testName) {
        this.testId = testId;
        this.testName = testName;
        
        setTitle("Add Questions to: " + testName);
        setSize(800, 700);
        setBackground(AppStyles.BACKGROUND_COLOR);
        setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        // Header panel
        StyledPanel headerPanel = new StyledPanel(AppStyles.PRIMARY_COLOR, false);
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        Label titleLabel = new Label("Add Questions to: " + testName, Label.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);
        
        // Info panel
        StyledPanel infoPanel = new StyledPanel(AppStyles.PANEL_COLOR, false);
        infoPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        questionCountLabel = new Label("Questions added: 0");
        questionCountLabel.setFont(AppStyles.SUBTITLE_FONT);
        infoPanel.add(questionCountLabel);
        add(infoPanel, BorderLayout.NORTH);
        
        // Center panel for question form
        StyledPanel centerPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        centerPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING);
        
        // Question text
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        Label questionLabel = new Label("Question:");
        AppStyles.styleLabel(questionLabel);
        centerPanel.add(questionLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        questionTextArea = new TextArea(3, 40);
        AppStyles.styleTextArea(questionTextArea);
        centerPanel.add(questionTextArea, gbc);
        
        // Option A
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        Label optionALabel = new Label("Option A:");
        AppStyles.styleLabel(optionALabel);
        centerPanel.add(optionALabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        optionAField = new TextField();
        AppStyles.styleField(optionAField);
        centerPanel.add(optionAField, gbc);
        
        // Option B
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        Label optionBLabel = new Label("Option B:");
        AppStyles.styleLabel(optionBLabel);
        centerPanel.add(optionBLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        optionBField = new TextField();
        AppStyles.styleField(optionBField);
        centerPanel.add(optionBField, gbc);
        
        // Option C
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.0;
        Label optionCLabel = new Label("Option C:");
        AppStyles.styleLabel(optionCLabel);
        centerPanel.add(optionCLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        optionCField = new TextField();
        AppStyles.styleField(optionCField);
        centerPanel.add(optionCField, gbc);
        
        // Option D
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.0;
        Label optionDLabel = new Label("Option D:");
        AppStyles.styleLabel(optionDLabel);
        centerPanel.add(optionDLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        optionDField = new TextField();
        AppStyles.styleField(optionDField);
        centerPanel.add(optionDField, gbc);
        
        // Correct Answer
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0.0;
        Label correctAnswerLabel = new Label("Correct Answer:");
        AppStyles.styleLabel(correctAnswerLabel);
        centerPanel.add(correctAnswerLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.weightx = 1.0;
        correctAnswerChoice = new Choice();
        correctAnswerChoice.add("A");
        correctAnswerChoice.add("B");
        correctAnswerChoice.add("C");
        correctAnswerChoice.add("D");
        AppStyles.styleChoice(correctAnswerChoice);
        centerPanel.add(correctAnswerChoice, gbc);
        
        // Explanation
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 0.0;
        Label explanationLabel = new Label("Explanation:");
        AppStyles.styleLabel(explanationLabel);
        centerPanel.add(explanationLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.weightx = 1.0;
        explanationArea = new TextArea(3, 40);
        AppStyles.styleTextArea(explanationArea);
        centerPanel.add(explanationArea, gbc);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // South panel for buttons
        StyledPanel southPanel = new StyledPanel(AppStyles.PANEL_COLOR, false);
        southPanel.setLayout(new FlowLayout(FlowLayout.CENTER, AppStyles.PADDING, AppStyles.PADDING));
        
        addButton = new ModernButton("Add Question", AppStyles.PRIMARY_COLOR);
        finishButton = new ModernButton("Finish & Activate Test", AppStyles.SUCCESS_COLOR);
        
        southPanel.add(addButton);
        southPanel.add(finishButton);
        add(southPanel, BorderLayout.SOUTH);
        
        // Get current question count
        loadQuestionCount();
        
        // Add event listeners
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addQuestion();
            }
        });
        
        finishButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                finishTest();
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
    
    private void loadQuestionCount() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT COUNT(*) FROM questions WHERE test_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, testId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                questionCount = rs.getInt(1);
                questionCountLabel.setText("Questions added: " + questionCount);
            }
        } catch (SQLException ex) {
            showMessage("Error loading question count: " + ex.getMessage());
        }
    }
    
    private void addQuestion() {
        String questionText = questionTextArea.getText();
        String optionA = optionAField.getText();
        String optionB = optionBField.getText();
        String optionC = optionCField.getText();
        String optionD = optionDField.getText();
        String correctAnswer = correctAnswerChoice.getSelectedItem();
        String explanation = explanationArea.getText();
        
        if (questionText.isEmpty() || optionA.isEmpty() || optionB.isEmpty() || 
            optionC.isEmpty() || optionD.isEmpty()) {
            showMessage("All fields are required except explanation");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO questions (test_id, question_text, option_a, option_b, option_c, option_d, correct_answer, explanation) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, testId);
            pstmt.setString(2, questionText);
            pstmt.setString(3, optionA);
            pstmt.setString(4, optionB);
            pstmt.setString(5, optionC);
            pstmt.setString(6, optionD);
            pstmt.setString(7, correctAnswer);
            pstmt.setString(8, explanation);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                showMessage("Question added successfully");
                clearFields();
                questionCount++;
                questionCountLabel.setText("Questions added: " + questionCount);
            } else {
                showMessage("Failed to add question");
            }
        } catch (SQLException ex) {
            showMessage("Error adding question: " + ex.getMessage());
        }
    }
    
    private void clearFields() {
        questionTextArea.setText("");
        optionAField.setText("");
        optionBField.setText("");
        optionCField.setText("");
        optionDField.setText("");
        explanationArea.setText("");
        correctAnswerChoice.select(0);
    }
    
    private void finishTest() {
        if (questionCount == 0) {
            showMessage("Please add at least one question before activating the test");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "UPDATE tests SET is_active = TRUE WHERE test_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, testId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                showMessage("Test activated successfully");
                dispose();
            } else {
                showMessage("Failed to activate test");
            }
        } catch (SQLException ex) {
            showMessage("Error activating test: " + ex.getMessage());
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
