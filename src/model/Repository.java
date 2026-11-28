package model;

// Necessary imports
import java.util.HashMap;
import java.util.Queue;

// This class stores data of all the commits, all branches, branch pointers and head pointers
// It is an essential part of Git
public class Repository {

	// Fields
	private String currentBranch;
	private String currentHeadId;
	private Queue<String> orderedCommits;
	private HashMap<String, Commit> commits; // Commit ID to commit object
	private HashMap<String, Branch> branches; // Branch name to branch object

	// Empty constructor for Json parsing
	public Repository() {
	}

	// Overloaded constructor
	public Repository(String currentBranch, String currentHeadId, Queue<String> orderedCommits,
			HashMap<String, Commit> commits, HashMap<String, Branch> branches) {
		super();
		this.currentBranch = currentBranch;
		this.currentHeadId = currentHeadId;
		this.orderedCommits = orderedCommits;
		this.commits = commits;
		this.branches = branches;
	}

	// Getters and setters
	public Queue<String> getOrderedCommits() {
		return orderedCommits;
	}

	public void setOrderedCommits(Queue<String> orderedCommits) {
		this.orderedCommits = orderedCommits;
	}

	public String getCurrentBranch() {
		return currentBranch;
	}

	public void setCurrentBranch(String currentBranch) {
		this.currentBranch = currentBranch;
	}

	public HashMap<String, Commit> getCommits() {
		return commits;
	}

	public void setCommits(HashMap<String, Commit> commits) {
		this.commits = commits;
	}

	public HashMap<String, Branch> getBranches() {
		return branches;
	}

	public void setBranches(HashMap<String, Branch> branches) {
		this.branches = branches;
	}

	public String getCurrentHeadId() {
		return currentHeadId;
	}

	public void setCurrentHeadId(String currentHeadId) {
		this.currentHeadId = currentHeadId;
	}

	// To string method for debugging
	@Override
	public String toString() {
		return "Repository [currentBranch=" + currentBranch + ", currentHeadId=" + currentHeadId + ", orderedCommits="
				+ orderedCommits + ", commits=" + commits + ", branches=" + branches + "]";
	}

}
