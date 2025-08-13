// TestInterface.java
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;

public class TestInterface extends Frame implements Runnable {
    // Declare all instance variables
    private int studentId, testId;
    private String testName;
    private int duration; // in minutes
    private int remainingSeconds;
    private Label timerLabel;
    private ModernButton nextButton, prevButton, submitButton;
    private TextArea questionArea;
    private CheckboxGroup optionsGroup;
    private Checkbox optionA, optionB, optionC, optionD;
    private Label questionNumberLabel;
    
    private ArrayList<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private Thread timerThread;
    
    private class Question {
        int id;
        String text;
        String optionA, optionB, optionC, optionD;
        String correctAnswer;
        String selectedAnswer;
        String explanation; // Added field for explanation
        
        public Question(int id, String text, String optionA, String optionB, String optionC, String optionD, String correctAnswer, String explanation) {
            this.id = id;
            this.text = text;
            this.optionA = optionA;
            this.optionB = optionB;
            this.optionC = optionC;
            this.optionD = optionD;
            this.correctAnswer = correctAnswer;
            this.selectedAnswer = null;
            this.explanation = explanation;
        }
    }
    
    public TestInterface(int studentId, int testId, String testName, int duration) {
        this.studentId = studentId;
        this.testId = testId;
        this.testName = testName;
        this.duration = duration;
        this.remainingSeconds = duration * 60;
        
        setTitle("Test: " + testName);
        setSize(900, 700);
        setBackground(AppStyles.BACKGROUND_COLOR);
        setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        // Header panel with test info and timer
        StyledPanel headerPanel = new StyledPanel(AppStyles.PRIMARY_COLOR, false);
        headerPanel.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        Label testTitleLabel = new Label("Test: " + testName);
        testTitleLabel.setForeground(Color.WHITE);
        testTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        headerPanel.add(testTitleLabel, BorderLayout.WEST);
        
        timerLabel = new Label("Time Remaining: " + formatTime(remainingSeconds));
        timerLabel.setForeground(Color.WHITE);
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        headerPanel.add(timerLabel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content panel
        StyledPanel contentPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        contentPanel.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        // Question number panel
        StyledPanel questionNumberPanel = new StyledPanel(AppStyles.PANEL_COLOR, false);
        questionNumberPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        
        questionNumberLabel = new Label("Question 1 of 0");
        questionNumberLabel.setFont(AppStyles.SUBTITLE_FONT);
        questionNumberLabel.setForeground(AppStyles.PRIMARY_COLOR);
        questionNumberPanel.add(questionNumberLabel);
        
        contentPanel.add(questionNumberPanel, BorderLayout.NORTH);
        
        // Question panel
        StyledPanel questionPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 5);
        questionPanel.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        questionArea = new TextArea();
        questionArea.setEditable(false);
        questionArea.setBackground(Color.WHITE);
        questionArea.setForeground(AppStyles.TEXT_COLOR);
        questionArea.setFont(new Font("SansSerif", Font.BOLD, 16));
        questionPanel.add(questionArea, BorderLayout.CENTER);
        
        contentPanel.add(questionPanel, BorderLayout.CENTER);
        
        // Options panel
        StyledPanel optionsPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 5);
        optionsPanel.setLayout(new GridLayout(4, 1, AppStyles.PADDING, AppStyles.PADDING));
        
        optionsGroup = new CheckboxGroup();
        
        optionA = new Checkbox("A", optionsGroup, false);
        optionA.setFont(AppStyles.REGULAR_FONT);
        optionA.setForeground(AppStyles.TEXT_COLOR);
        
        optionB = new Checkbox("B", optionsGroup, false);
        optionB.setFont(AppStyles.REGULAR_FONT);
        optionB.setForeground(AppStyles.TEXT_COLOR);
        
        optionC = new Checkbox("C", optionsGroup, false);
        optionC.setFont(AppStyles.REGULAR_FONT);
        optionC.setForeground(AppStyles.TEXT_COLOR);
        
        optionD = new Checkbox("D", optionsGroup, false);
        optionD.setFont(AppStyles.REGULAR_FONT);
        optionD.setForeground(AppStyles.TEXT_COLOR);
        
        optionsPanel.add(optionA);
        optionsPanel.add(optionB);
        optionsPanel.add(optionC);
        optionsPanel.add(optionD);
        
        contentPanel.add(optionsPanel, BorderLayout.SOUTH);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Navigation panel
        StyledPanel navPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        navPanel.setLayout(new FlowLayout(FlowLayout.CENTER, AppStyles.PADDING * 2, AppStyles.PADDING));
        
        prevButton = new ModernButton("◀ Previous", AppStyles.SECONDARY_COLOR);
        nextButton = new ModernButton("Next ▶", AppStyles.SECONDARY_COLOR);
        submitButton = new ModernButton("Submit Test", AppStyles.SUCCESS_COLOR);
        
        navPanel.add(prevButton);
        navPanel.add(nextButton);
        navPanel.add(submitButton);
        
        add(navPanel, BorderLayout.SOUTH);
        
        // Load questions
        loadQuestions();
        
        // Add event listeners
        prevButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveCurrentAnswer();
                if (currentQuestionIndex > 0) {
                    currentQuestionIndex--;
                    displayQuestion();
                }
            }
        });
        
        nextButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveCurrentAnswer();
                if (currentQuestionIndex < questions.size() - 1) {
                    currentQuestionIndex++;
                    displayQuestion();
                }
            }
        });
        
        submitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveCurrentAnswer();
                
                // Confirm before submitting
                Dialog confirmDialog = new Dialog(TestInterface.this, "Confirm Submission", true);
                confirmDialog.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
                confirmDialog.setBackground(AppStyles.PANEL_COLOR);
                
                Label confirmLabel = new Label("Are you sure you want to submit your test?", Label.CENTER);
                AppStyles.styleLabel(confirmLabel);
                confirmDialog.add(confirmLabel, BorderLayout.CENTER);
                
                Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER, AppStyles.PADDING, AppStyles.PADDING));
                buttonPanel.setBackground(AppStyles.PANEL_COLOR);
                
                ModernButton yesButton = new ModernButton("Yes, Submit", AppStyles.SUCCESS_COLOR);
                ModernButton noButton = new ModernButton("No, Continue", AppStyles.DANGER_COLOR);
                
                buttonPanel.add(yesButton);
                buttonPanel.add(noButton);
                confirmDialog.add(buttonPanel, BorderLayout.SOUTH);
                
                yesButton.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        confirmDialog.dispose();
                        submitTest();
                    }
                });
                
                noButton.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        confirmDialog.dispose();
                    }
                });
                
                confirmDialog.setSize(400, 150);
                AppStyles.centerOnScreen(confirmDialog);
                confirmDialog.setVisible(true);
            }
        });
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                if (timerThread != null) {
                    timerThread.interrupt();
                }
                dispose();
            }
        });
        
        // Center the frame on screen
        AppStyles.centerOnScreen(this);
        
        // Start timer
        timerThread = new Thread(this);
        timerThread.start();
        
        setVisible(true);
    }
    
    // Implement the required run() method for Runnable interface
    @Override
    public void run() {
        while (remainingSeconds > 0 && !Thread.interrupted()) {
            try {
                Thread.sleep(1000);
                remainingSeconds--;
                timerLabel.setText("Time Remaining: " + formatTime(remainingSeconds));
                
                // Change timer color to red when less than 5 minutes remaining
                if (remainingSeconds <= 300) {
                    timerLabel.setForeground(Color.RED);
                }
            } catch (InterruptedException e) {
                return;
            }
        }
        
        if (remainingSeconds <= 0) {
            submitTest(); // Auto-submit when time runs out
        }
    }
    
    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
    
    private void loadQuestions() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Updated query to include explanation field
            String query = "SELECT question_id, question_text, option_a, option_b, option_c, option_d, correct_answer, explanation " +
                           "FROM questions WHERE test_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, testId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int questionId = rs.getInt("question_id");
                String questionText = rs.getString("question_text");
                String optionA = rs.getString("option_a");
                String optionB = rs.getString("option_b");
                String optionC = rs.getString("option_c");
                String optionD = rs.getString("option_d");
                String correctAnswer = rs.getString("correct_answer");
                String explanation = rs.getString("explanation"); // Get explanation
                
                questions.add(new Question(questionId, questionText, optionA, optionB, optionC, optionD, correctAnswer, explanation));
            }
            
            if (!questions.isEmpty()) {
                questionNumberLabel.setText("Question 1 of " + questions.size());
                displayQuestion();
            } else {
                showMessage("No questions found for this test");
                dispose();
            }
        } catch (SQLException ex) {
            showMessage("Error loading questions: " + ex.getMessage());
        }
    }
    
    private void displayQuestion() {
        if (currentQuestionIndex >= 0 && currentQuestionIndex < questions.size()) {
            Question q = questions.get(currentQuestionIndex);
            questionNumberLabel.setText("Question " + (currentQuestionIndex + 1) + " of " + questions.size());
            questionArea.setText(q.text);
            
            optionA.setLabel("A: " + q.optionA);
            optionB.setLabel("B: " + q.optionB);
            optionC.setLabel("C: " + q.optionC);
            optionD.setLabel("D: " + q.optionD);
            
            // Set the selected option if previously answered
            if (q.selectedAnswer != null) {
                switch (q.selectedAnswer) {
                    case "A": optionsGroup.setSelectedCheckbox(optionA); break;
                    case "B": optionsGroup.setSelectedCheckbox(optionB); break;
                    case "C": optionsGroup.setSelectedCheckbox(optionC); break;
                    case "D": optionsGroup.setSelectedCheckbox(optionD); break;
                    default: optionsGroup.setSelectedCheckbox(null);
                }
            } else {
                optionsGroup.setSelectedCheckbox(null);
            }
        }
    }
    
    private void saveCurrentAnswer() {
        if (currentQuestionIndex >= 0 && currentQuestionIndex < questions.size()) {
            Question q = questions.get(currentQuestionIndex);
            
            if (optionsGroup.getSelectedCheckbox() == optionA) {
                q.selectedAnswer = "A";
            } else if (optionsGroup.getSelectedCheckbox() == optionB) {
                q.selectedAnswer = "B";
            } else if (optionsGroup.getSelectedCheckbox() == optionC) {
                q.selectedAnswer = "C";
            } else if (optionsGroup.getSelectedCheckbox() == optionD) {
                q.selectedAnswer = "D";
            }
        }
    }
    
    private void submitTest() {
        if (timerThread != null) {
            timerThread.interrupt();
        }
        
        // Calculate score
        int score = 0;
        for (Question q : questions) {
            if (q.selectedAnswer != null && q.selectedAnswer.equals(q.correctAnswer)) {
                score++;
            }
        }
        
        // Save result to database
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO results (student_id, test_id, score, total_questions) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, testId);
            pstmt.setInt(3, score);
            pstmt.setInt(4, questions.size());
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                showResultDialog(score, questions.size());
                dispose();
                new StudentDashboard(studentId, ""); // Reload dashboard
            } else {
                showMessage("Failed to save test result");
            }
        } catch (SQLException ex) {
            showMessage("Error saving result: " + ex.getMessage());
        }
    }
    
    private void showResultDialog(int score, int totalQuestions) {
        Dialog dialog = new Dialog(this, "Test Result", true);
        dialog.setBackground(AppStyles.PANEL_COLOR);
        dialog.setSize(600, 450);
        dialog.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        // Calculate percentage
        double percentage = (double) score / totalQuestions * 100;
        
        // Result header
        StyledPanel headerPanel = new StyledPanel(AppStyles.PRIMARY_COLOR, false);
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        Label resultLabel = new Label("Your Test Results", Label.CENTER);
        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        resultLabel.setForeground(Color.WHITE);
        headerPanel.add(resultLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);
        
        // Result content
        StyledPanel contentPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        contentPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING);
        
        // Score
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        Label scoreLabel = new Label("Score: " + score + " out of " + totalQuestions, Label.CENTER);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        scoreLabel.setForeground(AppStyles.TEXT_COLOR);
        contentPanel.add(scoreLabel, gbc);
        
        // Percentage
        gbc.gridx = 0;
        gbc.gridy = 1;
        Label percentageLabel = new Label("Percentage: " + Math.round(percentage) + "%", Label.CENTER);
        percentageLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        percentageLabel.setForeground(AppStyles.TEXT_COLOR);
        contentPanel.add(percentageLabel, gbc);
        
        // Performance message
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(AppStyles.PADDING * 2, AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING);
        
        String performanceMessage;
        Color performanceColor;
        
        if (percentage >= 80) {
            performanceMessage = "Excellent performance! 🎉";
            performanceColor = AppStyles.SUCCESS_COLOR;
        } else if (percentage >= 60) {
            performanceMessage = "Good job! 👍";
            performanceColor = AppStyles.SECONDARY_COLOR;
        } else if (percentage >= 40) {
            performanceMessage = "You passed, but there's room for improvement. 📚";
            performanceColor = AppStyles.WARNING_COLOR;
        } else {
            performanceMessage = "You need to study more. 📖";
            performanceColor = AppStyles.DANGER_COLOR;
        }
        
        Label performanceLabel = new Label(performanceMessage, Label.CENTER);
        performanceLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        performanceLabel.setForeground(performanceColor);
        contentPanel.add(performanceLabel, gbc);
        
        dialog.add(contentPanel, BorderLayout.CENTER);
        
        // Button panel
        StyledPanel buttonPanel = new StyledPanel(AppStyles.PANEL_COLOR, false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        
        // Add View Analysis button
        ModernButton analysisButton = new ModernButton("View Analysis", AppStyles.SECONDARY_COLOR);
        ModernButton closeButton = new ModernButton("Close");
        
        buttonPanel.add(analysisButton);
        buttonPanel.add(closeButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add action listener for analysis button
        analysisButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showTestAnalysis();
            }
        });
        
        closeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        dialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dialog.dispose();
            }
        });
        
        // Center the dialog
        AppStyles.centerOnScreen(dialog);
        
        dialog.setVisible(true);
    }
    
    // New method to show test analysis with explanations
    private void showTestAnalysis() {
        Dialog dialog = new Dialog(this, "Test Analysis", true);
        dialog.setBackground(AppStyles.PANEL_COLOR);
        dialog.setSize(800, 600);
        dialog.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        // Header panel
        StyledPanel headerPanel = new StyledPanel(AppStyles.PRIMARY_COLOR, false);
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        Label titleLabel = new Label("Test Analysis: " + testName, Label.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);
        
        // Create a panel for the analysis content with scrolling
        Panel contentWrapper = new Panel(new BorderLayout());
        
        // Create a panel to hold all question analyses
        Panel analysisPanel = new Panel();
        analysisPanel.setLayout(new GridLayout(questions.size(), 1, 0, AppStyles.PADDING));
        
        // Add each question analysis
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            
            StyledPanel questionPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
            questionPanel.setLayout(new GridLayout(7, 1));
            
            // Question number and text
            Label questionLabel = new Label("Question " + (i + 1) + ": " + q.text);
            questionLabel.setFont(AppStyles.SUBTITLE_FONT);
            questionPanel.add(questionLabel);
            
            // Options with highlighting
            String selectedOption = q.selectedAnswer != null ? q.selectedAnswer : "None";
            
            Label optionALabel = new Label("A: " + q.optionA);
            if ("A".equals(q.correctAnswer)) {
                optionALabel.setForeground(AppStyles.SUCCESS_COLOR);
            } else if ("A".equals(selectedOption) && !selectedOption.equals(q.correctAnswer)) {
                optionALabel.setForeground(AppStyles.DANGER_COLOR);
            }
            questionPanel.add(optionALabel);
            
            Label optionBLabel = new Label("B: " + q.optionB);
            if ("B".equals(q.correctAnswer)) {
                optionBLabel.setForeground(AppStyles.SUCCESS_COLOR);
            } else if ("B".equals(selectedOption) && !selectedOption.equals(q.correctAnswer)) {
                optionBLabel.setForeground(AppStyles.DANGER_COLOR);
            }
            questionPanel.add(optionBLabel);
            
            Label optionCLabel = new Label("C: " + q.optionC);
            if ("C".equals(q.correctAnswer)) {
                optionCLabel.setForeground(AppStyles.SUCCESS_COLOR);
            } else if ("C".equals(selectedOption) && !selectedOption.equals(q.correctAnswer)) {
                optionCLabel.setForeground(AppStyles.DANGER_COLOR);
            }
            questionPanel.add(optionCLabel);
            
            Label optionDLabel = new Label("D: " + q.optionD);
            if ("D".equals(q.correctAnswer)) {
                optionDLabel.setForeground(AppStyles.SUCCESS_COLOR);
            } else if ("D".equals(selectedOption) && !selectedOption.equals(q.correctAnswer)) {
                optionDLabel.setForeground(AppStyles.DANGER_COLOR);
            }
            questionPanel.add(optionDLabel);
            
            // Result and explanation
            Label resultLabel = new Label("Your answer: " + selectedOption + " | Correct answer: " + q.correctAnswer);
            resultLabel.setFont(AppStyles.REGULAR_FONT);
            questionPanel.add(resultLabel);
            
            if (q.explanation != null && !q.explanation.isEmpty()) {
                Label explanationLabel = new Label("Explanation: " + q.explanation);
                explanationLabel.setFont(AppStyles.REGULAR_FONT);
                questionPanel.add(explanationLabel);
            }
            
            analysisPanel.add(questionPanel);
        }
        
        // Add scrolling capability
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.add(analysisPanel);
        contentWrapper.add(scrollPane, BorderLayout.CENTER);
        
        dialog.add(contentWrapper, BorderLayout.CENTER);
        
        // Button panel
        StyledPanel buttonPanel = new StyledPanel(AppStyles.PANEL_COLOR, false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        ModernButton closeButton = new ModernButton("Close");
        buttonPanel.add(closeButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        closeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        AppStyles.centerOnScreen(dialog);
        dialog.setVisible(true);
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
