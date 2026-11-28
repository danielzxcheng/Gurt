package model;

// Necessary imports
import java.util.ArrayList;
import java.util.HashMap;

// This class stores info regarding a specific commit
// It is an essential part of Git
public class Commit {

	// Fields
	private String message;
	private String timeCreated;
	private String author;
	private String branchName;
	private ArrayList<String> parents;
	private HashMap<String, String> snapshot;

	// Empty Constructor for Json parsing
	public Commit() {
	}

	// Overloaded constructor
	public Commit(int number, String message, String timeCreated, String author, String branchName,
			ArrayList<String> parents, HashMap<String, String> snapshot) {
		super();
		this.message = message;
		this.timeCreated = timeCreated;
		this.author = author;
		this.branchName = branchName;
		this.parents = parents;
		this.snapshot = snapshot;
	}

	// Getters and setters

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getTimeCreated() {
		return timeCreated;
	}

	public void setTimeCreated(String timeCreated) {
		this.timeCreated = timeCreated;
	}

	public ArrayList<String> getParents() {
		return parents;
	}

	public void setParents(ArrayList<String> parents) {
		this.parents = parents;
	}

	public HashMap<String, String> getSnapshot() {
		return snapshot;
	}

	public void setSnapshot(HashMap<String, String> snapshot) {
		this.snapshot = snapshot;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}

	// To string method
	@Override
	public String toString() {
		return "Commit [message=" + message + ", timeCreated=" + timeCreated + ", author=" + author + ", branchName="
				+ branchName + ", parents=" + parents + ", snapshot=" + snapshot + "]";
	}

}
