// QuizSystem.java
public class QuizSystem {
    public static void main(String[] args) {
        // Set system properties for better font rendering
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        
        // Start the application
        new LoginFrame();
    }
}
