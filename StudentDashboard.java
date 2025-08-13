// StudentDashboard.java
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class StudentDashboard extends Frame {
    private int studentId;
    private String studentName;
    private List topicsList, testsList;
    private ModernButton viewTestButton, viewResultsButton, logoutButton;
    private Vector<Integer> topicIds, testIds;
    
    public StudentDashboard(int studentId, String studentName) {
        this.studentId = studentId;
        this.studentName = studentName;
        
        setTitle("Student Dashboard");
        setSize(900, 650);
        setBackground(AppStyles.BACKGROUND_COLOR);
        setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        // Header panel
        StyledPanel headerPanel = new StyledPanel(AppStyles.PRIMARY_COLOR, false);
        headerPanel.setLayout(new BorderLayout());
        
        Label titleLabel = new Label("Student Dashboard", Label.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Welcome panel
        StyledPanel welcomePanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        welcomePanel.setLayout(new FlowLayout(FlowLayout.LEFT, AppStyles.PADDING, AppStyles.PADDING));
        
        Label welcomeLabel = new Label("Welcome, " + studentName + "!");
        AppStyles.styleSubtitle(welcomeLabel);
        welcomePanel.add(welcomeLabel);
        
        add(welcomePanel, BorderLayout.NORTH);
        
        // Center panel with two lists
        StyledPanel centerPanel = new StyledPanel(AppStyles.BACKGROUND_COLOR, false);
        centerPanel.setLayout(new GridLayout(1, 2, AppStyles.PADDING, 0));
        
        // Topics list panel
        StyledPanel topicsPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        topicsPanel.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        Label topicsLabel = new Label("Available Topics", Label.CENTER);
        AppStyles.styleSubtitle(topicsLabel);
        topicsPanel.add(topicsLabel, BorderLayout.NORTH);
        
        topicsList = new List();
        AppStyles.styleList(topicsList);
        topicsPanel.add(topicsList, BorderLayout.CENTER);
        
        centerPanel.add(topicsPanel);
        
        // Tests list panel
        StyledPanel testsPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        testsPanel.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        Label testsLabel = new Label("Available Tests", Label.CENTER);
        AppStyles.styleSubtitle(testsLabel);
        testsPanel.add(testsLabel, BorderLayout.NORTH);
        
        testsList = new List();
        AppStyles.styleList(testsList);
        testsPanel.add(testsList, BorderLayout.CENTER);
        
        centerPanel.add(testsPanel);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Button panel
        StyledPanel buttonPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, AppStyles.PADDING * 2, AppStyles.PADDING));
        
        viewTestButton = new ModernButton("View Test Details", AppStyles.SUCCESS_COLOR);
        viewResultsButton = new ModernButton("View My Results", AppStyles.SECONDARY_COLOR);
        logoutButton = new ModernButton("Logout", AppStyles.DANGER_COLOR);
        
        // Add icons (simulated with text)
        viewTestButton.setLabel("✅ View Test Details");
        viewResultsButton.setLabel("📊 View My Results");
        logoutButton.setLabel("🚪 Logout");
        
        buttonPanel.add(viewTestButton);
        buttonPanel.add(viewResultsButton);
        buttonPanel.add(logoutButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Load topics
        topicIds = new Vector<>();
        testIds = new Vector<>();
        loadTopics();
        
        // Add event listeners
        topicsList.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int selectedIndex = topicsList.getSelectedIndex();
                    if (selectedIndex != -1 && !topicIds.isEmpty()) {
                        loadTests(topicIds.get(selectedIndex));
                    }
                }
            }
        });
        
        viewTestButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showTestDetails();
            }
        });
        
        viewResultsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewResults();
            }
        });
        
        logoutButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new LoginFrame();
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
        topicsList.removeAll();
        topicIds.clear();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT topic_id, topic_name FROM topics";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                int topicId = rs.getInt("topic_id");
                String topicName = rs.getString("topic_name");
                
                topicsList.add(topicName);
                topicIds.add(topicId);
            }
        } catch (SQLException ex) {
            showMessage("Error loading topics: " + ex.getMessage());
        }
    }
    
    private void loadTests(int topicId) {
        testsList.removeAll();
        testIds.clear();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Get tests that are active, within date range, and not already taken by this student
            String query = "SELECT t.test_id, t.test_name, t.description, t.duration, t.start_date, t.end_date " +
                           "FROM tests t " +
                           "LEFT JOIN results r ON t.test_id = r.test_id AND r.student_id = ? " +
                           "WHERE t.topic_id = ? AND t.is_active = TRUE AND r.result_id IS NULL " +
                           "AND (t.start_date IS NULL OR t.start_date <= NOW()) " +
                           "AND (t.end_date IS NULL OR t.end_date >= NOW())";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, topicId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int testId = rs.getInt("test_id");
                String testName = rs.getString("test_name");
                int duration = rs.getInt("duration");
                
                testsList.add(testName + " (" + duration + " minutes)");
                testIds.add(testId);
            }
        } catch (SQLException ex) {
            showMessage("Error loading tests: " + ex.getMessage());
        }
    }
    
    private void showTestDetails() {
        int selectedIndex = testsList.getSelectedIndex();
        if (selectedIndex == -1 || testIds.isEmpty()) {
            showMessage("Please select a test");
            return;
        }
        
        int testId = testIds.get(selectedIndex);
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT test_name, description, duration, start_date, end_date FROM tests WHERE test_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, testId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String testName = rs.getString("test_name");
                String description = rs.getString("description");
                int duration = rs.getInt("duration");
                Timestamp startDate = rs.getTimestamp("start_date");
                Timestamp endDate = rs.getTimestamp("end_date");
                
                Dialog dialog = new Dialog(this, "Test Details", true);
                dialog.setBackground(AppStyles.PANEL_COLOR);
                dialog.setSize(500, 350);
                dialog.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
                
                StyledPanel headerPanel = new StyledPanel(AppStyles.PRIMARY_COLOR, false);
                headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
                Label titleLabel = new Label(testName, Label.CENTER);
                titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
                titleLabel.setForeground(Color.WHITE);
                headerPanel.add(titleLabel);
                dialog.add(headerPanel, BorderLayout.NORTH);
                
                StyledPanel contentPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
                contentPanel.setLayout(new GridLayout(4, 1, AppStyles.PADDING, AppStyles.PADDING));
                
                if (description != null && !description.isEmpty()) {
                    Label descLabel = new Label("Description: " + description);
                    AppStyles.styleLabel(descLabel);
                    contentPanel.add(descLabel);
                }
                
                Label durationLabel = new Label("Duration: " + duration + " minutes");
                AppStyles.styleLabel(durationLabel);
                contentPanel.add(durationLabel);
                
                if (startDate != null) {
                    Label startLabel = new Label("Available from: " + startDate.toString());
                    AppStyles.styleLabel(startLabel);
                    contentPanel.add(startLabel);
                }
                
                if (endDate != null) {
                    Label endLabel = new Label("Available until: " + endDate.toString());
                    AppStyles.styleLabel(endLabel);
                    contentPanel.add(endLabel);
                }
                
                dialog.add(contentPanel, BorderLayout.CENTER);
                
                StyledPanel buttonPanel = new StyledPanel(AppStyles.PANEL_COLOR, false);
                buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
                
                ModernButton startButton = new ModernButton("Start Test", AppStyles.SUCCESS_COLOR);
                ModernButton closeButton = new ModernButton("Close");
                
                buttonPanel.add(startButton);
                buttonPanel.add(closeButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                
                startButton.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        dialog.dispose();
                        startTest(testId, testName, duration);
                    }
                });
                
                closeButton.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        dialog.dispose();
                    }
                });
                
                AppStyles.centerOnScreen(dialog);
                dialog.setVisible(true);
            }
        } catch (SQLException ex) {
            showMessage("Error loading test details: " + ex.getMessage());
        }
    }
    
    private void startTest(int testId, String testName, int duration) {
        dispose();
        new TestInterface(studentId, testId, testName, duration);
    }
    
    private boolean isTestAvailable(int testId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT is_active, start_date, end_date FROM tests WHERE test_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, testId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                boolean isActive = rs.getBoolean("is_active");
                Timestamp startDate = rs.getTimestamp("start_date");
                Timestamp endDate = rs.getTimestamp("end_date");
                Timestamp currentTime = new Timestamp(System.currentTimeMillis());
                
                if (!isActive) {
                    return false;
                }
                
                if (startDate != null && currentTime.before(startDate)) {
                    return false;
                }
                
                if (endDate != null && currentTime.after(endDate)) {
                    return false;
                }
                
                return true;
            }
            return false;
        } catch (SQLException ex) {
            showMessage("Error checking test availability: " + ex.getMessage());
            return false;
        }
    }
    
    private void viewResults() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT r.result_id, t.test_name, r.score, r.total_questions, r.date_taken " +
                           "FROM results r " +
                           "JOIN tests t ON r.test_id = t.test_id " +
                           "WHERE r.student_id = ? " +
                           "ORDER BY r.date_taken DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, studentId);
            
            ResultSet rs = pstmt.executeQuery();
            
            StringBuilder results = new StringBuilder();
            boolean hasResults = false;
            
            while (rs.next()) {
                hasResults = true;
                String testName = rs.getString("test_name");
                int score = rs.getInt("score");
                int totalQuestions = rs.getInt("total_questions");
                String dateTaken = rs.getTimestamp("date_taken").toString();
                
                results.append(testName).append(": ")
                       .append(score).append("/").append(totalQuestions)
                       .append(" (").append(Math.round((double)score/totalQuestions*100)).append("%) ")
                       .append("on ").append(dateTaken)
                       .append("\n\n");
            }
            
            if (hasResults) {
                showResultsDialog(results.toString());
            } else {
                showMessage("You haven't taken any tests yet");
            }
        } catch (SQLException ex) {
            showMessage("Error loading results: " + ex.getMessage());
        }
    }
    
    private void showResultsDialog(String resultsText) {
        Dialog dialog = new Dialog(this, "Your Test Results", true);
        dialog.setSize(600, 450);
        dialog.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        dialog.setBackground(AppStyles.PANEL_COLOR);
        
        // Title panel
        StyledPanel titlePanel = new StyledPanel(AppStyles.PRIMARY_COLOR, false);
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        
        Label titleLabel = new Label("Your Test Results", Label.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        dialog.add(titlePanel, BorderLayout.NORTH);
        
        // Results panel
        StyledPanel resultsPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        resultsPanel.setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        TextArea textArea = new TextArea(resultsText);
        textArea.setEditable(false);
        AppStyles.styleTextArea(textArea);
        resultsPanel.add(textArea, BorderLayout.CENTER);
        
        dialog.add(resultsPanel, BorderLayout.CENTER);
        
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
        
        dialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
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
