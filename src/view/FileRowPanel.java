package view;

// Necessary imports
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EtchedBorder;

// This class shows one file in the snapshot panel
// It stores the filepath and the commit id
public class FileRowPanel extends JPanel {

	// Fields
	private String filePath;

	// UI elements
	private JButton fileButton;
	private JButton useButton;

	// Constructor called upon creation
	public FileRowPanel(String id, String filePath, boolean showUseButton) {
		this.filePath = filePath;

		// Set panel settings
		setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
		setBackground(UIUtils.BACKGROUND_COLOR);
		setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

		// Create the file button and set its properties
		fileButton = new JButton(formatFilePath(filePath));
		fileButton.setBackground(UIUtils.BACKGROUND_SECONDARY_COLOR);
		fileButton.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));
		fileButton.setPreferredSize(new Dimension(230, 40));
		fileButton.setFocusPainted(false);
		fileButton.setContentAreaFilled(true);
		fileButton.setHorizontalAlignment(SwingConstants.LEFT);
		fileButton.setFont(new Font("Monospaced", Font.PLAIN, 12));
		fileButton.setForeground(UIUtils.FONT_COLOR);
		fileButton.setActionCommand("PREVIEW:" + id + ";" + filePath);
		add(fileButton);

		// Create the use button and set its properties
		useButton = new JButton("Use");
		useButton.setBackground(UIUtils.BACKGROUND_THIRD_COLOR);
		useButton.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));
		useButton.setPreferredSize(new Dimension(40, 40));
		useButton.setFocusPainted(false);
		useButton.setContentAreaFilled(true);
		useButton.setFont(new Font("Arial", Font.BOLD, 12));
		useButton.setForeground(UIUtils.FONT_COLOR);
		useButton.setVisible(showUseButton);
		add(useButton);

	}

	// Method to set the selected state
	public void setUseSelected(boolean selected) {
		
		// Create the colors for the borders
		Color selectedBorder = new Color(70, 160, 90);
		Color normalBorder = UIUtils.FONT_COLOR;

		// Create the line border according to the selection state
		if (selected)
			useButton.setBorder(BorderFactory.createLineBorder(selectedBorder, 2));
		else
			useButton.setBorder(BorderFactory.createLineBorder(normalBorder, 2));
	}

	// Method to format the file path
	private String formatFilePath(String path) {

		// Replace backslashes with slashes
		return path.replace('\\', '/');
	}

	// Getters and setters
	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public JButton getFileButton() {
		return fileButton;
	}

	public void setFileButton(JButton fileButton) {
		this.fileButton = fileButton;
	}

	public JButton getUseButton() {
		return useButton;
	}

	public void setUseButton(JButton useButton) {
		this.useButton = useButton;
	}

}
