import java.util.ArrayList;
import java.util.List;
import java.io.File;

public class Exercise {

    String name;
    String force;
    String level;
    String mechanic;
    String equipment;
    String category;
    List<String> primaryMuscles;
    List<String> secondaryMuscles;
    List<String> instructions;

    public Exercise() {} // for gson

    public Exercise(String name, List<String> primaryMuscles, String level) {
        this.name = name;
        this.primaryMuscles = primaryMuscles;
        this.level = level;
    }
    public List<String> getImagePath() {
        List<String> paths = new ArrayList<>();

        // 1. JSON'daki ismi temizle (Örn: "Air-Bike" -> "airbike")
        String cleanJsonName = name.toLowerCase().replaceAll("[^a-zA-Z0-9]", "");

        File rootDir = new File("exercises");
        File[] allFolders = rootDir.listFiles(File::isDirectory); // Sadece klasörleri al

        if (allFolders != null) {
            for (File folder : allFolders) {
                String cleanFolderName = folder.getName().toLowerCase().replaceAll("[^a-zA-Z0-9]", "");

                if (cleanJsonName.equals(cleanFolderName)) {
                    File imagesDir = new File(folder, "images");
                    if (imagesDir.exists() && imagesDir.isDirectory()) {
                        File[] imageFiles = imagesDir.listFiles();
                        if (imageFiles != null) {
                            for (File img : imageFiles) {
                                paths.add(img.getPath());
                            }
                        }
                    }
                    break; // Eşleşmeyi bulduk, döngüden çıkabiliriz
                }
            }
        }
        return paths;
    }
    @Override
    public String toString() {
        return "Exercise: " + name + " | Level: " + level + " | Primary Muscle: " + primaryMuscles;
    }
}
