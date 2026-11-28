package view;

import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import model.Commit;

/**
 * Class to display commit details
 * It is created when the user selects a specific commit entry
 *
 */
public class CommitFrame extends JFrame {

	// Fields
	private Commit commit;
	private String id;
	
	// UI elements
	private JButton checkoutButton;
	private SnapshotPanel snapshotPanel;

	// Constructor
	public CommitFrame(Commit commit, String id) {
		this.commit = commit;
		this.id = id;

		// Format the frame
		setSize(600, 390);
		setTitle("Gurt - Commit - " + id);
		getContentPane().setBackground(UIUtils.BACKGROUND_COLOR);
		setLocationRelativeTo(null);
		setLayout(null);

		// Create the checkout button
		checkoutButton = UIUtils.createRoundedButton("Checkout", 30);
		checkoutButton.setBounds(15, 315, 270, 25);
		add(checkoutButton);

		// Create the two panels
		createRightPanel();
		createLeftPanel();

		// Show the frame
		setVisible(true);

	}

	// Method to create the right panel
	private void createRightPanel() {

		// Create right panel for snapshot preview with header
		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(null);
		rightPanel.setBackground(UIUtils.BACKGROUND_COLOR);
		rightPanel.setBounds(300, 0, 400, 390);
		add(rightPanel);

		// Create the snapshot header
		JLabel snapshotLabel = new JLabel("Snapshot Files: (Preview Only)");
		snapshotLabel.setForeground(UIUtils.FONT_COLOR);
		snapshotLabel.setBounds(0, 10, 200, 20);
		rightPanel.add(snapshotLabel);

		// Create and add the snapshot panel
		snapshotPanel = new SnapshotPanel(id, commit.getSnapshot(), false);
		snapshotPanel.setBounds(0, 40, 270, 295);
		rightPanel.add(snapshotPanel);

	}

	// Method to create the left panel
	private void createLeftPanel() {
		
		// Create left panel for commit details
		JPanel leftPanel = new JPanel();
		leftPanel.setLayout(null);
		leftPanel.setBackground(UIUtils.BACKGROUND_COLOR);
		leftPanel.setBounds(0, 0, 300, 600);
		add(leftPanel);

		// Create the id labels
		JLabel idTitleLabel = new JLabel("Commit ID:");
		idTitleLabel.setFont(new Font("Arial", Font.BOLD, 12));
		idTitleLabel.setForeground(UIUtils.FONT_COLOR);
		idTitleLabel.setBounds(20, 15, 260, 20);
		leftPanel.add(idTitleLabel);

		// Create the id value label
		JLabel idValueLabel = new JLabel(id);
		idValueLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
		idValueLabel.setForeground(UIUtils.FONT_COLOR);
		idValueLabel.setBounds(20, 35, 260, 20);
		leftPanel.add(idValueLabel);

		// Create the commit time labels
		JLabel timeTitleLabel = new JLabel("Commit Time:");
		timeTitleLabel.setFont(new Font("Arial", Font.BOLD, 12));
		timeTitleLabel.setForeground(UIUtils.FONT_COLOR);
		timeTitleLabel.setBounds(20, 70, 260, 20);
		leftPanel.add(timeTitleLabel);

		// Create the time value label
		JLabel timeValueLabel = new JLabel(commit.getTimeCreated());
		timeValueLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		timeValueLabel.setForeground(UIUtils.FONT_COLOR);
		timeValueLabel.setBounds(20, 90, 260, 20);
		leftPanel.add(timeValueLabel);

		// Create the author labels
		JLabel authorTitleLabel = new JLabel("Commit Author:");
		authorTitleLabel.setFont(new Font("Arial", Font.BOLD, 12));
		authorTitleLabel.setForeground(UIUtils.FONT_COLOR);
		authorTitleLabel.setBounds(20, 125, 260, 20);
		leftPanel.add(authorTitleLabel);

		JLabel authorValueLabel = new JLabel(commit.getAuthor());
		authorValueLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		authorValueLabel.setForeground(UIUtils.FONT_COLOR);
		authorValueLabel.setBounds(20, 145, 260, 20);
		leftPanel.add(authorValueLabel);

		// Create the commit message labels
		JLabel messageTitleLabel = new JLabel("Commit Message:");
		messageTitleLabel.setFont(new Font("Arial", Font.BOLD, 12));
		messageTitleLabel.setForeground(UIUtils.FONT_COLOR);
		messageTitleLabel.setBounds(20, 180, 260, 20);
		leftPanel.add(messageTitleLabel);

		// Create the message value label
		JTextArea messageValueLabel = new JTextArea(commit.getMessage());
		messageValueLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		messageValueLabel.setForeground(UIUtils.FONT_COLOR);
		messageValueLabel.setBackground(UIUtils.BACKGROUND_COLOR);
		messageValueLabel.setLineWrap(true);
		messageValueLabel.setWrapStyleWord(true);
		messageValueLabel.setEditable(false);
		messageValueLabel.setBounds(20, 200, 260, 100);
		leftPanel.add(messageValueLabel);

	}

	// Setters and getters
	public JButton getCheckoutButton() {
		return checkoutButton;
	}

	public void setCheckoutButton(JButton checkoutButton) {
		this.checkoutButton = checkoutButton;
	}

	public SnapshotPanel getSnapshotPanel() {
		return snapshotPanel;
	}

	public void setSnapshotPanel(SnapshotPanel snapshotPanel) {
		this.snapshotPanel = snapshotPanel;
	}

}
