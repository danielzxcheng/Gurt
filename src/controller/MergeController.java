package controller;

// Necessary imports
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import model.Commit;
import model.Repository;
import view.FileRowPanel;
import view.MergeFrame;

/**
 * This class is responsible for managing the merging frame
 * It connects the button actions to the main actionlistener
 * It allows the user to choose which files to include in a merge conflict
 *
 */
public class MergeController {

	// Create an enum for the side a snapshot is on
	private enum Side {
		TARGET, SOURCE
	}

	// Fields
	private Repository repo;
	private ActionListener actionListener;

	// Initialize path mapping
	private Map<String, Side> selectionByPath = new HashMap<>();
	private Map<String, String> targetSnapshot = new HashMap<>();
	private Map<String, String> sourceSnapshot = new HashMap<>();

	// Initialize merging frame
	private MergeFrame mergeFrame;

	// Constructor called upon class initialization
	public MergeController(Repository repo, ActionListener actionListener) {
		this.repo = repo;
		this.actionListener = actionListener;

		// Create the merge frame
		mergeFrame = new MergeFrame(repo);

		// Refresh the source list
		refreshSourceList();

		// Update the conflict panels
		updateConflictsPanels();

	}

	// Utility methods

	// Method to refreshing the source list
	private void refreshSourceList() {

		// Remove all items from the combo box
		mergeFrame.getSourceCombo().removeAllItems();

		// Get the target branch from the selected combobox item
		String target = (String) mergeFrame.getTargetCombo().getSelectedItem();

		// Iterate through all branches
		for (String branch : repo.getBranches().keySet())

			// Check if there is no target or the branch is not the same as the target
			if (target == null || !branch.equals(target))

				// Add it
				mergeFrame.getSourceCombo().addItem(branch);

	}

	// Method to update the conflict panels
	private void updateConflictsPanels() {

		// Get the branch names
		String targetBranch = (String) mergeFrame.getTargetCombo().getSelectedItem();
		String sourceBranch = (String) mergeFrame.getSourceCombo().getSelectedItem();

		// Exit if the branches don't exist
		if (targetBranch == null || sourceBranch == null)
			return;

		// Get the target commit id from the branch head pointer
		String targetCommitId = repo.getBranches().get(targetBranch).getCommitId();
		String sourceCommitId = repo.getBranches().get(sourceBranch).getCommitId();

		// Exit if the branch commits don't exist
		if (targetCommitId == null || sourceCommitId == null)
			return;

		// Get the commits of the
		Commit targetCommit = repo.getCommits().get(targetCommitId);
		Commit sourceCommit = repo.getCommits().get(sourceCommitId);

		// Exit if the commit does not exist
		if (targetCommit == null || sourceCommit == null)
			return;

		// Get the target snapshot and the source snapshot
		targetSnapshot = targetCommit.getSnapshot();
		sourceSnapshot = sourceCommit.getSnapshot();

		// Initialize the path mappings
		Map<String, String> targetView = new HashMap<>();
		Map<String, String> sourceView = new HashMap<>();

		// Create the set of all paths and add all the paths
		Set<String> allPaths = new HashSet<>();
		allPaths.addAll(targetSnapshot.keySet());
		allPaths.addAll(sourceSnapshot.keySet());

		// Go through all the paths
		for (String path : allPaths) {

			// Get the contents of the snapshots
			String targetContents = targetSnapshot.get(path);
			String sourceContents = sourceSnapshot.get(path);

			// Put the mapping to the path and contents if it exists
			if (targetContents != null)
				targetView.put(path, targetContents);
			if (sourceContents != null)
				sourceView.put(path, sourceContents);

			// Check if the path is already contained
			if (!selectionByPath.containsKey(path)) {

				// Check if the target contents exist and the source contents don't exist
				if (targetContents != null && sourceContents == null)

					// Put the path to the target side
					selectionByPath.put(path, Side.TARGET);

				// Check if the target contents don't exist and the source contents exist
				else if (targetContents == null && sourceContents != null)

					// Put the path to the source side
					selectionByPath.put(path, Side.SOURCE);

				// Otherwise, default to putting it on the target side
				else
					selectionByPath.put(path, Side.TARGET);
			}
		}

		// Recreate the snapshot panels based on the new snapshots
		mergeFrame.getTargetPanel().createSnapshotPanel(targetCommitId, targetSnapshot, true);
		mergeFrame.getSourcePanel().createSnapshotPanel(sourceCommitId, sourceSnapshot, true);

		// Reattach the action listeners
		attachActionListeners();
		attachSnapshotPanelListeners();

		// Refresh the selection ui
		refreshSelectionUI();

		// Refresh the frame
		mergeFrame.revalidate();
		mergeFrame.repaint();
	}

	// Method to attach action listeners
	private void attachActionListeners() {

		// Iterate through every row and add an action listener
		for (FileRowPanel row : mergeFrame.getTargetPanel().getRows().values())
			row.getFileButton().addActionListener(actionListener);
		for (FileRowPanel row : mergeFrame.getSourcePanel().getRows().values())
			row.getFileButton().addActionListener(actionListener);

	}

	// Method to attach action listeners to the selected panel
	private void attachSnapshotPanelListeners() {

		// Iterate through every path and row in the target panel
		for (Entry<String, FileRowPanel> pathEntry : (mergeFrame.getTargetPanel().getRows().entrySet())) {

			// Get the path and row
			String path = pathEntry.getKey();
			FileRowPanel row = pathEntry.getValue();

			// Add actionlisteners to every row
			for (ActionListener actionListener : row.getUseButton().getActionListeners())
				row.getUseButton().removeActionListener(actionListener);

			// Add an actionlistener to the 'use' button
			row.getUseButton().addActionListener(event -> {

				// Put the path and the set the side as the target
				selectionByPath.put(path, Side.TARGET);

				// Refresh the selection ui
				refreshSelectionUI();

			});

		}

		// Iterate through every path and row in the source panel
		for (Entry<String, FileRowPanel> pathEntry : (mergeFrame.getSourcePanel().getRows().entrySet())) {

			// Get the path and row
			String path = pathEntry.getKey();
			FileRowPanel row = pathEntry.getValue();

			// Add actionlisteners to every row
			for (ActionListener actionListener : row.getUseButton().getActionListeners())
				row.getUseButton().removeActionListener(actionListener);

			// Add an actionlistener to the 'use' button
			row.getUseButton().addActionListener(event -> {

				// Put the path and the set the side as the source
				selectionByPath.put(path, Side.SOURCE);

				// Refresh the selection ui
				refreshSelectionUI();

			});

		}

		// Set the text of the commit message using the selected branches
		mergeFrame.getCommitMessageTextArea().setText("Merge branch '" + mergeFrame.getSourceCombo().getSelectedItem()
				+ "' into " + mergeFrame.getTargetCombo().getSelectedItem());
	}

	// Method to refresh the selected UI
	private void refreshSelectionUI() {

		// Iterate through each path and row mapping of the target panel
		for (Entry<String, FileRowPanel> pathEntry : mergeFrame.getTargetPanel().getRows().entrySet()) {

			// Get the path
			String path = pathEntry.getKey();

			// Select it if it is on the target side
			boolean selected = selectionByPath.get(path) == Side.TARGET;
			pathEntry.getValue().setUseSelected(selected);
		}

		// Iterate through each path and row mapping of the source panel
		for (Entry<String, FileRowPanel> pathEntry : mergeFrame.getSourcePanel().getRows().entrySet()) {

			// Get the path
			String path = pathEntry.getKey();

			// Select it if it is on the source side
			pathEntry.getValue().setUseSelected(selectionByPath.get(path) == Side.SOURCE);
		}
	}

	// Helper method for building the merged snapshot
	public Map<String, String> buildMergedSnapshot() {

		// Initialize the merged snapshot map
		Map<String, String> merged = new HashMap<>();

		// Iterate through all paths in the selected paths
		for (Entry<String, Side> pathEntry : selectionByPath.entrySet()) {

			// Get the path and the side it is on
			String path = pathEntry.getKey();
			Side side = pathEntry.getValue();

			// Check which side it is on
			if (side == Side.TARGET) {

				// Get the snapshot and put it in the merged snapshot
				String snapshot = targetSnapshot.get(path);
				if (snapshot != null)
					merged.put(path, snapshot);

				// Otherwise, it is on the source side
			} else {

				// Get the snapshot and put it in the merged snapshot
				String snapshot = sourceSnapshot.get(path);
				if (snapshot != null)
					merged.put(path, snapshot);
			}
		}

		// Send the merged snapshot
		return merged;
	}

	// Method to handle when the target combobox is changed
	public void handleTargetChange() {

		// Refresh the source list
		refreshSourceList();

		// Clear the paths
		selectionByPath.clear();

		// Update the conflict panels
		updateConflictsPanels();
	}

	// Method to handle when the source combobox is changed
	public void handleSourceChange() {

		// Clear the paths
		selectionByPath.clear();

		// Update the conflict panels
		updateConflictsPanels();

	}

	// Getters and setters
	public MergeFrame getMergeFrame() {
		return mergeFrame;
	}

	public void setMergeFrame(MergeFrame mergeFrame) {
		this.mergeFrame = mergeFrame;
	}

}
