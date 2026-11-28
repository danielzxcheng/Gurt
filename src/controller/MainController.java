package controller;

import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

import model.Commit;
import model.Repository;
import view.CommitEntry;
import view.CommitFrame;
import view.FileRowPanel;
import view.MainFrame;
import view.MergeFrame;
import view.PreviewFrame;

/**
 * This class controls the main frame and manages the main back end interactions
 * It holds important information about the app such as the repository, the directory, and the repo directory
 *
 */
public class MainController implements ActionListener, MouseListener {

	// Fields
	private Repository repo;
	private File dir;
	private File repoFile;
	private boolean promptSwitch = true;

	// UI elements
	private MainFrame mainFrame;
	private MergeController mergeController;

	// File persistence
	private RepoPersistence persistence = new JsonRepoPersistence();

	// Constructor
	public MainController(Repository repo, File dir, File repoFile, boolean justInitialized) {
		this.repo = repo;
		this.dir = dir;
		this.repoFile = repoFile;

		// Create a new main frame
		mainFrame = new MainFrame();

		// Check if the project is stable
		if (!checkProjectIntegrity())
			return;

		// Log a command if the repo was just initialized
		if (justInitialized)
			mainFrame.log("git init");

		// Refresh the file tree
		refreshFileTree();

		// Build the graph
		buildGraph();

		// Build the branch combo box
		buildBranchComboBox();

		// Connect action events
		connectActionEvents();

	}

	// Utility methods

	// Method to populate the branch combo box
	private void buildBranchComboBox() {

		// Get the combo box
		JComboBox branchCombo = mainFrame.getActiveBranchComboBox();

		// Place all branches in it
		for (String branchName : repo.getBranches().keySet()) {
			branchCombo.addItem(branchName);
		}

		// Set the selected branch
		branchCombo.setSelectedItem(repo.getCurrentBranch());
	}

	// Method to refresh the file tree
	private void refreshFileTree() {

		// Ensure project integrity
		if (!checkProjectIntegrity())
			return;

		// Create a new root node and fill its children
		DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode(dir);
		ProjectFolderIO.addChildrenDFS(rootNode, dir);

		// Set the model in the main frame
		mainFrame.getFileTree().setModel(customTreeModel(rootNode));

		// Expand all folders
		expandAll(new TreePath(rootNode));

	}

	// Method to expand all folders
	private void expandAll(TreePath parent) {

		// Get the file tree
		JTree tree = mainFrame.getFileTree();

		// Get the root node and check if it is valid
		Object node = parent.getLastPathComponent();
		if (!(node instanceof DefaultMutableTreeNode))
			return;

		// Cast it to a tree node
		DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) node;

		// Check if it is a file and it is a directory
		if (treeNode.getUserObject() instanceof File f && f.isDirectory())

			// Expand the parent
			tree.expandPath(parent);

		// Go through all of the directory's children
		for (int i = 0; i < treeNode.getChildCount(); i++)

			// Recursively expand all parent
			expandAll(parent.pathByAddingChild(treeNode.getChildAt(i)));

	}

	// Method to check if the project is valid
	private boolean checkProjectIntegrity() {

		// Check if the directory exists or is a folder
		if (!dir.exists() || !dir.isDirectory()) {

			// Send a warning and close the frame
			mainFrame.sendWarning("Project path has become invalid. Closing project.");
			mainFrame.dispose();

			// Open up the title page
			new TitleController();

			return false;

		}

		return true;
	}

	// Create a custom tree model
	private DefaultTreeModel customTreeModel(TreeNode root) {

		// Create a new tree model
		DefaultTreeModel treeModel = new DefaultTreeModel(root) {

			// Override the method to ensure empty folders also counts as folders
			// https://docs.oracle.com/javase/8/docs/api/javax/swing/tree/DefaultTreeModel.html

			@Override
			public boolean isLeaf(Object node) {

				// Cast the node to a tree node
				DefaultMutableTreeNode n = (DefaultMutableTreeNode) node;

				// Get the user object
				Object obj = n.getUserObject();
				if (obj instanceof File f) {

					// Directories are not leaf even if empty
					return !f.isDirectory();
				}

				// Otherwise check if it is a leaf normally
				return super.isLeaf(node);
			}

		};
		;

		// Return the tree model
		return treeModel;
	}

	// Method to connect button actions
	private void connectActionEvents() {

		// Get all the action listeners and add this class as the actionlistener
		mainFrame.getRefreshButton().addActionListener(this);
		mainFrame.getCreateBranchButton().addActionListener(this);
		mainFrame.getCreateCommitButton().addActionListener(this);
		mainFrame.getBackButton().addActionListener(this);
		mainFrame.getMergeButton().addActionListener(this);
		mainFrame.getActiveBranchComboBox().addActionListener(this);
		mainFrame.getFileTree().addMouseListener(this);

	}

	// Method to connect button actions to the branch buttons
	private void connectBranchButtonActionEvents() {

		// Loop through all buttons
		for (JButton branchButton : mainFrame.getGraphPanel().getBranchButtons().values()) {

			// Remove all action listeners
			for (ActionListener actionListener : branchButton.getActionListeners())
				branchButton.removeActionListener(actionListener);

			// Add a new one
			branchButton.addActionListener(this);

		}

	}

	// Method to build the graph initially
	private void buildGraph() {

		// Build the graph starting from the first commit created
		for (String id : repo.getOrderedCommits()) {

			// Get the commit and id
			Commit commit = repo.getCommits().get(id);

			// Add the commit
			CommitEntry commitEntry = mainFrame.getGraphPanel().addCommit(commit, id,
					repo.getBranches().get(commit.getBranchName()));

			// Assign action listeners to it
			commitEntry.getCommitButton().addActionListener(this);
			commitEntry.getCommitButton().addMouseListener(this);

		}

		// Add all branch buttons
		mainFrame.getGraphPanel().rebuildGraph(repo);

		// Connect all the action events
		connectBranchButtonActionEvents();

	}

	// Method for creating a commit
	private void createCommit() {

		// Check the project integrity
		if (!checkProjectIntegrity())
			return;
		
		// Close the merge frame if it is open
		if (mergeController!= null && mergeController.getMergeFrame() != null)
			mergeController.getMergeFrame().dispose();

		// Create the commit
		String commitId = RepoService.createCommit(repo, mainFrame.getAuthorNameTextField().getText(),
				mainFrame.getCommitMessageTextArea().getText(), dir);

		// Save repo file
		persistence.save(repo, repoFile);

		// Get the commit
		Commit commit = repo.getCommits().get(commitId);

		// Create the commit entry
		CommitEntry commitEntry = mainFrame.getGraphPanel().addCommit(commit, commitId,
				repo.getBranches().get(commit.getBranchName()));

		// Add all branch buttons
		mainFrame.getGraphPanel().rebuildGraph(repo);

		// Assign action listeners to it
		commitEntry.getCommitButton().addActionListener(this);
		commitEntry.getCommitButton().addMouseListener(this);

		// Clear create commit text field
		mainFrame.getCommitMessageTextArea().setText("");

		// Log the command
		mainFrame.log("git commit -m \"" + commit.getMessage() + "\"");

	}

	// Handle merge action
	private void handleMerge() {

		// Check the project integrity
		if (!checkProjectIntegrity())
			return;

		// Get the merge frame
		MergeFrame mergeFrame = mergeController.getMergeFrame();

		// Get the branch names
		String targetBranch = (String) mergeFrame.getTargetCombo().getSelectedItem();
		String sourceBranch = (String) mergeFrame.getSourceCombo().getSelectedItem();

		// Get the merged snapshot
		Map<String, String> mergedSnapshot = mergeController.buildMergedSnapshot();

		// Get the author and message text
		String author = mergeFrame.getAuthorNameTextField().getText();
		String message = mergeFrame.getCommitMessageTextArea().getText();

		// Get the previous branch name
		String previousBranch = repo.getCurrentBranch();

		// Create the commit
		String commitId = RepoService.mergeBranch(repo, targetBranch, sourceBranch, mergedSnapshot, author, message,
				dir);

		// Send a warning if the commit failed
		if (commitId == null) {
			mainFrame.sendWarning("Merge failed: One of the branches does not have any commmits.");
			return;
		}

		// Log the checkout command if checkout was performed
		if (!previousBranch.equals(targetBranch))
			mainFrame.log("git checkout " + targetBranch);

		// Log the merge command
		mainFrame.log("git merge " + sourceBranch);

		// Save repo file
		persistence.save(repo, repoFile);

		// Get the commit
		Commit commit = repo.getCommits().get(commitId);

		// Create the commit entry
		CommitEntry commitEntry = mainFrame.getGraphPanel().addCommit(commit, commitId,
				repo.getBranches().get(commit.getBranchName()));

		// Add all branch buttons
		mainFrame.getGraphPanel().rebuildGraph(repo);

		// Assign action listeners to it
		commitEntry.getCommitButton().addActionListener(this);
		commitEntry.getCommitButton().addMouseListener(this);
		
		// Close the merge frame
		mergeController.getMergeFrame().dispose();
		
		// Refresh the new files
		refreshFileTree();

	}

	// Method to switch the branch
	private void switchBranch(String branchName) {

		// Check project integrity
		if (!checkProjectIntegrity())
			return;
		
		// Close the merge frame if it is open
		if (mergeController!= null && mergeController.getMergeFrame() != null)
			mergeController.getMergeFrame().dispose();

		// Check if the branch name exists and
		if (branchName != null && !branchName.equals(repo.getCurrentBranch())) {

			// Check if prompt is necessary or if it is, check if the user wants to switch
			if (!promptSwitch || mainFrame.promptSwitchBranch(branchName)) {

				// Checkout the commit (which switches the branch)
				RepoService.checkoutCommit(repo, dir, repo.getBranches().get(branchName).getCommitId());
				RepoService.switchBranch(repo, branchName);

				// Save the repo and build graph
				persistence.save(repo, repoFile);

				// Update the combo box with the new branch silently
				mainFrame.getActiveBranchComboBox().setSelectedItem(repo.getCurrentBranch());

				// Rebuild the graph
				mainFrame.getGraphPanel().rebuildGraph(repo);

				// Log the command
				mainFrame.log("git checkout " + branchName);

				// Refresh the file tree
				refreshFileTree();

			}

			// Otherwise, revert back
			else {

				// Reset the active branch to the current branch
				mainFrame.getActiveBranchComboBox().setSelectedItem(repo.getCurrentBranch());

			}

		}

		// Enable prompts
		promptSwitch = true;

	}

	// Method to checkout a commit
	private void checkoutCommit(String id) {

		// Check if the project is safe
		if (!checkProjectIntegrity())
			return;

		// Close the merge frame if it is open
		if (mergeController!= null && mergeController.getMergeFrame() != null)
			mergeController.getMergeFrame().dispose();
		
		// Checkout the commit
		RepoService.checkoutCommit(repo, dir, id);

		// Silently switch the branch
		promptSwitch = false;
		mainFrame.getActiveBranchComboBox().setSelectedItem(repo.getCurrentBranch());

		// Save the repo file
		persistence.save(repo, repoFile);

		// Refresh the tree
		refreshFileTree();

		// Rebuild graph
		mainFrame.getGraphPanel().rebuildGraph(repo);

		// Send a message to the user
		mainFrame.sendCheckoutSuccess();

		// Log the command
		mainFrame.log("git checkout " + id);

		// Refresh the file tree
		refreshFileTree();

	}

	// Method to show a popup in the tree
	private void showPopup(MouseEvent e) {

		// Check if the project has integrity
		if (!checkProjectIntegrity())
			return;

		// Close the merge frame if it is open
		if (mergeController!= null && mergeController.getMergeFrame() != null)
			mergeController.getMergeFrame().dispose();

		// Select the node at the mouse position
		TreePath path = mainFrame.getFileTree().getPathForLocation(e.getX(), e.getY());

		// Check if the path exists
		if (path != null) {

			// Get the node
			DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();

			// Check if the object is a file
			Object userObject = node.getUserObject();
			if (!(userObject instanceof File))
				return;

			// Cast to a file
			File file = (File) userObject;

			// Check if the root exists
			boolean isRoot = file.equals(dir);

			// Build the menu
			mainFrame.buildPopupMenu(file, this, isRoot);
			mainFrame.getFileTree().setSelectionPath(path);

			// Show the menu
			mainFrame.getFileTreePopup().show(e.getComponent(), e.getX(), e.getY());
		}

	}

	// Method to handle double clicking a file/folder
	private void handleDoubleClick() {

		// Get the path clicked
		TreePath path = mainFrame.getFileTree().getSelectionPath();
		if (path == null)
			return;

		// Get the node clicked
		DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) path.getLastPathComponent();

		// Check if the object is a file
		Object userObject = treeNode.getUserObject();
		if (!(userObject instanceof File))
			return;

		// Cast to a file
		File file = (File) userObject;

		// Do not proceed if it is a directory
		if (file.isDirectory())
			return;

		// Same as opening a file/folder
		handleOpen();
	}

	// Method to handle file creation
	private void handleNewFile() {

		// Get the path clicked
		TreePath path = mainFrame.getFileTree().getSelectionPath();
		if (path == null)
			return;

		// Get the node clicked
		DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) path.getLastPathComponent();

		// Check if the object is a file
		Object userObject = treeNode.getUserObject();
		if (!(userObject instanceof File))
			return;

		// Cast to a file
		File file = (File) userObject;
		if (!file.isDirectory())
			return;

		// Initialize a flag variable for if it is valid
		boolean isValid = true;

		// Initialize a variable for its name
		String name = "";

		// Do this until user submits valid parameters
		do {

			// Activate the flag variable
			isValid = true;

			// Get the name from the input dialog
			name = mainFrame.showInputDialog("File name:", name);

			// Check if the name is valid
			if (name == null)
				return;
			name = name.trim();
			if (name.isEmpty())
				return;

			// Check if the file type is not supported
			if (!ProjectFolderIO.checkFileTypeSupported(name)) {

				// Send an error and remove the valid flag
				mainFrame.sendWarning("\"" + name + "\" does not have a supported extension.\nSupported extensions: "
						+ ProjectFolderIO.ALLOWED_EXT);
				isValid = false;
			}

			// Keep prompting until valid
		} while (!isValid);

		// Create the file location
		File newFile = new File(file, name);

		// Check if it already exists
		if (newFile.exists()) {
			mainFrame.sendWarning("File already exists.");
			return;
		}

		// Try to create the folder
		try {

			// Check if the new folder was created
			if (newFile.createNewFile()) {

				// Refresh the file tree
				refreshFileTree();
			} else {

				// If not created, send a warning
				mainFrame.sendWarning("Failed to create file");
			}

			// Output the error
		} catch (IOException e) {
			refreshFileTree();
			mainFrame.sendWarning("File creation failed. File tree has been refreshed.");
		}
	}

	// Method to handle folder creation
	private void handleNewFolder() {

		// Get the path clicked
		TreePath path = mainFrame.getFileTree().getSelectionPath();
		if (path == null)
			return;

		// Get the node clicked
		DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) path.getLastPathComponent();

		// Check if the object is a file
		Object userObject = treeNode.getUserObject();
		if (!(userObject instanceof File))
			return;

		// Cast to a file, escape
		File file = (File) userObject;
		if (!file.isDirectory())
			return;

		// Prompt name
		String name = mainFrame.showInputDialog("Folder name:", "");

		// Check if the name is valid
		if (name == null)
			return;
		name = name.trim();
		if (name.isEmpty())
			return;

		// Create the folder location
		File newFolder = new File(file, name);

		// Check if it already exists
		if (newFolder.exists()) {
			mainFrame.sendWarning("Folder already exists.");
			return;
		}

		// Try to create the folder
		if (newFolder.mkdir()) {
			refreshFileTree();
		} else {
			refreshFileTree();
			mainFrame.sendWarning("File creation failed. File tree has been refreshed.");
		}

	}

	// Method to handle file/folder deletion
	private void handleDelete() {

		// Get the path clicked
		TreePath path = mainFrame.getFileTree().getSelectionPath();
		if (path == null)
			return;

		// Get the node clicked
		DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) path.getLastPathComponent();

		// Check if the object is a file
		Object userObject = treeNode.getUserObject();
		if (!(userObject instanceof File))
			return;

		// Cast to a file
		File file = (File) userObject;

		// Get user confirmation
		boolean confirmed = mainFrame.promptDeleteFile(file.getName());

		// Check if user confirmed
		if (confirmed) {

			try {

				// Delete the file/folder
				ProjectFolderIO.deleteRecursively(file, false);

				// Get its parent
				DefaultMutableTreeNode parent = (DefaultMutableTreeNode) treeNode.getParent();

				// Notify its parent that it was changed
				if (parent != null) {

					// Get its index
					int index = parent.getIndex(treeNode);

					// Remove the node
					treeNode.removeFromParent();

					// Notify the parent with the new changes
					((DefaultTreeModel) mainFrame.getFileTree().getModel()).nodesWereRemoved(parent,
							new int[] { index }, new Object[] { treeNode });
				}

				// Check if delete worked
			} catch (Exception ex) {
				refreshFileTree();
				mainFrame.sendWarning("Deletion failed. File tree has been refreshed.");
			}

		}
	}

	// Method to handle renaming action
	private void handleRename() {

		// Get the path clicked
		TreePath path = mainFrame.getFileTree().getSelectionPath();
		if (path == null)
			return;

		// Get the node clicked
		DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) path.getLastPathComponent();

		// Check if the object is a file
		Object userObject = treeNode.getUserObject();
		if (!(userObject instanceof File))
			return;

		// Cast to a file
		File file = (File) userObject;

		// Create a flag for the valid
		boolean isValid = true;

		// Create a name
		String name = "";

		// Keep trying until user enters valid data
		do {

			// Trigger the flag
			isValid = true;

			// Get the name from the input dialog
			name = mainFrame.showInputDialog("Enter new name:", file.getName());

			// Check if the name is valid
			if (name == null)
				return;
			name = name.trim();
			if (name.isEmpty())
				return;

			// Check if the file type is supported
			if (!file.isDirectory() && !ProjectFolderIO.checkFileTypeSupported(name)) {
				mainFrame.sendWarning("\"" + name + "\" does not have a supported extension.\nSupported extensions: "
						+ ProjectFolderIO.ALLOWED_EXT);
				isValid = false;
			}

			// Keep repeating until valid
		} while (!isValid);

		// Create a new file for the renamed file
		File newFile = new File(file.getParent(), name);

		// If it already exists, send warning
		if (newFile.exists()) {
			mainFrame.sendWarning(name + " already exists.");
			return;
		}

		// Try this if it has no errors
		try {

			// Move the file to the new file, essentially renaming it
			Files.move(file.toPath(), newFile.toPath(), StandardCopyOption.ATOMIC_MOVE);

			// Update the node
			treeNode.setUserObject(newFile);

			// Notify model
			((DefaultTreeModel) mainFrame.getFileTree().getModel()).nodeChanged(treeNode);

			// Show warning if action failed
		} catch (Exception e) {
			refreshFileTree();
			mainFrame.sendWarning("Renaming failed. File tree has been refreshed.");
		}

	}

	// Handling opening a file/folder
	private void handleOpen() {
		
		// Check the project intergrity
		if (!checkProjectIntegrity())
			return;

		// Get the path clicked
		TreePath path = mainFrame.getFileTree().getSelectionPath();
		if (path == null)
			return;

		// Get the node clicked
		DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) path.getLastPathComponent();

		// Check if the object is a file
		Object userObject = treeNode.getUserObject();
		if (!(userObject instanceof File))
			return;

		// Cast to a file
		File file = (File) userObject;
		
		// Check if it is a folder
		if (file.isDirectory()) {
			
			// Open it in file explorer or default file browser
			try {
				Desktop.getDesktop().open(file);
			} catch (IOException e) {
				e.printStackTrace();
			}
			
		// Otherwise, it is a file
		} else {

			// Get the file contents
			String fileContents = "";
			try {
				// Read from the file
				fileContents = Files.readString(file.toPath());
			} catch (IOException e) {
				e.printStackTrace();
				return;
			}
			
			// Get the relative path to the directory
			String relativePath = dir.toPath().relativize(file.toPath()).toString();
			
			// Open it with the preview frame
			new PreviewFrame(dir, relativePath, fileContents, true);
		}

	}

	// Method to show a preview of the path
	private void showPreview(String id, String path) {

		// Get the commit and file contents
		Commit commit = repo.getCommits().get(id);
		String fileContents = commit.getSnapshot().get(path);

		// Create a preview frame
		new PreviewFrame(dir, path, fileContents, false);

	}

	// Method to open merge frame
	private void openMergeFrame() {

		// If the merge frame exists, close it
		if (mergeController != null && mergeController.getMergeFrame() != null)
			mergeController.getMergeFrame().dispose();

		// Create a new merge controller
		mergeController = new MergeController(repo, this);

		// Add the actionlisteners to the frame
		mergeController.getMergeFrame().getCreateCommitButton().addActionListener(this);
		mergeController.getMergeFrame().getTargetCombo().addActionListener(this);
		mergeController.getMergeFrame().getSourceCombo().addActionListener(this);

	}

	// Method called when an action occurs
	@Override
	public void actionPerformed(ActionEvent e) {

		// Check which button the user clicked
		if (e.getSource() == mainFrame.getRefreshButton()) {

			// Refresh
			refreshFileTree();

			// Check if user wants to switch the active branch
		} else if (e.getSource() == mainFrame.getActiveBranchComboBox()) {

			// Get the selected branch name
			String selected = (String) mainFrame.getActiveBranchComboBox().getSelectedItem();

			// Switch the branch
			switchBranch(selected);

			// Check if user wants to create a new branch
		} else if (e.getSource() == mainFrame.getCreateBranchButton()) {

			// Get the branch name
			String branchName = mainFrame.getBranchNameTextField().getText();

			// Check if the branch name is empty
			if (mainFrame.getBranchNameTextField().isEmpty()) {

				// Send a warning
				mainFrame.sendWarning("Branch name cannot be empty.");

				// Check if the branch name already exists
			} else if (repo.getBranches().containsKey(branchName)) {

				// Send a warning
				mainFrame.sendWarning("Branch name already exists.");

				// Check if the user confirms to create a branch
			} else {

				// Check the project integrity
				if (!checkProjectIntegrity())
					return;
				
				// Close the merge frame if it is open
				if (mergeController!= null && mergeController.getMergeFrame() != null)
					mergeController.getMergeFrame().dispose();

				// Get the user's choice
				int choice = mainFrame.promptCreateBranch(branchName);

				// Check the user choice
				switch (choice) {

				// User clicks Cancel
				case 2:
					return;

				// User clicks Create and Switch
				case 1:

					// Create the branch
					RepoService.createBranch(repo, branchName);

					// Log the command
					mainFrame.log("git branch " + branchName);

					// Add the branch to the combo box
					mainFrame.getActiveBranchComboBox().addItem(branchName);

					// Rebuild the graph
					mainFrame.getGraphPanel().rebuildGraph(repo);

					// Switch the branch
					mainFrame.getActiveBranchComboBox().setSelectedItem(branchName);

					break;

				// User clicks Create
				case 0:

					// Create the branch
					RepoService.createBranch(repo, branchName);

					// Log the command
					mainFrame.log("git branch " + branchName);

					// Rebuild the graph
					mainFrame.getGraphPanel().rebuildGraph(repo);

					// Add the branch to the combo box
					mainFrame.getActiveBranchComboBox().addItem(branchName);

					// Refresh the file tree
					refreshFileTree();

					break;

				}

				// Connect the branch button's new action events
				connectBranchButtonActionEvents();

				// Save the repo file
				persistence.save(repo, repoFile);

				// Clear the field
				mainFrame.getBranchNameTextField().setText("");

			}

			// Check if user wants to create commit
		} else if (e.getSource() == mainFrame.getCreateCommitButton()) {

			// Check if user name is empty
			if (mainFrame.getAuthorNameTextField().isEmpty()) {

				// Send a warning
				mainFrame.sendWarning("Author name cannot be empty.");

				// Check if commit mssage is empty
			} else if (mainFrame.getCommitMessageTextArea().isEmpty()) {

				// Send a warning
				mainFrame.sendWarning("Commit message cannot be empty.");

				// Check if head is detached
			} else if (mainFrame.getGraphPanel().isDetached()) {

				// Send a warning
				mainFrame.sendWarning("Cannot create commits in a detached head state.\n"
						+ "Please create a new branch or switch to a branch.");

				// Prompt the user if they want to make the commit
			} else if (mainFrame.promptCreateCommit(repo.getCurrentBranch())) {

				// Create a commit
				createCommit();

			}

			// Check if user wants to go back to menu
		} else if (e.getSource() == mainFrame.getBackButton()) {

			// Close the frame and go to menu
			mainFrame.dispose();
			new TitleController();

			// Check if user wants to create a merge
		} else if (e.getSource() == mainFrame.getMergeButton()) {

			// Open the merging frame
			openMergeFrame();

			// Check if the command is long enough and says checkout
		} else if (e.getActionCommand().length() > 8 && e.getActionCommand().substring(0, 8).equals("CHECKOUT")) {

			// Get the id from the last characters of the command
			String id = e.getActionCommand().substring(9);

			// Ask for checkout
			if (mainFrame.promptCheckoutCommit(id)) {

				// Checkout the commit
				checkoutCommit(id);

			}

			// Check if the command is long enough and says preview
		} else if (e.getActionCommand().length() > 7 && e.getActionCommand().substring(0, 7).equals("PREVIEW")) {

			// Get the id from the last characters of the command
			String id = e.getActionCommand().substring(8, 15);
			String path = e.getActionCommand().substring(16);

			// Preview
			showPreview(id, path);

			// Check if the target combo box was changed
		} else if (mergeController != null && mergeController.getMergeFrame() != null
				&& e.getSource() == mergeController.getMergeFrame().getTargetCombo()) {

			// Send a warning
			mergeController.handleTargetChange();

			// Check if the source combo box was changed
		} else if (mergeController != null && mergeController.getMergeFrame() != null
				&& e.getSource() == mergeController.getMergeFrame().getSourceCombo()) {

			// Send a warning
			mergeController.handleSourceChange();

			// Check if the commit
		} else if (mergeController != null && mergeController.getMergeFrame() != null
				&& e.getSource() == mergeController.getMergeFrame().getCreateCommitButton()) {

			// Get the merge frame
			MergeFrame mergeFrame = mergeController.getMergeFrame();

			// Check if user name is empty
			if (mergeFrame.getAuthorNameTextField().isEmpty()) {

				// Send a warning
				mainFrame.sendWarning("Author name cannot be empty.");

				// Check if commit mssage is empty
			} else if (mergeFrame.getCommitMessageTextArea().isEmpty()) {

				// Send a warning
				mainFrame.sendWarning("Commit message cannot be empty.");

				// Check if there are not enough branches
			} else if (repo.getBranches().size() < 2) {

				// Send a warning
				mainFrame.sendWarning("Not enough branches to perform merge.");

				// Check if user wants to create the commit
			} else if (mainFrame.promptCreateCommit(repo.getCurrentBranch())) {

				// Handle the merging
				handleMerge();

			}

		} else {

			// Check if it is a command for a menu option for the file tree
			String command = e.getActionCommand();

			// Check which command it was and process the command accordingly
			switch (command) {
			case "OPEN":
				handleOpen();
				return;
			case "RENAME":
				handleRename();
				return;
			case "DELETE":
				handleDelete();
				return;
			case "NEW_FOLDER":
				handleNewFolder();
				return;
			case "NEW_FILE":
				handleNewFile();
				return;
			}

			// Check if it is one of the commit nodes that was clicked
			for (CommitEntry commitEntry : mainFrame.getGraphPanel().getCommitEntries()) {

				// Check if the commit node was clicked
				if (e.getSource() == commitEntry.getCommitButton()) {

					// Open a new commit info frame
					CommitFrame commitFrame = new CommitFrame(repo.getCommits().get(commitEntry.getId()),
							commitEntry.getId());

					// Bind checkout button
					commitFrame.getCheckoutButton().addActionListener(this);

					// Assign the id as an action command to know which commit to checkout
					// https://stackoverflow.com/questions/8214958/the-getsource-and-getactioncommand
					commitFrame.getCheckoutButton().setActionCommand("CHECKOUT:" + commitEntry.getId());

					// Get the file buttons
					HashMap<String, FileRowPanel> rows = commitFrame.getSnapshotPanel().getRows();

					// Get all the rows in rows mapping
					for (Entry<String, FileRowPanel> fileRow : rows.entrySet()) {

						// Add action listeners
						JButton button = fileRow.getValue().getFileButton();
						button.addActionListener(this);

					}

					return;

				}

			}

			// Check if it is one of the branch buttons that was clicked
			for (Entry<String, JButton> branchButton : mainFrame.getGraphPanel().getBranchButtons().entrySet()) {

				// Check if the button clicked was the branch button
				if (e.getSource() == branchButton.getValue()) {

					// Switch to the branch
					switchBranch(branchButton.getKey());

					return;

				}

			}

		}

	}

	// Handle mouse clicks
	@Override
	public void mouseClicked(MouseEvent e) {

		// Check if the file tree was double clicked
		if (e.getSource() == mainFrame.getFileTree() && e.getClickCount() == 2)

			// Handle double click
			handleDoubleClick();
	}

	// Handle mouse presses
	@Override
	public void mousePressed(MouseEvent e) {

		// Check if the mouse was right clicked on the file tree
		if (e.getSource() == mainFrame.getFileTree() && e.isPopupTrigger())

			// Show a pop up
			showPopup(e);

	}

	// Handle mouse releases
	@Override
	public void mouseReleased(MouseEvent e) {

		// Check if the file tree was right click released
		if (e.getSource() == mainFrame.getFileTree() && e.isPopupTrigger())

			// Show a pop up
			showPopup(e);
	}

	// Check if the mouse hovered over a
	@Override
	public void mouseEntered(MouseEvent e) {

		// Iterate through all commit entries in the graph
		for (CommitEntry commitEntry : mainFrame.getGraphPanel().getCommitEntries()) {

			// Check if the commit button was hovered
			if (e.getSource() == commitEntry.getCommitButton()) {

				// Highlight the commit entry
				mainFrame.getGraphPanel().highlightCommitEntry(repo, commitEntry);
				return;
			}
		}

	}

	// Check if the mouse was exited
	@Override
	public void mouseExited(MouseEvent e) {

		// Iterate through all commit entries in the graph
		for (CommitEntry commitEntry : mainFrame.getGraphPanel().getCommitEntries()) {

			// Check if the commit button was unhovered
			if (e.getSource() == commitEntry.getCommitButton()) {

				// Show all the entries back again
				mainFrame.getGraphPanel().showAll();
				return;
			}
		}

	}

}

