package passwordmanager;

import java.io.IOException;
import java.util.Arrays;

public class FileHandlerTest {

    public static void main(String[] args) throws IOException {

        byte[] originalData = {10, 20, 30, 40, 50};

        FileHandler.saveToFile(originalData);

        byte[] retrievedData = FileHandler.readFromFile();

        if (Arrays.equals(originalData, retrievedData)) {
            System.out.println("File Handling Test Successful!");
        } else {
            System.out.println("File Handling Test Failed!");
        }
    }
}