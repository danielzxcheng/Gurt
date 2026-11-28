package view;

// Necessary imports
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.io.File;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import controller.ProjectFolderIO;

/**
 * This class displays the preview of a snapshot to the user
 * It uses FileRowPanels to show each file included in the snpashot
 * It has many utility methods related to the UI such as methods to update the scrollbar numbers
 *
 */
public class PreviewFrame extends JFrame {

	// Fields
	private String filePath;
	private File dir;

	// Constructor
	public PreviewFrame(File dir, String filePath, String fileContents, boolean isEditable) {

		// FIelds
		this.dir = dir;
		this.filePath = filePath;

		// Set up the frame
		setTitle("Gurt - File Preview - " + extractFileName(filePath));
		setSize(700, 600);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(UIUtils.BACKGROUND_COLOR);
		setLayout(null);

		// Preview notice label
		JLabel previewLabel = new JLabel();

		// Change the text and the color depending on if it is editable or not
		if (!isEditable) {
			previewLabel.setText("PREVIEW - READ ONLY");
			previewLabel.setForeground(Color.decode("#f56642"));
		} else {
			previewLabel.setText("EDITING - SAVES AUTOMATICALLY");
			previewLabel.setForeground(Color.decode("#3dfc03"));
		}

		// Create the label
		previewLabel.setFont(new Font("Arial", Font.BOLD, 11));
		previewLabel.setBounds(20, 5, 300, 20);
		add(previewLabel);

		// File path label
		JLabel pathLabel = new JLabel(filePath);
		pathLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
		pathLabel.setForeground(UIUtils.FONT_COLOR);
		pathLabel.setBounds(20, 30, 650, 20);
		add(pathLabel);

		// Check if the file is empty
		if (!isEditable && fileContents.equals("")) {

			// Create text area for file contents
			JTextArea contentArea = new JTextArea();
			contentArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
			contentArea.setEditable(false);
			contentArea.setLineWrap(false);
			contentArea.setBackground(UIUtils.BACKGROUND_SECONDARY_COLOR);
			contentArea.setForeground(UIUtils.FONT_COLOR);
			contentArea.setCaretPosition(0);
			contentArea.setMargin(new Insets(0, 5, 0, 5));

			// Create the scroll pane
			JScrollPane scrollPane = new JScrollPane(contentArea);
			scrollPane.setBackground(UIUtils.BACKGROUND_SECONDARY_COLOR);
			scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
			scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
			scrollPane.getVerticalScrollBar().setUnitIncrement(16);
			scrollPane.setBounds(15, 60, 650, 480);

			// Create the empty label to tell the user its empty
			JLabel emptyLabel = new JLabel("Looks like this file's empty... Add something to it in your next commit!");
			emptyLabel.setForeground(UIUtils.FONT_COLOR);
			emptyLabel.setFont(new Font("Arial", Font.ITALIC, 14));
			emptyLabel.setBounds(100, 80, 500, 20);
			add(emptyLabel);

			// Add the scrollpane
			add(scrollPane);

			// Otherwise, the file is not empty
		} else {

			// Create line numbers area
			String[] lines = fileContents.split("\n", -1);

			// Build the line numbers
			StringBuilder lineNumbers = new StringBuilder();

			// For each newline character, append a newline and a number
			for (int i = 1; i <= lines.length; i++) {
				lineNumbers.append(i).append("\n");
			}

			// Create text area for file contents
			JTextArea contentArea = new JTextArea(fileContents);
			contentArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
			contentArea.setEditable(isEditable); // Set editable based on parameter
			contentArea.setLineWrap(false);
			contentArea.setBackground(UIUtils.BACKGROUND_SECONDARY_COLOR);
			contentArea.setForeground(UIUtils.FONT_COLOR);
			contentArea.setCaretPosition(0);
			contentArea.setMargin(new Insets(0, 5, 0, 5));
			contentArea.setCaretColor(UIUtils.FONT_COLOR);

			// Create the line numbers area
			JTextArea lineNumberArea = new JTextArea(lineNumbers.toString());
			lineNumberArea.setFont(contentArea.getFont());
			lineNumberArea.setEditable(false);
			lineNumberArea.setBackground(UIUtils.BACKGROUND_SECONDARY_COLOR);
			lineNumberArea.setForeground(Color.decode("#90a7b0"));
			lineNumberArea.setMargin(new Insets(0, 5, 0, 5));
			lineNumberArea.setFocusable(false);

			// Create the scroll pane
			JScrollPane scrollPane = new JScrollPane(contentArea);
			scrollPane.setBackground(UIUtils.BACKGROUND_SECONDARY_COLOR);
			scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
			scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
			scrollPane.getVerticalScrollBar().setUnitIncrement(16);
			scrollPane.setRowHeaderView(lineNumberArea); // Line numbers is added as a row header

			// Get the digits
			int digits = String.valueOf(lines.length).length();

			// Get the width of the line numbers
			int charWidth = lineNumberArea.getFontMetrics(lineNumberArea.getFont()).charWidth('0');

			// Set the size of the number area to the width of the digits
			lineNumberArea.setPreferredSize(new Dimension(10 + digits * charWidth + 10, Integer.MAX_VALUE));

			// Add the scrollpane
			scrollPane.setBounds(15, 60, 650, 480);
			add(scrollPane);

			// If editable, add auto-save functionality
			if (isEditable) {
				setupAutoSave(contentArea, lineNumberArea);
			}

		}

		// Show the frame
		setVisible(true);
	}

	// Method to set up auto-save functionality
	private void setupAutoSave(JTextArea contentArea, JTextArea lineNumberArea) {

		// Add document listener to detect changes and save immediately
		// https://docs.oracle.com/javase/8/docs/api/javax/swing/event/DocumentListener.html
		contentArea.getDocument().addDocumentListener(new DocumentListener() {

			// Check if the document was updated
			@Override
			public void insertUpdate(DocumentEvent e) {
				handleUpdate(contentArea, lineNumberArea);
			}

			// Check if the document was updated
			@Override
			public void removeUpdate(DocumentEvent e) {
				handleUpdate(contentArea, lineNumberArea);
			}

			// Check if the document was updated
			@Override
			public void changedUpdate(DocumentEvent e) {
				handleUpdate(contentArea, lineNumberArea);
			}
		});
	}

	// Method to handle updates
	private void handleUpdate(JTextArea contentArea, JTextArea lineNumberArea) {

		// Save file
		boolean saveWorked = ProjectFolderIO.saveToFile(dir, filePath, contentArea.getText());

		// Check if it saved properly
		if (!saveWorked) {

			// If not, show a message and close the frame
			JOptionPane.showMessageDialog(this, "File directory compromised. Closing frame.", "Warning",
					JOptionPane.WARNING_MESSAGE);
			dispose();
			return;

		}

		// Update the line numbers
		updateLineNumbers(contentArea, lineNumberArea);
	}

	// Method to update line numbers dynamically
	// https://stackoverflow.com/questions/18768649/java-code-to-display-lines-number-in-jtextarea
	private void updateLineNumbers(JTextArea contentArea, JTextArea lineNumberArea) {

		// Split the lines
		String[] lines = contentArea.getText().split("\n", -1);
		StringBuilder lineNumbers = new StringBuilder();

		// Add a new space for every newline
		for (int i = 1; i <= lines.length; i++) {
			lineNumbers.append(i).append("\n");
		}

		// Set the text of the number are to the string builder
		lineNumberArea.setText(lineNumbers.toString());

		// Update the width of line number area if needed
		int digits = String.valueOf(lines.length).length();
		int charWidth = lineNumberArea.getFontMetrics(lineNumberArea.getFont()).charWidth('0');
		lineNumberArea.setPreferredSize(new Dimension(10 + digits * charWidth + 10, Integer.MAX_VALUE));
	}

	// Method to get the file name based on the path
	private String extractFileName(String path) {

		// Replace all back slashes with slashes
		path = path.replace('\\', '/');

		// Get the parts of the string
		String[] parts = path.split("/");

		// Get the last part, which is the name of the file
		return parts[parts.length - 1];
	}
}