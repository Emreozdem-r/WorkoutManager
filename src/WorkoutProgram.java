import java.util.ArrayList;
import java.util.List;
public class WorkoutProgram {
    String programName; // etc brosplit
    List<WorkoutDay> days = new ArrayList<>();

    public WorkoutProgram(String programName) {
        this.programName = programName;
    }
    public WorkoutProgram(){

    }
    public void addDay(WorkoutDay day){
        days.add(day);
    }

    public void removeDay(String name) {

        days.removeIf(day -> day.dayName.equalsIgnoreCase(name));
    }

    public WorkoutDay getDayByName(String name){
        return days.stream().filter(d->d.dayName.equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    @Override
    public String toString() {
        return programName;
    }
}
