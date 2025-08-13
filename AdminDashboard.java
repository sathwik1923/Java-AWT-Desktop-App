// AdminDashboard.java
import java.awt.*;
import java.awt.event.*;

public class AdminDashboard extends Frame {
    private ModernButton manageTopicsButton, createTestButton, viewResultsButton, logoutButton;
    private int adminId;
    
    public AdminDashboard(int adminId) {
        this.adminId = adminId;
        setTitle("Admin Dashboard");
        setSize(800, 600);
        setBackground(AppStyles.BACKGROUND_COLOR);
        setLayout(new BorderLayout(AppStyles.PADDING, AppStyles.PADDING));
        
        // Header panel
        StyledPanel headerPanel = new StyledPanel(AppStyles.PRIMARY_COLOR, false);
        headerPanel.setLayout(new BorderLayout());
        
        Label titleLabel = new Label("Admin Dashboard", Label.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content panel
        StyledPanel contentPanel = new StyledPanel(AppStyles.PANEL_COLOR, true, 10);
        contentPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING, AppStyles.PADDING);
        
        // Welcome message
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        Label welcomeLabel = new Label("Welcome to the Admin Control Panel", Label.CENTER);
        AppStyles.styleSubtitle(welcomeLabel);
        contentPanel.add(welcomeLabel, gbc);
        
        // Description
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        Label descLabel = new Label("Manage your quiz system from this dashboard", Label.CENTER);
        AppStyles.styleLabel(descLabel);
        contentPanel.add(descLabel, gbc);
        
        // Buttons panel
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(AppStyles.PADDING * 2, AppStyles.PADDING * 3, AppStyles.PADDING * 2, AppStyles.PADDING * 3);
        
        Panel buttonsPanel = new Panel(new GridLayout(4, 1, 0, AppStyles.PADDING * 2));
        
        manageTopicsButton = new ModernButton("Manage Topics");
        createTestButton = new ModernButton("Create Test");
        viewResultsButton = new ModernButton("View Results");
        logoutButton = new ModernButton("Logout", AppStyles.DANGER_COLOR);
        
        // Add icons (simulated with text)
        manageTopicsButton.setLabel("📋 Manage Topics");
        createTestButton.setLabel("✏️ Create Test");
        viewResultsButton.setLabel("📊 View Results");
        logoutButton.setLabel("🚪 Logout");
        
        buttonsPanel.add(manageTopicsButton);
        buttonsPanel.add(createTestButton);
        buttonsPanel.add(viewResultsButton);
        buttonsPanel.add(logoutButton);
        
        contentPanel.add(buttonsPanel, gbc);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Footer panel
        StyledPanel footerPanel = new StyledPanel(AppStyles.BACKGROUND_COLOR, false);
        footerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        Label footerLabel = new Label("Admin Control Panel • " + java.time.LocalDate.now().getYear() + " Quiz System");
        footerLabel.setForeground(AppStyles.TEXT_LIGHT_COLOR);
        footerLabel.setFont(AppStyles.SMALL_FONT);
        footerPanel.add(footerLabel);
        add(footerPanel, BorderLayout.SOUTH);
        
        // Add event listeners
        manageTopicsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new TopicManagement();
            }
        });
        
        createTestButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new TestCreation();
            }
        });
        
        viewResultsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Implement results viewing functionality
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
}
