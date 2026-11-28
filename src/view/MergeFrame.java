package view;

// Necessary imports
import java.awt.Font;
import java.util.HashMap;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import model.Repository;

/**
 * Class for creating a merge commit
 * It uses two snapshot panels side by side to outline differences between snapshots to the user
 *
 */
public class MergeFrame extends JFrame {

	// UI elements
	
	// Panel for displaying target snapshot
	private SnapshotPanel targetPanel; 
	
	// Panel for displaying source snapshot
	private SnapshotPanel sourcePanel; 

	// Text field for author name user input
	private FormTextField authorNameTextField; 
	
	// Text area for commit message text area
	private FormTextArea commitMessageTextArea; 
	
	// Button for creating a commit
	private JButton createCommitButton; 
	
	// Combo box for choosing the target branch
	private JComboBox<String> targetCombo; 
	
	// Combo box for choosing the source branch
	private JComboBox<String> sourceCombo; 
	
	// Fields
	private Repository repo;

	// Constructor
	public MergeFrame(Repository repo) {
		this.repo = repo;

		// Set frame properties
		setTitle("Gurt - Merging");
		setSize(970, 415);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		getContentPane().setBackground(UIUtils.BACKGROUND_COLOR);
		setLayout(null);

		// Create the panels
		createLeftPanel();
		createRightPanel();

		// Set visibility
		setVisible(true);
	}
	
	// Method to create the right panel
	private void createRightPanel() {

		// Create the right panel
		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(null);
		rightPanel.setOpaque(false);
		
		// Create the conflicted label
		JLabel targetConflictsLabel = new JLabel("Files included in target branch:");
		targetConflictsLabel.setForeground(UIUtils.FONT_COLOR);
		targetConflictsLabel.setBounds(0, 0, 315, 20);
		rightPanel.add(targetConflictsLabel);
		
		// Create the source conflicted label
		JLabel sourceConflictsLabel = new JLabel("Files included in source branch:");
		sourceConflictsLabel.setForeground(UIUtils.FONT_COLOR);
		sourceConflictsLabel.setBounds(325, 0, 315, 20);
		rightPanel.add(sourceConflictsLabel);

		// Create the snapshot panel for the target
		targetPanel = new SnapshotPanel("", new HashMap<>(), true);
		targetPanel.setBounds(0, 30, 315, 295);
		rightPanel.add(targetPanel);

		// Create the snapshot panel for the source
		sourcePanel = new SnapshotPanel("", new HashMap<>(), true);
		sourcePanel.setBounds(325, 30, 315, 295);
		rightPanel.add(sourcePanel);
		
		// Add the right panel
		rightPanel.setBounds(300,20,650,350);
		add(rightPanel);
	}

	// Method to create the left panel
	private void createLeftPanel() {
		
		// Create the left panel
		JPanel leftPanel = new JPanel();
		leftPanel.setOpaque(false);
		leftPanel.setLayout(null);

		// Create the target label
		JLabel targetLabel = new JLabel("Target branch:");
		targetLabel.setBounds(20, 20, 120, 20);
		targetLabel.setFont(new Font("Arial", Font.BOLD, 12));
		targetLabel.setForeground(UIUtils.FONT_COLOR);
		leftPanel.add(targetLabel);

		// Create the combo box for the target branches
		targetCombo = new JComboBox<>();
		
		// Get the repository's branch names
		Set<String> branches = repo.getBranches().keySet();
		
		// Add each name to the combo box
		for (String branch : branches)
			targetCombo.addItem(branch);
		
		// Add the target combo box
		targetCombo.setBounds(20, 45, 260, 25);
		leftPanel.add(targetCombo);

		// Get the current branch and select it as the target branch
		String current = repo.getCurrentBranch();
		if (current != null)
			targetCombo.setSelectedItem(current);

		// Create the source label
		JLabel sourceLabel = new JLabel("Source branch:");
		sourceLabel.setBounds(20, 85, 120, 20);
		sourceLabel.setFont(new Font("Arial", Font.BOLD, 12));
		sourceLabel.setForeground(UIUtils.FONT_COLOR);
		leftPanel.add(sourceLabel);

		// Create the source combo box
		sourceCombo = new JComboBox<>();
		sourceCombo.setBounds(20, 110, 260, 25);
		leftPanel.add(sourceCombo);

		// Create the collaborator name text field and set it to the computer's name
		authorNameTextField = new FormTextField("Author Name", true);
		authorNameTextField.setText(System.getProperty("user.name"));
		authorNameTextField.setBounds(20,150,260,55);
		leftPanel.add(authorNameTextField);
		
		// Create the commit message text field
		commitMessageTextArea = new FormTextArea("Commit Message", true);
		commitMessageTextArea.setText("Merge branch '" + sourceCombo.getSelectedItem() + "' into " + targetCombo.getSelectedItem());
		commitMessageTextArea.setBounds(20,215,260,100);
		leftPanel.add(commitMessageTextArea);
		
		// Create the create commit button
		createCommitButton = UIUtils.createRoundedButton("Create Merge Commit", 30);
		createCommitButton.setBounds(15,335,270,25);
		leftPanel.add(createCommitButton);

		// Add the left panel
		leftPanel.setBounds(0, 0, 300, 600);
		add(leftPanel);
	}

	// Setters and getters
	public FormTextField getAuthorNameTextField() {
		return authorNameTextField;
	}

	public void setAuthorNameTextField(FormTextField authorNameTextField) {
		this.authorNameTextField = authorNameTextField;
	}

	public FormTextArea getCommitMessageTextArea() {
		return commitMessageTextArea;
	}

	public void setCommitMessageTextArea(FormTextArea commitMessageTextArea) {
		this.commitMessageTextArea = commitMessageTextArea;
	}

	public JButton getCreateCommitButton() {
		return createCommitButton;
	}

	public void setCreateCommitButton(JButton createCommitButton) {
		this.createCommitButton = createCommitButton;
	}

	public JComboBox<String> getTargetCombo() {
		return targetCombo;
	}

	public void setTargetCombo(JComboBox<String> targetCombo) {
		this.targetCombo = targetCombo;
	}

	public JComboBox<String> getSourceCombo() {
		return sourceCombo;
	}

	public void setSourceCombo(JComboBox<String> sourceCombo) {
		this.sourceCombo = sourceCombo;
	}
	
	public SnapshotPanel getTargetPanel() {
		return targetPanel;
	}

	public void setTargetPanel(SnapshotPanel targetPanel) {
		this.targetPanel = targetPanel;
	}

	public SnapshotPanel getSourcePanel() {
		return sourcePanel;
	}

	public void setSourcePanel(SnapshotPanel sourcePanel) {
		this.sourcePanel = sourcePanel;
	}
}