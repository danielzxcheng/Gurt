package controller;

// Necessary imports
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Queue;
import java.util.Set;

import javax.swing.tree.DefaultMutableTreeNode;

import model.Branch;
import model.Commit;
import model.Repository;

/** 
 * Class containing methods related to managing folder input and output
 * It contains important constants relating to file input and output
 */
public class ProjectFolderIO {

	// Constant for the repository name that wil be saved
	public static final String REPOSITORY_NAME = "gurt.json";

	// Constant for the supported data types
	public static final Set<String> ALLOWED_EXT = new HashSet<>(
			Arrays.asList("java", "txt", "md", "json", "xml", "html", "css", "js", "py", "cpp", "odo"));

	// Utility Methods

	// Method to add children to a parent tree node
	public static void addChildrenDFS(DefaultMutableTreeNode parentNode, File dir) {

		// Get the children
		File[] children = dir.listFiles();
		if (children == null)
			return;

		// Sort for nicer UI
		// https://stackoverflow.com/questions/5245093/how-do-i-use-comparator-to-define-a-custom-sort-order
		Arrays.sort(children, (file1, file2) -> {
			if (file1.isDirectory() && !file2.isDirectory())
				return -1;
			if (!file1.isDirectory() && file2.isDirectory())
				return 1;
			return file1.getName().compareToIgnoreCase(file2.getName());
		});

		// Iterate through all children
		for (File child : children) {

			// Check if the child is a folder
			if (child.isDirectory()) {

				// Recurse through the folder, adding its children
				DefaultMutableTreeNode dirNode = new DefaultMutableTreeNode(child);
				parentNode.add(dirNode);
				addChildrenDFS(dirNode, child);

				// Otherwise the child is a file
			} else if (child.isFile()) {

				// If the file is not supported, move on
				if (!checkFileTypeSupported(child.getName()) || child.getName().equals(REPOSITORY_NAME))
					continue;

				// Add the file to the parent
				DefaultMutableTreeNode fileNode = new DefaultMutableTreeNode(child);
				parentNode.add(fileNode);
			}
		}
	}

	// Method to convert a file directory into a map of relative path to text
	// contents
	// Helper method for recursive method
	public static HashMap<String, String> createSnapshot(File dir) {

		// Call actual method
		return pathToTextDFS(dir, dir);

	}

	// Method to recursively build a map of relative path to text contents
	private static HashMap<String, String> pathToTextDFS(File root, File current) {

		// Initialize mapping
		HashMap<String, String> pathToTextMap = new HashMap<>();

		// Get child files
		File[] files = current.listFiles();

		// Check if the file exists
		if (files == null)
			return null;

		// Iterate through all child files
		for (File f : files) {

			// Check if it is a folder
			if (f.isDirectory()) {

				// Get the paths in this folder
				HashMap<String, String> paths = pathToTextDFS(root, f);

				// Loop through all mappings
				for (Entry<String, String> entry : paths.entrySet()) {

					// Put it in the main mapping
					pathToTextMap.put(entry.getKey(), entry.getValue());

				}

				// Check if the file name is not the repository json file and is supported
			} else if (!f.getName().equals(REPOSITORY_NAME) && checkFileTypeSupported(f.getName())) {

				// Get the relative path string
				String relativePath = root.toPath().relativize(f.toPath()).toString();

				// Get the text contents
				String textContents = "";
				try {
					textContents = Files.readString(f.toPath(), StandardCharsets.UTF_8);

					// Output an error if one happens
				} catch (IOException e) {
					e.printStackTrace();
					continue;
				}

				// Create a new entry in the mapping
				pathToTextMap.put(relativePath, textContents);

			}
		}

		// Send the mapping
		return pathToTextMap;

	}

	// Method to locate the repository file within a directory
	public static File locateRepositoryFile(File dir) {

		// Initialize the found file
		File found = null;

		// List the direct child files of the directory
		File[] children = dir.listFiles();

		// Check if the child files exists
		if (children != null) {

			// Iterate through every child file
			for (File file : children) {

				// Check if the file is the repository json file
				if (file.isFile() && file.getName().equals(REPOSITORY_NAME)) {

					// Set the found file and escape the loop
					found = file;
					break;
				}
			}
		}

		// Return it
		return found;

	}

	// Method to create a new repository file
	public static void createDefaultRepository(File dir) {

		// Create a new repo file
		File repoFile = new File(dir, REPOSITORY_NAME);

		// Create fields for the repository
		String currentBranch = "main";
		String currentHeadId = null;
		Queue<String> orderedCommits = new LinkedList<>();
		HashMap<String, Commit> commits = new HashMap<>();
		HashMap<String, Branch> branches = new HashMap<>();
		branches.put("main", new Branch(0, null));

		// Create a new repository object
		Repository repo = new Repository(currentBranch, currentHeadId, orderedCommits, commits, branches);

		// Create a new persistence and save the repository
		RepoPersistence persistence = new JsonRepoPersistence();
		persistence.save(repo, repoFile);

	}

	// Method to check if a file type is supported
	public static boolean checkFileTypeSupported(String filePath) {

		// Get the last index of period
		int lastDot = filePath.lastIndexOf('.');

		// Take the substring to the end of the string to find file extension
		String extension = "";

		// Check if there is a period
		if (lastDot != -1)
			extension = filePath.substring(lastDot + 1);

		// Check if the set of allowed extensions has this extension
		if (ALLOWED_EXT.contains(extension.toLowerCase()))
			return true;

		// Return false otherwise
		return false;

	}

	// Turn a relative path string to a path object
	public static Path stringToPath(Path root, String rel) {

		// Get the path
		Path resolved = root.resolve(rel).normalize();

		// Check if the path starts with the root, error if it doesn't
		if (!resolved.startsWith(root.normalize()))
			throw new IllegalArgumentException();

		// Return the path object
		return resolved;
	}

	// Delete all files that have allowed extensions
	public static void deleteOld(File root, boolean onlyAllowedExtensions) throws IOException {

		// Check if the root file is a folder
		if (root.isDirectory()) {

			// Get the root's child files
			File[] children = root.listFiles();

			// Check if the children exist
			if (children != null) {

				// Get the children's child files
				for (File child : children) {

					// Delete the child files recursively, deleting only allowed extensions
					deleteRecursively(child, onlyAllowedExtensions);
				}
			}
		}
	}

	// Write all files in the new snapshot
	public static void writeNew(Path root, Map<String, String> newSnapshot) {

		// Go through each snapshot file in the new snapshot
		for (Entry<String, String> entry : newSnapshot.entrySet()) {

			// Get the relative path and check if it exists
			String relPath = entry.getKey();
			if (relPath == null)
				continue;

			// Get the target path
			Path target = ProjectFolderIO.stringToPath(root, relPath);

			try {

				// Create the parent if it has one
				Path parent = target.getParent();
				if (parent != null)
					Files.createDirectories(parent);

				// Get the contents of the file
				String contents = entry.getValue();
				if (contents == null)
					contents = "";

				// Write the contents
				// https://www.geeksforgeeks.org/java/files-class-writestring-method-in-java-with-examples/
				Files.writeString(target, contents, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
						StandardOpenOption.TRUNCATE_EXISTING);

				// Print an error if it occurs
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

	}

	// Method to delete a file/folder completely
	public static void deleteRecursively(File file, boolean onlyAllowedExtensions) throws IOException {

		// Check if the file is a folder
		if (file.isDirectory()) {

			// Get all of its child files
			File[] children = file.listFiles();

			// Check if the children exists
			if (children != null) {

				// Go through each child, deleting it
				for (File child : children) {
					deleteRecursively(child, onlyAllowedExtensions);
				}
			}
		}

		// Check if only allowed extensions should be deleted
		if (onlyAllowedExtensions) {

			// Check if the file is a 'file' and it is supported
			if (file.isDirectory() || checkFileTypeSupported(file.getName()))

				// Delete the file
				file.delete();

			// Otherwise, delete the file
		} else
			file.delete();
	}
	
	// Method to save content to file
	public static boolean saveToFile(File dir, String filePath, String content) {
		
		try {
			
			// Check if the directory exists
			if (!dir.exists())
				return false;
			
			// Get the target
			File targetFile = new File(dir, filePath);
			Path target = targetFile.toPath();
			
			// Write the string
			Files.writeString(target, content, StandardCharsets.UTF_8, 
				StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return true;
	}

}
