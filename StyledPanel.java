// StyledPanel.java
import java.awt.*;

public class StyledPanel extends Panel {
    private Color backgroundColor;
    private boolean hasBorder;
    private int borderThickness = 1;
    private Color borderColor = AppStyles.PRIMARY_COLOR;
    private int arcSize = 0; // For "rounded" corners effect
    
    public StyledPanel() {
        this(AppStyles.PANEL_COLOR, false);
    }
    
    public StyledPanel(Color backgroundColor, boolean hasBorder) {
        this.backgroundColor = backgroundColor;
        this.hasBorder = hasBorder;
        setBackground(backgroundColor);
    }
    
    public StyledPanel(Color backgroundColor, boolean hasBorder, int arcSize) {
        this(backgroundColor, hasBorder);
        this.arcSize = arcSize;
    }
    
    public void setBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }
    
    public void setBorderThickness(int thickness) {
        this.borderThickness = thickness;
        repaint();
    }
    
    @Override
    public void paint(Graphics g) {
        super.paint(g);
        
        if (hasBorder) {
            g.setColor(borderColor);
            
            // Draw border with "rounded" corners effect if arcSize > 0
            if (arcSize > 0) {
                for (int i = 0; i < borderThickness; i++) {
                    g.drawRoundRect(i, i, getWidth() - 1 - 2*i, getHeight() - 1 - 2*i, arcSize, arcSize);
                }
            } else {
                for (int i = 0; i < borderThickness; i++) {
                    g.drawRect(i, i, getWidth() - 1 - 2*i, getHeight() - 1 - 2*i);
                }
            }
        }
    }
}
