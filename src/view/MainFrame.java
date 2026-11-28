package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.File;

// Necessary imports
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.SwingConstants;
import javax.swing.border.EtchedBorder;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;

/**
 * Class for displaying the main application
 * It is created after the user is done with the title frame
 * It has many utility methods for prompting the user for information or confirmation
 *
 */
public class MainFrame extends JFrame {

	// UI elements
	
	// Button to refresh the file tree
	private JButton refreshButton; 
	
	// File tree of the project
	private JTree fileTree; 
	
	// Button to open merge frame
	private JButton mergeButton; 
	
	// Combobox for switching branches
	private JComboBox activeBranchComboBox; 
	
	// Text field for naming the branch
	private FormTextField branchNameTextField; 
	
	// Button for creating the branch
	private JButton createBranchButton; 
	
	// Text field for author name
	private FormTextField authorNameTextField; 
	
	// Text area for commit message
	private FormTextArea commitMessageTextArea; 
	
	// Button for creating a commit
	private JButton createCommitButton; 
	
	// Panel for displaying the graph
	private GraphPanel graphPanel; 
	
	// Button for going back to menu
	private JButton backButton; 
	
	// Text are for the command log
	private JTextArea logTextArea; 
	
	// Pop up for right clicking the file tree
	private JPopupMenu fileTreePopup; 

	// Constructor
	public MainFrame() {

		// Set frame properties
		setSize(1280, 720);
		UIUtils.formatFrame(this);

		// Create the panels
		createLeftPanel();
		createMiddlePanel();
		createRightPanel();

		// Initialize the popup format
		fileTreePopup = new JPopupMenu();

		// Show the frame
		setVisible(true);

	}

	// Utility methods

	// Method to create the right panel
	private void createRightPanel() {

		// Create panel and set properties
		JPanel panel = new JPanel();
		panel.setLayout(null);
		panel.setBounds(980, 0, 300, 720);
		panel.setOpaque(false);
		add(panel);

		// Create and style the title
		JLabel title = new JLabel("gurt", SwingConstants.CENTER);
		title.setFont(UIUtils.TITLE_FONT.deriveFont(140f));
		title.setForeground(UIUtils.FONT_COLOR);
		title.setBounds(-10, -35, 300, 200);
		panel.add(title);

		// Create and style the header
		JTextArea header = new JTextArea("Git Understanding Repositories Tool");
		header.setLineWrap(true);
		header.setWrapStyleWord(true);
		header.setEditable(false);
		header.setOpaque(false);
		header.setFont(UIUtils.HEADER_FONT.deriveFont(18f));
		header.setForeground(UIUtils.FONT_COLOR);
		header.setBounds(110, 110, 200, 70);
		panel.add(header);

		// Create the button to go back
		backButton = UIUtils.createRoundedButton("Back to Menu", 30);
		backButton.setBounds(15, 190, 255, 25);
		panel.add(backButton);

		// Create the label for the command log
		JLabel projectLabel = new JLabel("Git Command Translator");
		projectLabel.setForeground(UIUtils.FONT_COLOR);
		projectLabel.setBounds(20, 235, 245, 20);
		panel.add(projectLabel);

		// Create the command log
		logTextArea = new JTextArea();
		logTextArea.setEditable(false);
		logTextArea.setFont(new Font("Courier New", Font.PLAIN, 13));
		logTextArea.setForeground(UIUtils.FONT_COLOR);
		logTextArea.setBackground(UIUtils.BACKGROUND_SECONDARY_COLOR);
		logTextArea.setLineWrap(true);
		logTextArea.setWrapStyleWord(true);

		// Create the actual scroll bar
		JScrollPane logScroll = new JScrollPane(logTextArea);
		logScroll.setOpaque(false);
		logScroll.setBounds(20, 260, 245, 400);
		panel.add(logScroll);

	}

	// Method the create the panel in the middle
	private void createMiddlePanel() {

		// Create a new graph panel
		graphPanel = new GraphPanel();

		// Create scrollPane and set properties
		JScrollPane scrollPane = new JScrollPane(graphPanel);
		scrollPane.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));
		scrollPane.setBounds(300, 20, 680, 640);
		scrollPane.setBackground(UIUtils.PRIMARY_COLOR);
		add(scrollPane);

		// Get vertical scroll bar and increase speed
		JScrollBar vBar = scrollPane.getVerticalScrollBar();
		vBar.setUnitIncrement(20);
		vBar.setBlockIncrement(120);

		// Get horizontal scroll bar and increase speed
		JScrollBar hBar = scrollPane.getHorizontalScrollBar();
		hBar.setUnitIncrement(20);
		hBar.setBlockIncrement(120);

	}

	// Method to create the left panel
	private void createLeftPanel() {

		// Create panel and set properties
		JPanel panel = new JPanel();
		panel.setLayout(null);
		panel.setBounds(0, 0, 300, 720);
		panel.setOpaque(false);
		add(panel);

		// Create the label for the hierarchy
		JLabel projectLabel = new JLabel("Current Project");
		projectLabel.setForeground(UIUtils.FONT_COLOR);
		projectLabel.setBounds(20, 15, 100, 20);
		panel.add(projectLabel);

		// Create the refresh button
		refreshButton = UIUtils.createRoundedButton("Refresh", 25);
		refreshButton.setBounds(130, 10, 150, 25);
		panel.add(refreshButton);

		// Create the hierarchy
		fileTree = new JTree();
		fileTree.setBackground(UIUtils.BACKGROUND_SECONDARY_COLOR);
		fileTree.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));

		// Make the tree items have transparent background
		fileTree.setCellRenderer(transparentCellRenderer());

		// Make it change the mouse cursor when it is hovered
		fileTree.addMouseMotionListener(createFileTreeMouseAdaptor());

		// Create a scroll pane to hold the file tree
		JScrollPane treeScrollPane = new JScrollPane(fileTree);
		treeScrollPane.setOpaque(false);
		treeScrollPane.setBounds(20, 40, 260, 220);
		panel.add(treeScrollPane);

		// Create a label for the active branch label
		JLabel activeBranchLabel = new JLabel("Switch Branch");
		activeBranchLabel.setForeground(UIUtils.FONT_COLOR);
		activeBranchLabel.setBounds(20, 275, 260, 20);
		panel.add(activeBranchLabel);

		// Create the combo box for showing the branches
		activeBranchComboBox = new JComboBox<>();
		activeBranchComboBox.setFocusable(false);
		activeBranchComboBox.setBounds(20, 300, 260, 20);
		panel.add(activeBranchComboBox);

		// Create the round create branch button
		mergeButton = UIUtils.createRoundedButton("Merge Branches", 30);
		mergeButton.setBounds(15, 330, 270, 25);
		panel.add(mergeButton);

		// Create the branch name text field
		branchNameTextField = new FormTextField("New Branch Name", true);
		branchNameTextField.setBounds(20, 365, 260, 55);
		panel.add(branchNameTextField);

		// Create the round create branch button
		createBranchButton = UIUtils.createRoundedButton("Create Branch", 30);
		createBranchButton.setBounds(15, 430, 270, 25);
		panel.add(createBranchButton);

		// Create the collaborator name text field and set it to the computer's name
		authorNameTextField = new FormTextField("Author Name", true);
		authorNameTextField.setText(System.getProperty("user.name"));

		authorNameTextField.setBounds(20, 465, 260, 55);
		panel.add(authorNameTextField);

		// Create the commit message text field
		commitMessageTextArea = new FormTextArea("Commit Message", true);
		commitMessageTextArea.setBounds(20, 530, 260, 100);
		panel.add(commitMessageTextArea);

		// Create the create commit button
		createCommitButton = UIUtils.createRoundedButton("Create Commit", 30);
		createCommitButton.setBounds(15, 640, 270, 25);
		panel.add(createCommitButton);

	}
	
	// Method to create a mouse adaptor for the file tree
	private MouseMotionAdapter createFileTreeMouseAdaptor() {
		return new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {

				// Get the row that is selected
				int row = fileTree.getRowForLocation(e.getX(), e.getY());

				// If the row is selected, use the hand mouse image
				if (row != -1) {
					fileTree.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

					// Otherwise, use the default mouse image
				} else {
					fileTree.setCursor(Cursor.getDefaultCursor());
				}
			}
		};
	}

	// Method to create a cell renderer with transparent background
	// https://stackoverflow.com/questions/13735987/how-to-set-transparent-background-for-jtree-cell
	private DefaultTreeCellRenderer transparentCellRenderer() {

		// Create the renderer
		DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer() {

			// Store selected row for painting
			private boolean selectedRow = false;

			// Override the function in the renderer
			@Override
			public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded,
					boolean leaf, int row, boolean hasFocus) {

				// Get the label of the renderer
				JLabel label = (JLabel) super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row,
						hasFocus);

				// Check if it is selected
				this.selectedRow = selected;

				// Display name instead of file path
				if (value instanceof DefaultMutableTreeNode node) {

					// Get the object
					Object obj = node.getUserObject();

					// Check if the object is a file
					if (obj instanceof File f) {

						// Show only name and fall back to the file path if empty
						String name = f.getName();
						if (name == null || name.isBlank())
							label.setText(f.getPath());
						else
							label.setText(name);
					}
				}

				// Set transparent look
				label.setOpaque(false);
				label.setForeground(UIUtils.FONT_COLOR);

				// Add padding to highlights
				label.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

				// Return the formatted label
				return label;
			}

			// Override the paint component for custom painting
			@Override
			public void paint(Graphics g) {

				// Check if the row is selected
				if (selectedRow) {

					// Create a graphic and set rendering hint
					// https://docs.oracle.com/javase/tutorial/2d/advanced/quality.html
					Graphics2D g2 = (Graphics2D) g.create();
					g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

					// Use a translucent highlight color
					Color highlight = UIUtils.PRIMARY_COLOR;
					g2.setColor(highlight);

					// Create a round triangle selection highlight
					g2.fillRoundRect(2, 1, getWidth() - 4, getHeight() - 2, 10, 10);
					g2.dispose();
				}

				// Paint the component
				super.paint(g);
			}
		};

		// Disable default Swing selection backgrounds/borders
		renderer.setBackgroundSelectionColor(null);
		renderer.setBorderSelectionColor(null);
		renderer.setBackgroundNonSelectionColor(null);

		// Return the renderer to use
		return renderer;
	}

	// Method to build the popup menu considering whether it is a file or a folder
	public void buildPopupMenu(File file, ActionListener actionListener, boolean isRoot) {

		// Check if it is a directory
		boolean isDirectory = file.isDirectory();

		// Remove all items
		fileTreePopup.removeAll();

		// Create the open option
		JMenuItem openItem = new JMenuItem("Open");
		openItem.setActionCommand("OPEN");
		openItem.addActionListener(actionListener);
		fileTreePopup.add(openItem);

		// Create the new option if it is a folder
		if (isDirectory) {

			// Create a sub menu
			JMenu newMenu = new JMenu("New");

			// Create the new folder option
			JMenuItem newFolderItem = new JMenuItem("Folder");
			newFolderItem.setActionCommand("NEW_FOLDER");
			newFolderItem.addActionListener(actionListener);
			newMenu.add(newFolderItem);

			// Create the new file item option
			JMenuItem newFileItem = new JMenuItem("File");
			newFileItem.setActionCommand("NEW_FILE");
			newFileItem.addActionListener(actionListener);
			newMenu.add(newFileItem);

			// Add the sub menu
			fileTreePopup.add(newMenu);

		}

		// Check if it is a root
		if (!isRoot) {

			// Create the rename option
			JMenuItem renameItem = new JMenuItem("Rename");
			renameItem.setActionCommand("RENAME");
			renameItem.addActionListener(actionListener);
			fileTreePopup.add(renameItem);

			// Create the delete option
			JMenuItem deleteItem = new JMenuItem("Delete");
			deleteItem.setActionCommand("DELETE");
			deleteItem.addActionListener(actionListener);
			fileTreePopup.add(deleteItem);

		}

	}

	// Method to log a message
	public void log(String text) {

		// Add it to the end of the textbox
		logTextArea.append(text + "\n");

		// Move the caret to the bottom
		logTextArea.setCaretPosition(logTextArea.getDocument().getLength());
	}

	// Method to ask if the user wants to create a commit
	public boolean promptCreateCommit(String branchName) {

		// Get the user's choice
		int choice = JOptionPane.showConfirmDialog(this, "Create new commit in " + branchName + "?",
				"Create New Commit", JOptionPane.YES_NO_OPTION);

		// Check if the user wants to create a new commit
		if (choice == JOptionPane.YES_OPTION) {
			return true;
		}

		return false;
	}

	// Method to ask if the user wants to checkout
	public boolean promptCheckoutCommit(String id) {

		// Get the user's choice
		int choice = JOptionPane.showConfirmDialog(this, "Checkout " + id + "? Project files will be overwritten.",
				"Checkout", JOptionPane.YES_NO_OPTION);

		// Check if the user wants to checkout
		if (choice == JOptionPane.YES_OPTION) {
			return true;
		}

		return false;
	}

	// Method to ask if the user wants to create a new branch
	public int promptCreateBranch(String branchName) {

		// Create options for the user
		String[] options = { "Create", "Create and Switch", "Cancel" };

		// Get the user's choice
		int choice = JOptionPane.showOptionDialog(this, "What would you like to do with the new branch?",
				"Create Branch", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[2]);

		return choice;

	}

	// Method to ask if the user wants to switch to a branch
	public boolean promptSwitchBranch(String branchName) {

		// Get the user's choice
		int choice = JOptionPane.showConfirmDialog(this,
				"Switch to branch " + branchName + "? Project files will be overwritten.", "Switch Branch",
				JOptionPane.YES_NO_OPTION);

		// Check if the user wants to proceed
		if (choice == JOptionPane.YES_OPTION) {
			return true;
		}

		return false;

	}

	// Method to prompt delete
	public boolean promptDeleteFile(String fileName) {

		// Get the user's choice
		int choice = JOptionPane.showConfirmDialog(this,
				"Delete " + fileName + "? File(s) will be permanently deleted.", "Delete", JOptionPane.YES_NO_OPTION);

		// Check if the user wants to delete
		if (choice == JOptionPane.YES_OPTION) {
			return true;
		}

		return false;
	}

	// Method to send a checkout message
	public void sendCheckoutSuccess() {

		// Show the dialog
		JOptionPane.showMessageDialog(null, "Checkout successful.", "Checkout Success",
				JOptionPane.INFORMATION_MESSAGE);
	}

	// Method to send user a warning
	public void sendWarning(String text) {

		// Show warning dialog
		JOptionPane.showMessageDialog(this, text, "Warning", JOptionPane.WARNING_MESSAGE);

	}

	// Method to request input
	public String showInputDialog(String message, String initialValue) {
		
		// Get the users input
		return JOptionPane.showInputDialog(this, message, initialValue);
	}

	// Setters and getters

	public JTree getFileTree() {
		return fileTree;
	}

	public void setFileTree(JTree fileTree) {
		this.fileTree = fileTree;
	}

	public JButton getRefreshButton() {
		return refreshButton;
	}

	public void setRefreshButton(JButton refreshButton) {
		this.refreshButton = refreshButton;
	}

	public FormTextField getBranchNameTextField() {
		return branchNameTextField;
	}

	public void setBranchNameTextField(FormTextField branchNameTextField) {
		this.branchNameTextField = branchNameTextField;
	}

	public JButton getCreateBranchButton() {
		return createBranchButton;
	}

	public void setCreateBranchButton(JButton createBranchButton) {
		this.createBranchButton = createBranchButton;
	}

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

	public GraphPanel getGraphPanel() {
		return graphPanel;
	}

	public void setGraphPanel(GraphPanel graphPanel) {
		this.graphPanel = graphPanel;
	}

	public JButton getBackButton() {
		return backButton;
	}

	public void setBackButton(JButton backButton) {
		this.backButton = backButton;
	}

	public JTextArea getLogTextArea() {
		return logTextArea;
	}

	public void setLogTextArea(JTextArea logTextArea) {
		this.logTextArea = logTextArea;
	}

	public JComboBox getActiveBranchComboBox() {
		return activeBranchComboBox;
	}

	public void setActiveBranchComboBox(JComboBox activeBranchComboBox) {
		this.activeBranchComboBox = activeBranchComboBox;
	}

	public JPopupMenu getFileTreePopup() {
		return fileTreePopup;
	}

	public void setFileTreePopup(JPopupMenu fileTreePopup) {
		this.fileTreePopup = fileTreePopup;
	}

	public JButton getMergeButton() {
		return mergeButton;
	}

	public void setMergeButton(JButton mergeButton) {
		this.mergeButton = mergeButton;
	}

}
