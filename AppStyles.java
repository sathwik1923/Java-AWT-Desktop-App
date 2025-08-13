// AppStyles.java
import java.awt.*;

public class AppStyles {
    // Modern color scheme
    public static final Color PRIMARY_COLOR = new Color(41, 128, 185);    // Blue
    public static final Color SECONDARY_COLOR = new Color(52, 152, 219);  // Lighter blue
    public static final Color ACCENT_COLOR = new Color(230, 126, 34);     // Orange
    public static final Color SUCCESS_COLOR = new Color(46, 204, 113);    // Green
    public static final Color DANGER_COLOR = new Color(231, 76, 60);      // Red
    public static final Color WARNING_COLOR = new Color(241, 196, 15);    // Yellow
    public static final Color BACKGROUND_COLOR = new Color(248, 249, 250); // Light gray
    public static final Color PANEL_COLOR = new Color(255, 255, 255);     // White
    public static final Color TEXT_COLOR = new Color(44, 62, 80);         // Dark blue/gray
    public static final Color TEXT_LIGHT_COLOR = new Color(127, 140, 141); // Light gray text

    // Fonts
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.BOLD, 16);
    public static final Font REGULAR_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font SMALL_FONT = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 14);
    
    // Dimensions
    public static final int PADDING = 15;
    public static final int SMALL_PADDING = 8;
    public static final int BUTTON_HEIGHT = 35;
    public static final int FIELD_HEIGHT = 30;
    public static final int BORDER_RADIUS = 5; // Note: AWT doesn't support rounded corners directly
    
    // Apply button styling
    public static void styleButton(Button button) {
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(BUTTON_FONT);
    }
    
    // Apply primary button styling
    public static void stylePrimaryButton(Button button) {
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(BUTTON_FONT);
    }
    
    // Apply secondary button styling
    public static void styleSecondaryButton(Button button) {
        button.setBackground(SECONDARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(BUTTON_FONT);
    }
    
    // Apply success button styling
    public static void styleSuccessButton(Button button) {
        button.setBackground(SUCCESS_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(BUTTON_FONT);
    }
     
    // Apply danger button styling
    public static void styleDangerButton(Button button) {
        button.setBackground(DANGER_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(BUTTON_FONT);
    }
    
    // Apply label styling
    public static void styleLabel(Label label) {
        label.setForeground(TEXT_COLOR);
        label.setFont(REGULAR_FONT);
    }
    
    // Apply title styling
    public static void styleTitle(Label label) {
        label.setForeground(PRIMARY_COLOR);
        label.setFont(TITLE_FONT);
    }
    
    // Apply subtitle styling
    public static void styleSubtitle(Label label) {
        label.setForeground(PRIMARY_COLOR);
        label.setFont(SUBTITLE_FONT);
    }
    
    // Apply field styling (for TextField)
    public static void styleField(TextField field) {
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_COLOR);
        field.setFont(REGULAR_FONT);
    }
    
    // Apply text area styling
    public static void styleTextArea(TextArea textArea) {
        textArea.setBackground(Color.WHITE);
        textArea.setForeground(TEXT_COLOR);
        textArea.setFont(REGULAR_FONT);
    }
    
    // Apply list styling
    public static void styleList(List list) {
        list.setBackground(Color.WHITE);
        list.setForeground(TEXT_COLOR);
        list.setFont(REGULAR_FONT);
    }
    
    // Apply choice styling
    public static void styleChoice(Choice choice) {
        choice.setBackground(Color.WHITE);
        choice.setForeground(TEXT_COLOR);
        choice.setFont(REGULAR_FONT);
    }
    
    // Center a component on screen
    public static void centerOnScreen(Window window) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        window.setLocation((screenSize.width - window.getWidth()) / 2, 
                         (screenSize.height - window.getHeight()) / 2);
    }
}
