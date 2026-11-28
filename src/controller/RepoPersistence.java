package controller;

// Necessary imports
import java.io.File;
import model.Repository;

/**
 * This interface allows the repository to persist after the program is closed
 * It saves it in a text file in whichever format
 *
 */
public interface RepoPersistence {

	// Method to save repository to text file
	public void save(Repository repo, File file);
	
	// Method to load repository from text file
	public Repository load(File file);
	
}

