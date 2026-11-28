package controller;

// Necessary imports
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import model.Branch;
import model.Commit;
import model.Repository;

/**
 * Class responsible for simulating git behaviour
 * It implements many git commands such as new commit, new branch, merging, etc.
 *
 */
public class RepoService {

	// Constant date formatter
	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	// Generate a 7 character id randomly to mimic git ids
	// https://stackoverflow.com/questions/1389736/how-do-i-create-a-unique-id-in-java
	public static String generateId() {

		// Return the id
		return UUID.randomUUID().toString().substring(0, 7);

	}

	// Method to create a new commit
	public static String createCommit(Repository repo, String author, String message, File dir) {

		// Generate new id
		String id = generateId();

		// Take a snapshot
		HashMap<String, String> snapshot = ProjectFolderIO.createSnapshot(dir);

		// Create an arraylist for the parent ids
		ArrayList<String> parentIds = new ArrayList<>();
		parentIds.add(repo.getCurrentHeadId());

		// Get the current time
		String timeCreated = ZonedDateTime.now().format(DATE_TIME_FORMATTER);

		// Create the commit object
		Commit commit = new Commit(repo.getCommits().size(), message, timeCreated, author, repo.getCurrentBranch(),
				parentIds, snapshot);

		// Add the commit to the repository
		repo.getCommits().put(id, commit);
		repo.getOrderedCommits().add(id);

		// Update references
		// Change the repository's head commit to this commit
		repo.setCurrentHeadId(id);

		// Change the repository's current branch commit to this commit
		repo.getBranches().get(repo.getCurrentBranch()).setCommitId(id);

		// Return the commit id
		return id;

	}

	// Method to merge two branches
	public static String mergeBranch(Repository repo, String targetBranch, String sourceBranch,
			Map<String, String> mergedSnapshot, String author, String message, File dir) {

		// Check if any information is missing or is invalid
		if (repo == null || targetBranch == null || sourceBranch == null || targetBranch.equals(sourceBranch))
			return null;

		// Get the branches and check if they are valid
		Branch target = repo.getBranches().get(targetBranch);
		Branch source = repo.getBranches().get(sourceBranch);
		if (target == null || source == null)
			return null;

		// Get the branches' head commit ids and check if they are valid
		String targetHeadId = target.getCommitId();
		String sourceHeadId = source.getCommitId();
		if (targetHeadId == null || sourceHeadId == null)
			return null;

		// Set the default commit message if it is missing
		if (message == null || message.trim().isEmpty()) {
			message = "Merge branch '" + sourceBranch + "' into " + targetBranch;
		}

		// Generate new commit id
		String id = generateId();

		// Get the snapshot
		Map<String, String> snapshot = new HashMap<>();
		if (mergedSnapshot != null)
			snapshot = new HashMap<>(mergedSnapshot);

		// Build parent list
		ArrayList<String> parentIds = new ArrayList<>();
		parentIds.add(targetHeadId);
		parentIds.add(sourceHeadId);

		// Get the timestamp
		String timeCreated = ZonedDateTime.now().format(DATE_TIME_FORMATTER);

		// Create merge commit object
		Commit commit = new Commit(repo.getCommits().size(), message, timeCreated, author, targetBranch, parentIds,
				new HashMap<>(snapshot));

		// Add the commit to repository
		repo.getCommits().put(id, commit);
		repo.getOrderedCommits().add(id);

		// Update the target branch header and move the repo head to the commit
		repo.getBranches().get(targetBranch).setCommitId(id);
		repo.setCurrentBranch(targetBranch);
		repo.setCurrentHeadId(id);

		// Checkout to that commit
		checkoutCommit(repo, dir, id);

		// Return the id
		return id;
	}

	// Method to checkout a commit
	public static void checkoutCommit(Repository repo, File dir, String checkoutId) {

		// Return if directory doesn't exist or isn't a directory
		if (!dir.exists() || !dir.isDirectory())
			return;

		// Declare the snapshots
		Map<String, String> newSnapshot = new HashMap<>();

		// Check if the checkout id exists
		if (checkoutId != null) {

			// Get the checkout commit
			Commit newCommit = repo.getCommits().get(checkoutId);

			// Get the snapshots
			newSnapshot = newCommit.getSnapshot();

		}

		// Get the root
		Path root = dir.toPath();

		// Delete the files that were in the old snapshot and not in the new one
		try {
			ProjectFolderIO.deleteOld(dir, false);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		// Overwrite all files in the new snapshot
		ProjectFolderIO.writeNew(root, newSnapshot);

		// Change the head id
		repo.setCurrentHeadId(checkoutId);

		// Update the active branch based on the current head commit
		updateBranch(repo);

	}

	// Method to create a new branch
	public static void createBranch(Repository repo, String branchName) {

		// Create the branch and add it to the repo
		Branch branch = new Branch(repo.getBranches().size(), repo.getCurrentHeadId());
		repo.getBranches().put(branchName, branch);

	}

	// Method to switch the active branch
	public static void switchBranch(Repository repo, String branchName) {

		// Set repo current branch and head id
		repo.setCurrentBranch(branchName);

	}

	// Update the active branch based on the current head commit
	private static void updateBranch(Repository repo) {

		// Get the head commit
		Commit headCommit = repo.getCommits().get(repo.getCurrentHeadId());

		// Check if it exists
		if (headCommit == null) {
			switchBranch(repo, null);
			return;
		}

		// Get the head branch
		Branch headBranch = repo.getBranches().get(headCommit.getBranchName());

		// Switch the branch according to the current head Id
		if (headBranch.getCommitId().equals(repo.getCurrentHeadId())) {
			switchBranch(repo, headCommit.getBranchName());
		} else {
			switchBranch(repo, null);
		}

	}

}
