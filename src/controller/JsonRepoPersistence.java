package controller;

// Necessary imports
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import model.Repository;

/**
 * This class is responsible for keeping the repository in memory 
 * It can save and load a repository
 * It uses jackson to parse and write in json format
 */
public class JsonRepoPersistence implements RepoPersistence {

	// Method to write the repo file
	// https://www.baeldung.com/jackson-object-mapper-tutorial
	@Override
	public void save(Repository repo, File file) {

		// Create an object mapper
		ObjectMapper mapper = new ObjectMapper();

		// Set it to format it with indents
		mapper.enable(SerializationFeature.INDENT_OUTPUT);

		// Try this in case of IOException
		try {

			// If the file doesn't exist, create it
			if (!file.exists())
				Files.createFile(file.toPath());

			// Write the json into the file
			mapper.writeValue(file, repo);

			// Catch any exceptions and print it
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// Method to process the repo file
	// https://www.baeldung.com/jackson-object-mapper-tutorial
	@Override
	public Repository load(File file) {

		// Create a new object mapper
		ObjectMapper mapper = new ObjectMapper();
		try {

			// Return the repository object after it is parsed
			return mapper.readValue(file, Repository.class);

			// Catch any errors
			// Errors are due to user having an invalid gurt.json file
		} catch (JsonMappingException e) {

		} catch (JsonProcessingException e) {

		} catch (IOException e) {

		}

		// Return null if nothing was returned already
		return null;

	}
}
