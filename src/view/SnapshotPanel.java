package view;

// Necessary imports
import java.awt.Component;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * This class is a scrollable panel that displays a snapshot of files
 * It is used in the merge frame and in the preview frame to display snapshots
 *
 */
public class SnapshotPanel extends JScrollPane {

	// UI elements
	
	// Panel for displaying content
	private JPanel contentPanel; 
	
	// Mapping the file path to a 'row', which is a file
	private HashMap<String, FileRowPanel> rows = new HashMap<>(); 

	// Constructor
	public SnapshotPanel(String id, Map<String, String> snapshot, boolean showUseButton) {

		// Create the content panel
		contentPanel = new JPanel();
		contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
		contentPanel.setBackground(UIUtils.BACKGROUND_COLOR);

		// Create the snapshot panel using the data
		createSnapshotPanel(id, snapshot, showUseButton);

		// Change panel settings
		setViewportView(contentPanel);
		setOpaque(false);
		setBackground(UIUtils.BACKGROUND_COLOR);
		setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		getVerticalScrollBar().setUnitIncrement(16);
	}

	// Utility methods

	// Recreates the snapshot panel with the given data
	public void createSnapshotPanel(String id, Map<String, String> snapshot, boolean showUseButton) {

		// Remove all existing components
		for (Component c : contentPanel.getComponents())
			contentPanel.remove(c);

		// Display message if snapshot is empty
		if (snapshot.isEmpty()) {

			// Create the no files label
			JLabel noFilesLabel = new JLabel("No files in this snapshot.");
			noFilesLabel.setFont(new Font("Arial", Font.ITALIC, 12));
			noFilesLabel.setForeground(UIUtils.FONT_COLOR);
			noFilesLabel.setAlignmentX(CENTER_ALIGNMENT);

			// Add a vertical box for spacing
			contentPanel.add(Box.createVerticalStrut(20));

			// Add the label
			contentPanel.add(noFilesLabel);

		} else {

			// Create sorted list of file paths for consistent ordering
			List<String> paths = new ArrayList<>(snapshot.keySet());
			Collections.sort(paths);

			// Create a FileRowPanel for each file
			for (String filePath : paths) {

				// Create the FileRowPanel
				FileRowPanel row = new FileRowPanel(id, filePath, showUseButton);

				// Put the file path and row into the rows
				rows.put(filePath, row);

				// Add the row
				contentPanel.add(row);

				// Add spacing
				contentPanel.add(Box.createVerticalStrut(5));
			}
		}

		// Refresh the display
		repaint();
		revalidate();

	}

	// Retrieves the FileRowPanel for a specific file path
	public FileRowPanel getRow(String path) {
		return rows.get(path);
	}

	// Getter and setter
	public HashMap<String, FileRowPanel> getRows() {
		return rows;
	}

	public void setRows(HashMap<String, FileRowPanel> rows) {
		this.rows = rows;
	}
}