import java.util.ArrayList;
import java.util.List;
public class WorkoutDay {

    String dayName; // etc push
    List<WorkoutExercise> workoutExercises;

    public WorkoutDay(String dayName) {
        this.dayName = dayName;
        workoutExercises = new ArrayList<>();
    }
    public WorkoutDay(){
        workoutExercises = new ArrayList<>();
    }
    public void addExercise(Exercise ex, int sets, int reps) {
        workoutExercises.add(new WorkoutExercise(ex,sets,reps));
    }
    public void removeExercise(int index){
        if (index >= 0 && index < workoutExercises.size()) {
            workoutExercises.remove(index);
        }
    }
    @Override
    public String toString() {
        return dayName;
    }
}
