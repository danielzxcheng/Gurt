package model;

/** This class is responsible for holding the branch number and commit id
 *  It is an essential part of Git
*/
public class Branch {

	// Fields
	private int number;
	private String commitId;

	// Empty constructor for JSON parsing
	public Branch() {
	}

	// Overloaded constructor
	public Branch(int number, String commitId) {
		super();
		this.number = number;
		this.commitId = commitId;
	}

	// Getters and setters
	public int getNumber() {
		return number;
	}

	public void setNumber(int number) {
		this.number = number;
	}

	public String getCommitId() {
		return commitId;
	}

	public void setCommitId(String commitId) {
		this.commitId = commitId;
	}

	// To String method
	@Override
	public String toString() {
		return "Branch [number=" + number + ", commitId=" + commitId + "]";
	}

}
