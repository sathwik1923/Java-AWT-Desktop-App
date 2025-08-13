// ModernButton.java
import java.awt.*;
import java.awt.event.*;

public class ModernButton extends Button {
    private Color normalBgColor;
    private Color hoverBgColor;
    private Color pressedBgColor;
    private Color textColor;
    private Font buttonFont;
    private boolean isPressed = false;
    private boolean isHovered = false;
    
    public ModernButton(String label) {
        this(label, AppStyles.PRIMARY_COLOR);
    }
    
    public ModernButton(String label, Color bgColor) {
        super(label);
        this.normalBgColor = bgColor;
        this.hoverBgColor = darken(bgColor, 0.1f);
        this.pressedBgColor = darken(bgColor, 0.2f);
        this.textColor = Color.WHITE;
        this.buttonFont = AppStyles.BUTTON_FONT;
        
        setBackground(normalBgColor);
        setForeground(textColor);
        setFont(buttonFont);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                setBackground(hoverBgColor);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                setBackground(normalBgColor);
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                setBackground(pressedBgColor);
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                if (isHovered) {
                    setBackground(hoverBgColor);
                } else {
                    setBackground(normalBgColor);
                }
            }
        });
    }
    
    private Color darken(Color color, float fraction) {
        int red = Math.max(0, Math.round(color.getRed() * (1 - fraction)));
        int green = Math.max(0, Math.round(color.getGreen() * (1 - fraction)));
        int blue = Math.max(0, Math.round(color.getBlue() * (1 - fraction)));
        return new Color(red, green, blue);
    }
}
