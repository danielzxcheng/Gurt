package view;

// Necessary imports
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import javax.swing.*;

import model.Branch;
import model.Commit;
import model.Repository;

/**
 * Class to display the graph of commits to the user
 * It is shown on the main frame
 * It hosts many utility methods related to the UI
 *
 */
public class GraphPanel extends JPanel {

	// Used for placing elements onto the panel
	private int lowestPos = 10;

	// Used for finding the width of the scroll bar
	private int widestPos = 0;

	// State for whether the head is attached or not
	private boolean isDetached;

	// UI elements
	
	// Commit UI to display to the user
	private ArrayList<CommitEntry> commitEntries = new ArrayList<>(); 
	
	// Branch name mapped to button object
	private HashMap<String, JButton> branchButtons = new HashMap<>(); 
	
	// Lines for connection between children and parents
	private ArrayList<Point[]> lines = new ArrayList<>(); 
	
	// 'No commits'
	private JLabel noCommitsLabel; 
	
	// 'HEAD' label
	private JLabel headLabel; 
	
	// Panel that shows when hovering over commit entry
	private JPanel infoPanel; 
	
	// Author name next to 'author' label
	private JLabel authorValue; 
	
	// Time next to 'time' label
	private JLabel timeValue; 

	// Color cycle for branch colors
	private final Color[] COLORS = new Color[] { Color.decode("#ff828f"), Color.decode("#82ffd3"),
			Color.decode("#829dff"), Color.decode("#fbff82"), Color.decode("#f982ff"), };

	// Constructor method
	public GraphPanel() {

		// Set frame properties
		setPreferredSize(new Dimension(600, 600));
		setBackground(UIUtils.PRIMARY_COLOR);
		setLayout(null);

		// Show a label saying there are no commits yet
		noCommitsLabel = new JLabel("No commits yet, start by creating a new one.", SwingConstants.CENTER);
		noCommitsLabel.setForeground(Color.WHITE);
		noCommitsLabel.setBounds(0, 0, 680, 50);
		add(noCommitsLabel);

		// Set head label properties but don't set position
		headLabel = new JLabel("< HEAD");
		headLabel.setFont(new Font("Courier New", Font.PLAIN, 17));
		headLabel.setForeground(Color.WHITE);
		add(headLabel);

		// Create the info panel
		infoPanel = new JPanel();
		infoPanel.setLayout(null);

		// Create the author label
		JLabel authorLabel = new JLabel("Author:");
		authorLabel.setFont(authorLabel.getFont().deriveFont(Font.BOLD));
		authorLabel.setBounds(10, 10, 60, 20);
		infoPanel.add(authorLabel);

		// Create the author value label
		authorValue = new JLabel("");
		authorValue.setBounds(100, 10, 200, 20);
		infoPanel.add(authorValue);

		// Create the time label
		JLabel timeLabel = new JLabel("Time Created:");
		timeLabel.setFont(timeLabel.getFont().deriveFont(Font.BOLD));
		timeLabel.setBounds(10, 40, 100, 20);
		infoPanel.add(timeLabel);

		// Create the time value label
		timeValue = new JLabel("");
		timeValue.setBounds(100, 40, 200, 20);
		infoPanel.add(timeValue);

		// Add the info panel
		add(infoPanel);

	}

	// Utility methods

	// Helper method to calculate commit bounds
	private Rectangle calculateCommitBounds(int branchNumber, int commitNumber, JLabel label) {

		// Increase the lowest position
		lowestPos += 60;

		// Get the font related data
		// https://docs.oracle.com/javase/8/docs/api/java/awt/FontMetrics.html
		FontMetrics fm = label.getFontMetrics(label.getFont());
		String text = label.getText();

		// Calculate the width based on the width of the string
		int width = fm.stringWidth(text) + 75;
		
		// Recalculate the widest position
		widestPos = Math.max(widestPos, 175 + branchNumber * 50 + Math.min(500, width));

		// X value dependent on the branch number
		// Y value dependent on the commit number
		// Width dependent on the length of the message
		return new Rectangle(45 + branchNumber * 50, lowestPos - 40, width, 40);
	}

	// Helper method to calculate branch button bounds
	private Rectangle calculateBranchBounds(int branchNumber, int commitNumber, JComponent component) {

		// Increase the lowest position
		lowestPos += 25;

		// Initialize the font related variables
		FontMetrics fm = null;
		String text = "";
		int width = 0;

		// Check if the component is a button
		if (component instanceof JButton branchButton) {

			// Set the font related variables according to the button
			fm = branchButton.getFontMetrics(branchButton.getFont());
			text = branchButton.getText();

			// Calculate the width based on the width of the string
			width = fm.stringWidth(text) - 130;

			// Otherwise, check if it is a label
		} else if (component instanceof JLabel headLabel) {

			// Set the font related variables according to the label
			fm = headLabel.getFontMetrics(headLabel.getFont());
			text = headLabel.getText();

			// Calculate the width based on the width of the string
			width = fm.stringWidth(text);

		}

		// Get the max of the widest position
		widestPos = Math.max(widestPos, 125 + branchNumber * 50 + width);

		// X value dependent on the branch number
		// Y value dependent on the commit number
		// Width dependent on the length of the branch name
		return new Rectangle(105 + branchNumber * 50, lowestPos - 20, width, 20);
	}

	// Helper method to calculate head label bounds
	private Rectangle calculateHeadBounds(Branch branch, String branchName, int commitNumber, boolean isDetached) {

		// Check if the head is detached
		if (!isDetached) {

			// Get the branch Button
			JButton branchButton = branchButtons.get(branchName);

			// Get the right bounds of the branch button
			int yPos = branchButton.getY();
			int rightPos = branchButton.getX() + branchButton.getWidth();
			
			// Get the max of the widest position
			widestPos = Math.max(widestPos, rightPos + 120);

			// Return the rectangle to the right of the position of the branch it is on
			return new Rectangle(rightPos + 20, yPos, 100, 20);

			// Otherwise, place it where the branch button would normally be
		} else {

			// Same calculation as the branch button
			return calculateBranchBounds(branch.getNumber(), commitNumber, headLabel);

		}

	}

	// Method to add a new commit entry
	public CommitEntry addCommit(Commit commit, String id, Branch branch) {

		// Create the color using the branch number, cycling through preset colors
		Color color = COLORS[branch.getNumber() % COLORS.length];

		// Create the commit entry based on the calculated rectangle
		CommitEntry commitEntry = new CommitEntry(commit, id, color);

		// Add the new commit entry
		commitEntries.add(commitEntry);
		add(commitEntry);

		// Return it
		return commitEntry;

	}

	// Method to rebuild the branch button
	private void rebuildBranchButton(String branchName, int branchNum, int commitBranchNum, int commitNumber) {

		// Initialize the button
		JButton branchButton;

		// Check if button already exists
		if (branchButtons.containsKey(branchName)) {

			branchButton = branchButtons.get(branchName);

			// Otherwise, the button does not exist
		} else {

			// Create the text for the button
			// Use html for underlining
			String branchText = "<html><u>" + branchName + "</u></html>";

			// Create the branch button with the branch name and transparent background
			branchButton = UIUtils.createRoundedButton(branchText, 20);
			branchButton.setForeground(Color.BLACK);

			// Set its background color
			branchButton.setBackground(COLORS[branchNum % COLORS.length]);

			add(branchButton);
			branchButtons.put(branchName, branchButton);

		}

		// Position the button
		// Add the branch positioning it based on the calculated rectangle
		branchButton.setBounds(calculateBranchBounds(commitBranchNum, commitNumber, branchButton));

	}

	// Method to highlight a commit entry
	public void highlightCommitEntry(Repository repo, CommitEntry targetEntry) {

		// Hide all entries for now
		for (CommitEntry commitEntry : commitEntries) {
			commitEntry.setVisible(false);
		}

		// Hide all branch buttons for now
		for (Entry<String, JButton> branchButton : branchButtons.entrySet()) {
			branchButton.getValue().setVisible(false);
		}

		// Hide head label
		headLabel.setVisible(false);

		// Highlight a node and all of its parents
		highlightDFS(repo.getCommits(), targetEntry);

		// Get the position of the target entry
		Point infoPosition = targetEntry.getLocation();
		infoPosition.x += targetEntry.getHeight() + 20;
		infoPosition.y += targetEntry.getHeight() + 10;

		// Create a info panel at the position of the target entry
		showInfoPanel(targetEntry.getCommit().getAuthor(), targetEntry.getCommit().getTimeCreated(), infoPosition);

	}

	// Method to create an info panel
	private void showInfoPanel(String author, String time, Point position) {

		// Set the values text
		authorValue.setText(author);
		timeValue.setText(time);

		// Change the position of the panel and show it
		infoPanel.setBounds(position.x, position.y, 250, 80);
		infoPanel.setVisible(true);

	}

	// Method to traverse and highlight parent commits, connecting them with a line
	private void highlightDFS(Map<String, Commit> commits, CommitEntry currentEntry) {

		// Show the entry
		currentEntry.setVisible(true);

		// Iterate through each of the parents of the commit
		for (String parentId : currentEntry.getCommit().getParents()) {

			// Do not proceed if the id doesn't exist
			if (parentId == null)
				continue;

			// Get the position of the circle node
			Point curPos = new Point(currentEntry.getX() + currentEntry.getCircleButton().getWidth() / 2,
					currentEntry.getY() + currentEntry.getCircleButton().getHeight() / 2);

			// Get the parent entry
			CommitEntry parentEntry = null;
			for (CommitEntry entry : commitEntries)
				if (parentId.equals(entry.getId()))
					parentEntry = entry;

			// Get the position of the parent's circle node
			Point parentPos = new Point(parentEntry.getX() + parentEntry.getCircleButton().getWidth() / 2,
					parentEntry.getY() + parentEntry.getCircleButton().getHeight() / 2);

			// Add a line between the nodes
			addLine(curPos, parentPos);

			// Continue highlighting from the parent entry
			highlightDFS(commits, parentEntry);

		}

		// Repaint the panel
		repaint();

	}

	// Method to add a line between two points
	private void addLine(Point start, Point end) {

		// Do not proceed if either point is invalid
		if (start == null || end == null)
			return;

		// Add a new point to the lines list
		lines.add(new Point[] { new Point(start), new Point(end) });

	}

	// Method to show all commit entries
	// Used to clear highlighting effects
	public void showAll() {

		// Set every commit entry visible
		for (CommitEntry commitEntry : commitEntries)
			commitEntry.setVisible(true);

		// Set every branch button visible
		for (Entry<String, JButton> branchButton : branchButtons.entrySet())
			branchButton.getValue().setVisible(true);

		// Show head label
		headLabel.setVisible(true);

		// Hide info panel
		infoPanel.setVisible(false);

		// Erase all lines
		lines.clear();

		// Repaint the panel
		repaint();

	}

	// Method to refresh all UI elements
	public void rebuildGraph(Repository repo) {

		// Reset the lowest position
		lowestPos = 10;

		// Get the maps
		Map<String, Branch> branches = repo.getBranches();
		Map<String, Commit> commits = repo.getCommits();

		// Check if there has been no commits yet
		if (commits.size() == 0) {

			// Show the no commits label
			noCommitsLabel.setVisible(true);
			return;

		} else {

			// Hide the no commits label
			noCommitsLabel.setVisible(false);

		}

		// Initialize variable for the head branch name
		String headBranchName = repo.getCurrentBranch();

		// Initialize variable for the commit number
		int commitNum = 0;

		// Iterate through every commit in the repository, in order
		for (String commitId : repo.getOrderedCommits()) {

			// Get the commit entry using the commit number
			CommitEntry commitEntry = commitEntries.get(commitNum);

			// Get the commit
			Commit commit = commitEntry.getCommit();

			// Set the position of the entry
			commitEntry.setBounds(calculateCommitBounds(branches.get(commit.getBranchName()).getNumber(), commitNum,
					commitEntry.getPreviewLabel()));

			// Get the branch name
			String branchName = commit.getBranchName();

			// Get the branches
			Branch branch = branches.get(branchName);
			Branch commitBranch = branches.get(commit.getBranchName());

			// Check the branch the commit is on first
			if (branch.getCommitId().equals(commitEntry.getId())) {

				// Rebuild branch button
				rebuildBranchButton(branchName, branch.getNumber(), commitBranch.getNumber(), commitNum);
			}

			// Iterate through every branch mapping
			for (Entry<String, Branch> branchEntry : branches.entrySet()) {

				// Skip current branch because it was checked first or if the commit doesn't
				// exist
				if (branchEntry.getKey().equals(branchName) || branchEntry.getValue().getCommitId() == null)
					continue;

				// Proceed only if the commit ids match
				if (branchEntry.getValue().getCommitId().equals(commitEntry.getId())) {

					// Rebuild branch button
					rebuildBranchButton(branchEntry.getKey(), branchEntry.getValue().getNumber(),
							commitBranch.getNumber(), commitNum);

				}

			}

			// Check if the commit is the head commit
			if (repo.getCurrentHeadId() != null && repo.getCurrentHeadId().equals(commitEntry.getId())) {

				// Initialize variables for the current branch and name
				Branch currentBranch;
				String currentBranchName;

				// Check if there is a head branch
				if (headBranchName == null) {
					
					// Set the head label to be detached
					headLabel.setText("HEAD (detached)");
					
					// Update the current branch and name variable
					currentBranch = branch;
					currentBranchName = branchName;
					
					// Change the variable to be true
					isDetached = true;
					
				} else {
					// Set the head label to be attached
					headLabel.setText("< HEAD");
					
					// Update the current branch and name variable
					currentBranch = branches.get(headBranchName);
					currentBranchName = headBranchName;
					
					// Change the variable to be false
					isDetached = false;
				}

				// Set head pointer bounds
				headLabel.setBounds(calculateHeadBounds(currentBranch, currentBranchName, commitNum, isDetached));

			}

			// Increase the commit number
			commitNum++;
		}

		// Update the preferred size according to the widest position and the lowest position
		setPreferredSize(new Dimension(widestPos, lowestPos + 50));

		// Refresh panel
		revalidate();
		repaint();

	}

	// Method used for painting lines
	// https://stackoverflow.com/questions/15544549/how-does-paintcomponent-work
	@Override
	protected void paintComponent(Graphics g) {
		
		// Make the super constructor paint the graphics first
		super.paintComponent(g);

		// Create a 2d graphics and set graphics properties
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setStroke(new BasicStroke(4));
		g2.setColor(Color.WHITE);

		// For every pair of points in the lines,
		for (Point[] seg : lines) {
			
			// Get the pair of points
			Point a = seg[0];
			Point b = seg[1];
			
			// Draw a line between their positions
			g2.drawLine(a.x, a.y, b.x, b.y);
		}

		// Destroy the 2d graphics
		g2.dispose();
	}

	// Getters and setters
	public ArrayList<CommitEntry> getCommitEntries() {
		return commitEntries;
	}

	public void setCommitEntries(ArrayList<CommitEntry> commitEntries) {
		this.commitEntries = commitEntries;
	}

	public boolean isDetached() {
		return isDetached;
	}

	public void setDetached(boolean isDetached) {
		this.isDetached = isDetached;
	}

	public HashMap<String, JButton> getBranchButtons() {
		return branchButtons;
	}

	public void setBranchButtons(HashMap<String, JButton> branchButtons) {
		this.branchButtons = branchButtons;
	}
}
