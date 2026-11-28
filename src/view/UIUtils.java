package view;

// Custom imports
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontFormatException;
import java.io.File;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.SwingConstants;

/**
 * Class for constants and utility methods relating to the UI
 * It is accessed globally for easy tweaks to the program's UI
 *
 */
public final class UIUtils {

	// Color constants
	public static final Color PRIMARY_COLOR = Color.decode("#02435b");
	public static final Color BACKGROUND_COLOR = Color.decode("#3a606e");
	public static final Color BACKGROUND_SECONDARY_COLOR = Color.decode("#4c6770");
	public static final Color BACKGROUND_THIRD_COLOR = Color.decode("#4c6770");
	public static final Color FONT_COLOR = Color.white;

	// Font constants
	public static final Font TITLE_FONT = loadCustomFont("papyrus.ttf");
	public static final Font HEADER_FONT = loadCustomFont("TarifArabic-Regular.ttf");

	// Utility Methods

	// Method to prompt user to pick directory
	// https://stackoverflow.com/questions/27288636/how-to-load-a-file-using-jfilechooser
	public static File pickFolder(JFrame activeFrame, boolean setDefaultProject) {

		// Create a chooser frame and set properties
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Select A Folder");
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		chooser.setAcceptAllFileFilterUsed(false);

		// Create directories for default files
		File projectsDir = new File(System.getProperty("user.dir"), "projects");
		File demoDir = new File(projectsDir, "Demo Project");

		// Check if projects directory exists, then set default directory to it
		if (projectsDir.exists() && projectsDir.isDirectory())
			chooser.setCurrentDirectory(projectsDir);

		// Check if demo directory exists, then set default selection to it
		if (setDefaultProject && demoDir.exists() && demoDir.isDirectory())
			chooser.setSelectedFile(demoDir);

		// Check if user selected a folder or canceled operation
		int result = chooser.showOpenDialog(activeFrame);
		if (result == JFileChooser.APPROVE_OPTION) {
			return chooser.getSelectedFile();
		}

		return null;

	}

	// Format JFrame
	public static void formatFrame(JFrame frame) {

		// Set frame properties
		frame.setTitle("Gurt");
		frame.getContentPane().setBackground(BACKGROUND_COLOR);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLocationRelativeTo(null);
		frame.setLayout(null);

	}

	// Method to create a rounded button
	public static JButton createRoundedButton(String text, int radius) {

		// Create the button and set properties
		JButton button = new RoundedButton(text, radius);
		button.setAlignmentX(SwingConstants.CENTER);
		button.setBackground(PRIMARY_COLOR);
		button.setForeground(FONT_COLOR);
		button.setFont(new Font("Arial", Font.PLAIN, 17));
		button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

		// Set cursor image to clicking cursor
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		return button;

	}

	// return a custom font for use in the views
	// https://stackoverflow.com/questions/5652344/how-can-i-use-a-custom-font-in-java
	public static Font loadCustomFont(String fontName) {

		// must wrap in try-catch since there could be reading and formatting errors
		try {

			// create the font to use. Specify the size using deriveFont()
			// the size must be of type float (not double)
			Font customFont = Font.createFont(Font.TRUETYPE_FONT, new File(String.format("fonts/%s", fontName)));

			// return the font
			return customFont;

		} catch (IOException error) {

			// output an error message and return a generic font
			System.out.println("FONT FILE NOT FOUND");
			return new Font("Arial", Font.BOLD, 20);

		} catch (FontFormatException error) {

			// output an error message and return a generic font
			System.out.println("INVALID FONT FORMAT");
			return new Font("Arial", Font.BOLD, 20);

		}
	}

}
