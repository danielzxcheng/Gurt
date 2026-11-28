package view;

// Necessary imports
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import model.Commit;

/**
 * Class to display the commit node and preview message to the user
 * It is created in the graph panel, where it shows the user the preview message
 *
 */
public class CommitEntry extends JPanel {

	// Fields
	private Commit commit;
	private String id;

	// UI elements
	private JButton commitButton;
	private JButton circleButton;
	private JLabel previewLabel;

	// Constructor
	public CommitEntry(Commit commit, String id, Color color) {
		this.commit = commit;
		this.id = id;

		// Set panel settings
		setLayout(null);
		setOpaque(false);

		// Create the commit button
		commitButton = new JButton();

		// Remove all visual painting and show hand cursor image when hovered
		commitButton.setOpaque(false);
		commitButton.setContentAreaFilled(false);
		commitButton.setBorderPainted(false);
		commitButton.setFocusPainted(false);
		commitButton.setEnabled(true);
		commitButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		commitButton.setBounds(0, 0, 610, 40);
		add(commitButton);

		// Create the node circle
		circleButton = UIUtils.createRoundedButton("", 40);
		circleButton.setBackground(color);
		circleButton.setBounds(0, 0, 40, 40);
		add(circleButton);

		// Create the preview label
		previewLabel = new JLabel(" " + commit.getMessage());
		previewLabel.setForeground(Color.BLACK);
		previewLabel.setBackground(color);
		previewLabel.setOpaque(true);
		previewLabel.setFont(new Font("Courier New", Font.PLAIN, 20));
		previewLabel.setBounds(60, 0, 550, 40);
		add(previewLabel);

	}

	// Getters and setters
	public Commit getCommit() {
		return commit;
	}

	public void setCommit(Commit commit) {
		this.commit = commit;
	}

	public JButton getCommitButton() {
		return commitButton;
	}

	public void setCommitButton(JButton commitButton) {
		this.commitButton = commitButton;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public JButton getCircleButton() {
		return circleButton;
	}

	public void setCircleButton(JButton circleButton) {
		this.circleButton = circleButton;
	}

	public JLabel getPreviewLabel() {
		return previewLabel;
	}

	public void setPreviewLabel(JLabel previewLabel) {
		this.previewLabel = previewLabel;
	}

	// To string method
	@Override
	public String toString() {
		return "CommitEntry [commit=" + commit + ", commitButton=" + commitButton + ", id=" + id + "]";
	}

}
