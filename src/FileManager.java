import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class FileManager {

    // Saves one record at the end of a text file.
    public static void saveRecord(String fileName, String data) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName, true))) {
            writer.write(data);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // Reads and displays all records stored in a text file.
    public static void displayFile(String fileName) {
        try (BufferedReader reader = new BufferedReader(
                new FileReader(fileName))) {
            String line;
            boolean hasRecords = false;

            while ((line = reader.readLine()) != null) {
                System.out.println(line);
                hasRecords = true;
            }

            if (!hasRecords) {
                System.out.println("No records found in " + fileName);
            }
        } catch (IOException e) {
            System.out.println("Could not read " + fileName
                    + ". It may not have been created yet.");
        }
    }
}
