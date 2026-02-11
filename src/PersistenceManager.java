import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;

public class PersistenceManager {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static void saveProgram(WorkoutProgram program, String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            gson.toJson(program, writer);
            System.out.println("Full program saved successfully to: " + fileName);
        } catch (IOException e) {
            System.err.println("Error saving program: " + e.getMessage());
        }
    }

    public static WorkoutProgram loadProgram(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            return null;
        }

        try (FileReader reader = new FileReader(fileName)) {
            return gson.fromJson(reader, WorkoutProgram.class);
        } catch (IOException e) {
            System.err.println("Error loading program: " + e.getMessage());
            return null;
        }
    }
}