package application;

/**
Name:
Daniel Cheng

Date:
January 16, 2026

Course Code:
ICS4U1-03 Mr. Fernandes

Title:
FSP - Gurt: Git Understanding Repositories Tool

Description:
- Gurt: Git Understanding Repositories Tool is a GUI application for tracking the version history of projects and learning about Git repositories.
- Gurt simulates Git features and packages it in a user friendly GUI.
- Through Gurt, users can visualize Git Commits, Branches, commit ancestry, and pointers through an interactive graph.
- Besides for learning purposes, Gurt also serves as a functional version control system, able to save and load Gurt version repositories from a 'gurt.json' file.
- Note: Gurt does NOT load '.git' files; it only acts as a Git simulator, not a Git converter.

Features: (It is best to test in this order)
- Create a new project directory
	- User chooses where they want to create the directory and names it
	- Creates an empty Gurt repository file
	
- Open an existing project directory
	- User chooses a directory, which loads the Gurt repository file if it exists
	- If directory doesn't have a repository file, user is prompted to create one
	
- Add a file/folder in the file tree
	- To do this, right click a folder in the file tree on the top left and click 'new'
	- Creates a new file named by the user
	
- Open a folder/file in the file tree
	- To do this, right click a folder/file and click 'open'
	- Opens the folder/file in a new frame to edit it

- Delete a folder/file in the file tree
	- To do this, right click a folder/file and click 'delete'
	- Deletes it from the user's computer
	- For folders, recursively deletes all sub-files before deleting itself
	
- Rename a folder/file in the file tree
	- To do this, right click a folder/file and click 'rename'
	- Renames the folder/file on the user's computer
	
- Create a new commit
	- Saves the directory state into a snapshot, saving all file paths and all file contents
	- Saves a generated commit id, collaborator name, time stamp, and commit message
	- Shows a commit entry on the graph
	
- Preview a past commit's details
	- Preview commit id, collaborator name, time created, and commit message
	- Commit files are displayed in a list that is clickable
	- When clicked, a preview for the commit will be shown

- Create a new branch
	- Saves the branch name and the commit id that the branch is on
	- Shows a branch button on the graph, next to the commit (if there is a commit)
	
- Checkout commit (Revert to a previous commit)
	- Clears project directory, then loads all files saved in the commit
	- Moves the head pointer to point to the commit
	- If the commit has no branch head, head pointer becomes detached, which is also shown on the graph
	
- Switch to another branch (Must have 2+ branches)
	- Checkout to the branch's commit
	- On the graph, head pointer updates to be pointing to this branch
	
- Highlight a commit
	- When hovering over a commit entry on the graph
	- Shows connection of a commit to its parent commit(s) on the graph
	- Shows quick information about the commit
	
- Merge two branches
	- Highlights conflicted files in white
	- Allows user to select two different branches to merge
	- Allows user to preview and choose which files they want in the merged commit
	- Creates a merged commit with the merge message and author
	- On the graph, it will have two parents, one from each branch
	
- Command log
	- Displays user's actions as if they were performed in Git
	- A 'Git translator' that teaches the user how they would perform the same actions in Git command line
	
- Repository file persistence
	- Saves and loads to a 'gurt.json' file, essentially the repository file

Major Skills:
- Recursion (DFS) used in file deletion, getting the snapshot, commit nodes traversal
- 'Jackson' Library for json parsing and conversion
- Data structures (Array, ArrayList, Queue, HashMap, Set)
- Algorithms (Graph traversal algorithms, reusable methods)
- OOP Concepts
	- Static variables in utility classes
	- Class hierarchy of classes extending swing components
	- Overriding methods for paint components and renderers
	- instanceof keyword used in MainController to check if it is a specific object type
	- Inheritance (Extending swing elements)
	- Interfaces (RepoPersistence class)
	- Encapsulation (Private fields, getters and setters)
	- Composition (MainController creates many classes)
	- Enumeration used in MergeController for the side a path is on

Areas of Concern:
- Dependencies:
	(Put these dependencies into the referenced libraries folder)
	- jackson-annotations-2.20
	- jackson-core-2.20.1
	- jackson-databind-2.20.1
- Time of commit creation only supports Eastern Standard Time, so time outside of Ontario will be off

 */

// Necessary imports
import controller.TitleController;

/**
 * Class to start the application
 * This class creates the title controller, which starts the application
 */
public class FSPApplication {

	// Method called on application start
	public static void main(String args[]) {

		// Create a new title controller to create a title page
		new TitleController();

	}

}
