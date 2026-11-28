package view;

import java.awt.Font;
import java.io.File;

import javax.swing.*;

/**
 * Class to display the title page
 * Its purpose is to get the user to pick a directory for their project
 *
 */
public class TitleFrame extends JFrame {

	// UI elements
	
	// Button to open project
	private JButton openProjectButton; 
	
	// Button to create a new project
	private JButton newProjectButton; 

	// Constructor
	public TitleFrame() {

		// Format the frame
		setSize(550, 670);
		UIUtils.formatFrame(this);

		// Create the title and header
		createTitle();
		createHeader();

		// Create the buttons
		createNewProjectButton();
		createOpenProjectButton();

		// Create the description and credits
		createDescription();
		createCredits();

		setVisible(true);

	}

	// Utility methods

	// Method to prompt user to create a new repository if it doesn't exist
	public boolean promptNewRepository() {

		// Get the user's choice
		int choice = JOptionPane.showConfirmDialog(this, "No repository file detected. Create new repository?",
				"Create New Repository", JOptionPane.YES_NO_OPTION);

		// Check if the user wants to create a new repository
		if (choice == JOptionPane.YES_OPTION) {
			return true;
		}

		return false;

	}

	// Method to send user a warning
	public void sendWarning(String text) {

		// Show warning dialog
		JOptionPane.showMessageDialog(this, text, "Warning", JOptionPane.WARNING_MESSAGE);

	}

	// Method to show a dialogue to the user depending on which folder they selected
	public void showFolderFeedback(File folder) {

		// Check if folder is valid
		if (folder != null) {
			JOptionPane.showMessageDialog(this, "Folder selected: " + folder.getName(), "Success",
					JOptionPane.INFORMATION_MESSAGE);
		}

	}

	// Method to ask for project name
	public String promptFolderName() {

		// Display a dialog and return it
		return JOptionPane.showInputDialog(this, "Project Name:", "New Project");

	}

	// Method to create and style header
	private void createCredits() {

		JLabel credits = new JLabel("Developed by Daniel Cheng for ICS4U");
		credits.setFont(new Font("Arial", Font.PLAIN, 20));
		credits.setForeground(UIUtils.FONT_COLOR);
		credits.setBounds(30, 550, 550, 50);
		add(credits);

	}

	// Method to create description text area
	private void createDescription() {

		JTextArea description = new JTextArea("A Git teaching tool focusing on visualizing version control structure. "
				+ "Build your project and learn Git at the same time.");
		description.setLineWrap(true);
		description.setWrapStyleWord(true);
		description.setEditable(false);
		description.setOpaque(false);
		description.setFont(new Font("Arial", Font.ITALIC, 20));
		description.setForeground(UIUtils.FONT_COLOR);
		description.setBounds(50, 440, 420, 100);
		add(description);

	}

	// Method to create the 'new project' button
	private void createNewProjectButton() {

		newProjectButton = UIUtils.createRoundedButton("New Project", 40);
		newProjectButton.setBounds(30, 300, 470, 35);
		add(newProjectButton);
	}

	// Method to create the 'open project' button
	private void createOpenProjectButton() {

		openProjectButton = UIUtils.createRoundedButton("Open Project", 40);
		openProjectButton.setBounds(30, 350, 470, 35);
		add(openProjectButton);

	}

	// Method to create and style header
	private void createHeader() {

		JTextArea header = new JTextArea("Git Understanding Repositories Tool");
		header.setLineWrap(true);
		header.setWrapStyleWord(true);
		header.setEditable(false);
		header.setOpaque(false);
		header.setFont(UIUtils.HEADER_FONT.deriveFont(30f));
		header.setForeground(UIUtils.FONT_COLOR);
		header.setBounds(200, 200, 300, 100);
		add(header);

	}

	// Method to create and style title
	private void createTitle() {

		JLabel title = new JLabel("gurt", SwingConstants.CENTER);
		title.setFont(UIUtils.TITLE_FONT.deriveFont(250f));
		title.setForeground(UIUtils.FONT_COLOR);
		title.setBounds(-30, -30, 550, 290);
		add(title);

	}

	// Getters and setters
	public JButton getOpenProjectButton() {
		return openProjectButton;
	}

	public void setOpenProjectButton(JButton openProjectButton) {
		this.openProjectButton = openProjectButton;
	}

	public JButton getNewProjectButton() {
		return newProjectButton;
	}

	public void setNewProjectButton(JButton newProjectButton) {
		this.newProjectButton = newProjectButton;
	}

}
