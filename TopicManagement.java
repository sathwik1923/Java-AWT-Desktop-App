// TopicManagement.java
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class TopicManagement extends Frame {
    private TextField topicNameField, descriptionField;
    private Button addButton, deleteButton, backButton;
    private List topicsList;
    private Vector<Integer> topicIds;
    
    public TopicManagement() {
        setTitle("Topic Management");
        setSize(600, 500);
        setLayout(new BorderLayout(10, 10));
        
        // Form panel for adding topics
        Panel formPanel = new Panel(new GridLayout(3, 2, 5, 5));
        formPanel.add(new Label("Topic Name:"));
        topicNameField = new TextField();
        formPanel.add(topicNameField);
        
        formPanel.add(new Label("Description:"));
        descriptionField = new TextField();
        formPanel.add(descriptionField);
        
        addButton = new Button("Add Topic");
        formPanel.add(addButton);
        
        deleteButton = new Button("Delete Selected Topic");
        formPanel.add(deleteButton);
        
        add(formPanel, BorderLayout.NORTH);
        
        // List of topics
        topicsList = new List();
        add(topicsList, BorderLayout.CENTER);
        
        // Back button
        backButton = new Button("Back to Dashboard");
        add(backButton, BorderLayout.SOUTH);
        
        // Load topics
        loadTopics();
        
        // Add event listeners
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addTopic();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteTopic();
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
        
        setVisible(true);
    }
    
    private void loadTopics() {
        topicsList.removeAll();
        topicIds = new Vector<>();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT topic_id, topic_name, description FROM topics";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                int topicId = rs.getInt("topic_id");
                String topicName = rs.getString("topic_name");
                String description = rs.getString("description");
                
                topicsList.add(topicName + " - " + description);
                topicIds.add(topicId);
            }
        } catch (SQLException ex) {
            showMessage("Error loading topics: " + ex.getMessage());
        }
    }
    
    private void addTopic() {
        String topicName = topicNameField.getText();
        String description = descriptionField.getText();
        
        if (topicName.isEmpty()) {
            showMessage("Topic name cannot be empty");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO topics (topic_name, description) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, topicName);
            pstmt.setString(2, description);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                showMessage("Topic added successfully");
                topicNameField.setText("");
                descriptionField.setText("");
                loadTopics();
            } else {
                showMessage("Failed to add topic");
            }
        } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate entry")) {
                showMessage("Topic already exists");
            } else {
                showMessage("Error adding topic: " + ex.getMessage());
            }
        }
    }
    
    private void deleteTopic() {
        int selectedIndex = topicsList.getSelectedIndex();
        if (selectedIndex == -1) {
            showMessage("Please select a topic to delete");
            return;
        }
        
        int topicId = topicIds.get(selectedIndex);
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "DELETE FROM topics WHERE topic_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, topicId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                showMessage("Topic deleted successfully");
                loadTopics();
            } else {
                showMessage("Failed to delete topic");
            }
        } catch (SQLException ex) {
            showMessage("Error deleting topic: " + ex.getMessage());
        }
    }
    
    private void showMessage(String message) {
        Dialog dialog = new Dialog(this, "Message", true);
        dialog.setLayout(new FlowLayout());
        dialog.add(new Label(message));
        Button okButton = new Button("OK");
        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        dialog.add(okButton);
        dialog.setSize(300, 100);
        dialog.setVisible(true);
    }
}
