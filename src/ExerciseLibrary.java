import com.google.gson.Gson;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.util.List;
import java.util.stream.Collectors;

public class ExerciseLibrary {
    public ArrayList<Exercise> exerciseLibrary = new ArrayList<>();

    public void loadFromDirectory(String folderPath) {
        Path rootPath = Paths.get(folderPath);

        try (Stream<Path> paths = Files.walk(rootPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".json"))
                    .forEach(this::loadSingleJson);

            System.out.println("System upgraded successfully. " + exerciseLibrary.size() + " exercises is ready.\n");
        } catch (IOException e) {
            System.err.println("Error occured while file was reading.: " + e.getMessage());
        }
    }

    private void loadSingleJson(Path filePath) {
        try (FileReader reader = new FileReader(filePath.toFile())) {
            Gson gson = new Gson();

            Exercise ex = gson.fromJson(reader, Exercise.class);
            if (ex != null) {
                exerciseLibrary.add(ex);
            }
        } catch (Exception e) {

            System.err.println("Error! File is skipped: " + filePath.getFileName());
        }
    }
    public List<Exercise> filterExercises(String muscle, String level){
        return exerciseLibrary.stream().filter(ex->ex.primaryMuscles!=null && ex.primaryMuscles.stream().anyMatch(m->m.equalsIgnoreCase(muscle)))
                .filter(ex->ex.level!=null && ex.level.equalsIgnoreCase(level)).collect(Collectors.toList());
    }
    public void printUniqueMuscles() {
        System.out.println("Available muscles in database:");
        exerciseLibrary.stream()
                .flatMap(ex -> ex.primaryMuscles.stream()) // Tüm listeleri tek bir akışta birleştir
                .distinct() // Tekrar edenleri sil
                .sorted()   // Alfabetik sırala
                .forEach(System.out::println);
    }
    public List<String> getUniqueMuscles() {
        // Console'a basmak yerine Collectors.toList() ile listeyi geri veriyoruz
        return exerciseLibrary.stream()
                .flatMap(ex -> ex.primaryMuscles.stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
    public List<Exercise> getAllExercises(){
        return exerciseLibrary;
    }

    public Exercise getExerciseByName(String selectedName) {

        if (selectedName == null || selectedName.isEmpty()) {
            return null;
        }

        for(Exercise ex : exerciseLibrary){
            if(selectedName.equalsIgnoreCase(ex.name)){
                return ex;
            }
        }
        return null;
    }
}