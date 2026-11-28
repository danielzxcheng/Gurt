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
public class FormTextField extends JPanel {

	// UI elements
	private JTextField textField;

	// Constructor
	public FormTextField(String header, boolean isEditable) {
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
		textField = new JTextField();
		textField.setForeground(UIUtils.FONT_COLOR);
		textField.setBackground(UIUtils.BACKGROUND_THIRD_COLOR);
		textField.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));
		textField.setEditable(isEditable);
		textField.setAlignmentX(LEFT_ALIGNMENT);
		textField.setCaretColor(Color.white);
		add(textField);

	}

	// Getter and setters for the text
	public String getText() {
		return textField.getText().trim();
	}

	public void setText(String text) {
		textField.setText(text);
	}

	// Utility methods

	// Method to get check if it is empty
	public boolean isEmpty() {

		// Check if it is empty
		if (getText().equals(""))
			return true;

		return false;

	}

}
