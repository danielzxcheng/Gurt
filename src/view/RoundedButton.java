package view;

// Necessary imports
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JButton;

/**
 * Custom class that extends button to create a rounded button effect
 * It is modular, so it can be used in any swing interface
 *
 */
public class RoundedButton extends JButton {

	// Field
	private int radius;
	
	// Constructor
	public RoundedButton(String text, int radius) {
		super(text);
		
		// Set the field
		this.radius = radius;
		
		// Make the button invisible
		setFocusPainted(false);
		setBorderPainted(false);
		setOpaque(false);
		
	}
	
	/**Method to create round edges
	 * The paint component is overriden to paint a round rectangle instead of a normal rectangle
	 * This way, when the button is displayed it will have round edges
	 * https://docs.oracle.com/javase/tutorial/2d/advanced/quality.html
	 */
	@Override
    protected void paintComponent(Graphics g) {
		
		// Create the graphics and set rendering hints
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        // Set the color and fill rectangle
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        // Paint and dispose of it
        super.paintComponent(g);
        g2.dispose();
    }
	
}
