package view;

// Necessary Imports
import javax.swing.*;
import javax.swing.border.EtchedBorder;

import java.awt.Color;

/**
 * This class is a template panel used by other classes whenever they need user information
 * It is modular, having states for when it is editable or not
 *
 */
public class FormTextArea extends JPanel {

	// UI elements
	private JTextArea textArea;

	// Constructor
	public FormTextArea(String header, boolean isEditable) {
		super();

		// Configure JPanel settings
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);

		// Create the header label
		JLabel headerLabel = new JLabel(header);
		headerLabel.setAlignmentX(LEFT_ALIGNMENT);
		headerLabel.setForeground(UIUtils.FONT_COLOR);
		add(headerLabel);

		// Create a space in between
		add(Box.createVerticalStrut(5));

		// Create the text field
		textArea = new JTextArea();
		textArea.setForeground(UIUtils.FONT_COLOR);
		textArea.setBackground(UIUtils.BACKGROUND_THIRD_COLOR);
		textArea.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));
		textArea.setEditable(isEditable);
		textArea.setLineWrap(true);
		textArea.setWrapStyleWord(true);
		textArea.setAlignmentX(LEFT_ALIGNMENT);
		textArea.setCaretColor(Color.white);
		add(textArea);

	}

	// Utility methods

	// Getter and setter for the text
	public String getText() {
		return textArea.getText().trim();
	}

	public void setText(String text) {
		textArea.setText(text);
	}

	// Method to get check if it is empty
	public boolean isEmpty() {

		// Check if it is empty
		if (getText().equals(""))
			return true;

		return false;

	}

	// Setters and getters
	public JTextArea getTextArea() {
		return textArea;
	}

	public void setTextArea(JTextArea textArea) {
		this.textArea = textArea;
	}

}
