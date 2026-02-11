public class WorkoutExercise {
    public Exercise exercise;
    public int sets;
    public int reps;

    public WorkoutExercise(Exercise exercise , int sets,int reps){
        this.exercise = exercise;
        this.sets = sets;
        this.reps = reps;
    }
    public String toString() {
        String name = (exercise != null) ? exercise.name : "Unknown Exercise";
        return String.format("%-20s | %d sets x %d reps", name, sets, reps);
    }
}
