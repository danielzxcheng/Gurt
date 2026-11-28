package controller;

// Necessary imports
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import model.Repository;
import view.TitleFrame;
import view.UIUtils;

/**
 * Class to manage the title frame and events
 * Its purpose is to get the project directory or create a new directory
 */
public class TitleController implements ActionListener {

	// Title frame UI
	private TitleFrame titleFrame;
	
	// Persistence manager
	private RepoPersistence persistence = new JsonRepoPersistence();

	// Constructor
	public TitleController() {

		// Create the titleFrame
		titleFrame = new TitleFrame();

		// Connect action events
		connectActionEvents();

	}

	// Utility methods

	// Method to add action events
	private void connectActionEvents() {

		// Add the action events to this actionlistener
		titleFrame.getNewProjectButton().addActionListener(this);
		titleFrame.getOpenProjectButton().addActionListener(this);

	}

	// Listen for actions
	@Override
	public void actionPerformed(ActionEvent e) {

		// Check if user clicked new project
		if (e.getSource() == titleFrame.getNewProjectButton()) {

			// Get user selected project file
			File selected = UIUtils.pickFolder(titleFrame, false);

			// Check if there is a selected file
			if (selected == null)
				return;

			// Check if the directory exists
			if (!selected.exists()){
				titleFrame.sendWarning("Selected path does not exist. Select a valid path.");
				return;
			}

			// Ask for project name
			String projectName = titleFrame.promptFolderName();

			// Check if the project name is valid
			if (projectName == null)
				return;
			projectName = projectName.trim();
			if (projectName.isEmpty())
				return;

			// Create the new project file
			File newProject = new File(selected, projectName);

			// Check if the selected directory already has a repository file
			if (newProject.exists()) {

				// Send a warning and exit
				titleFrame.sendWarning("Project name already exists.");
				return;
			}

			// Create the project file
			newProject.mkdir();

			// Close the title frame
			titleFrame.dispose();

			// Create and get the repo file
			ProjectFolderIO.createDefaultRepository(newProject);
			File repoFile = ProjectFolderIO.locateRepositoryFile(newProject);

			// Create the main controller using the repo file
			new MainController(persistence.load(repoFile), newProject, repoFile, true);

			// Check if user wants to open a new project
		} else if (e.getSource() == titleFrame.getOpenProjectButton()) {

			// Get user selected project file
			File selected = UIUtils.pickFolder(titleFrame, true);

			// Check if there is a selected file
			if (selected == null)
				return;

			// Check if the directory exists
			if (!selected.exists()){
				titleFrame.sendWarning("Selected path does not exist. Select a valid path.");
				return;
			}

			// Give user feedback
			titleFrame.showFolderFeedback(selected);

			// Process the selected directory
			boolean justInitialized = false;

			// Check if the selected repository has a repository file
			if (ProjectFolderIO.locateRepositoryFile(selected) == null) {

				// Check if the user wants to create a new repository
				if (titleFrame.promptNewRepository()) {

					// Create a new repository file
					ProjectFolderIO.createDefaultRepository(selected);
					justInitialized = true;

				// Otherwise the user doesn't want to create a new repository, so don't start app
				} else {
					return;
				}

			}

			// Get the repo file and create the main controller
			File repoFile = ProjectFolderIO.locateRepositoryFile(selected);
			Repository repo = persistence.load(repoFile);
			
			// Check if the repository exists
			if (repo == null) {

				// Send a warning if it doesn't
				titleFrame.sendWarning("Repository file is corrupted. Please repair the file before proceeding.");
				
			} else {

				// Close the title frame
				titleFrame.dispose();
				
				// Create the main controller
				new MainController(repo, selected, repoFile, justInitialized);
				
			}


		}

	}

}

