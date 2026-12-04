package passwordmanager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;


public class FileHandler {

	private static final String FILE_PATH = "data/credentials.dat";
	
	// Saves encrypted vault data to file
	public static void saveToFile(byte[] encryptedData) throws IOException {

	    File file = new File(FILE_PATH);
	    file.getParentFile().mkdirs();

	    try (FileOutputStream fos = new FileOutputStream(file)) {
	        fos.write(encryptedData);
	    }
	}
	
	public static void saveToFile(byte[] encryptedData, Path target)
	        throws IOException {

	    File file = target.toFile();

	    file.getParentFile().mkdirs();

	    try (FileOutputStream fos = new FileOutputStream(file)) {
	        fos.write(encryptedData);
	    }
	}
	
	// Reads encrypted vault data from file
	
	public static byte[] readFromFile() throws IOException {

	    try (FileInputStream fis = new FileInputStream(FILE_PATH);
	         ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

	        byte[] buffer = new byte[1024];
	        int bytesRead;

	        while ((bytesRead = fis.read(buffer)) != -1) {
	            baos.write(buffer, 0, bytesRead);
	        }

	        return baos.toByteArray();
	    }
	}
	
	

	  
	
	

}
