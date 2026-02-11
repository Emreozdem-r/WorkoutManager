import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class WorkoutGUI extends JFrame{
    private ExerciseLibrary library;
    private WorkoutProgram myProgram;
    private JComboBox<String> regionCombo;

    private JList<String> exerciseJList;
    private JPanel detailPanel;
    private JLabel imageLabel;
    private JTextArea instructionArea;
    private DefaultListModel<String> listModel;
    private JTextField dayField;
    private JTextField setField;
    private JTextField repField;
    private JButton addButton;
    private JButton viewFullProgramButton;

    public WorkoutGUI(){
        library = new ExerciseLibrary();
        library.loadFromDirectory("exercises");
        myProgram = PersistenceManager.loadProgram("my_routine.json");
        if(myProgram == null){
            myProgram = new WorkoutProgram("70kg Transformatıon Goal");
        }

        setTitle("Workout Manager - " + myProgram.programName);
        setSize(1100,800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10,10));

        initUI();
        setupListeners();

        addWindowListener(new java.awt.event.WindowAdapter(){
            @Override
            public void windowClosing(WindowEvent e) {
                PersistenceManager.saveProgram(myProgram,"my_routine.json");
                System.out.println("Program automatically saved. Keep grinding!");
            }
        });
    }
    private void initUI(){
        listModel = new DefaultListModel<>();
        for(Exercise ex : library.getAllExercises()){
            listModel.addElement(ex.name);
        }
        exerciseJList = new JList<>(listModel);
        JScrollPane listScrollPane = new JScrollPane(exerciseJList);
        listScrollPane.setPreferredSize(new Dimension(360,0));
        add(listScrollPane,BorderLayout.WEST);

        detailPanel = new JPanel(new BorderLayout(20,20));

        imageLabel = new JLabel("Select an exercise to see the image", SwingConstants.CENTER);

        int initialHeight = 400;
        imageLabel.setPreferredSize(new Dimension(0, initialHeight));
        imageLabel.setBorder(BorderFactory.createTitledBorder("Exercise Preview"));
        detailPanel.add(imageLabel, BorderLayout.NORTH);

        instructionArea = new JTextArea();
        instructionArea.setEditable(false);
        instructionArea.setLineWrap(true);
        instructionArea.setWrapStyleWord(true);
        instructionArea.setBackground(new Color(43, 43, 43));
        instructionArea.setForeground(new Color(171, 186, 194));
        instructionArea.setFont(new Font("Monospaced", Font.ITALIC, 13));
        JScrollPane textScrollPane = new JScrollPane(instructionArea);
        textScrollPane.setBorder(BorderFactory.createTitledBorder("Instructions"));
        detailPanel.add(textScrollPane,BorderLayout.CENTER);

        add(detailPanel,BorderLayout.CENTER);
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Add to Program"));


        controlPanel.add(new JLabel("Day:"));
        dayField = new JTextField(8);
        controlPanel.add(dayField);

        controlPanel.add(new JLabel("Sets:"));
        setField = new JTextField(3);
        controlPanel.add(setField);

        controlPanel.add(new JLabel("Reps:"));
        repField = new JTextField(3);
        controlPanel.add(repField);

        addButton = new JButton("Add Exercise");
        addButton.setBackground(new Color(46, 204, 113));
        addButton.setForeground(Color.WHITE);
        controlPanel.add(addButton);

        add(controlPanel, BorderLayout.SOUTH);

        viewFullProgramButton = new JButton("View Full Routine");
        viewFullProgramButton.setBackground(new Color(52, 152, 219));
        viewFullProgramButton.setForeground(Color.WHITE);
        controlPanel.add(viewFullProgramButton);

        JPanel westPanel = new JPanel(new BorderLayout());

        Set<String> cleanMuscles = new TreeSet<>();

        for (Exercise ex : library.getAllExercises()) {
            if (ex.primaryMuscles != null) {
                for (String m : ex.primaryMuscles) {

                    cleanMuscles.add(m.toLowerCase().trim());
                }
            }
        }
        regionCombo = new JComboBox<>();
        regionCombo.insertItemAt("All Regions", 0);
        regionCombo.setForeground(new Color(46,204,113));
        regionCombo.setBackground(new Color(30, 30, 30));
        for (String m : cleanMuscles) {
            // Kullanıcıya gösterirken baş harfini büyütüyoruz
            regionCombo.addItem(capitalize(m));
        }
        regionCombo.setSelectedIndex(0);
        westPanel.add(regionCombo, BorderLayout.NORTH);
        westPanel.add(listScrollPane, BorderLayout.CENTER);
        add(westPanel, BorderLayout.WEST);

        regionCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                label.setForeground(new Color(46, 204, 113));

                if (isSelected) {
                    label.setBackground(new Color(46, 204, 113));
                    label.setForeground(Color.BLACK);
                } else {
                    label.setBackground(new Color(45, 45, 45));
                }

                return label;
            }
        });
        imageLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Exercise Preview"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10) // İçeriden 10px boşluk
        ));

        textScrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Instructions"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
    }

    private void showProgramDashboard(){
        JDialog dashBoard = new JDialog(this,"Your Weekly Routine", true);
        dashBoard.setSize(500,600);
        dashBoard.setLayout(new BorderLayout());

        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(myProgram.programName.toUpperCase()).append(" ===\n\n");

        if(myProgram.days.isEmpty()){
            sb.append("Your routine is currently empty. Go add some gains!");
        }
        else{
            for(WorkoutDay day : myProgram.days){
                sb.append("[").append(day.dayName.toUpperCase()).append("]\n");
                if(day.workoutExercises.isEmpty()){
                    sb.append(" (No exercises added)\n");
                }
                else{
                    for(WorkoutExercise we : day.workoutExercises){
                        sb.append("  • ").append(we.toString()).append("\n");
                    }
                }
                sb.append("\n");
            }
        }
        JTextArea routineDisplay = new JTextArea(sb.toString());
        routineDisplay.setEditable(false);
        routineDisplay.setFont(new Font("Monospaced",Font.PLAIN,14));
        routineDisplay.setMargin(new Insets(15,15,15,15));

        dashBoard.add(new JScrollPane(routineDisplay),BorderLayout.CENTER);

        dashBoard.setLocationRelativeTo(this);
        dashBoard.setVisible(true);
    }

    private void setupListeners(){
        exerciseJList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selectedName = exerciseJList.getSelectedValue();
                Exercise ex = library.getExerciseByName(selectedName);

                if (ex != null) {
                    List<String> imagePaths = ex.getImagePath();
                    imageLabel.setText("");
                    if (!imagePaths.isEmpty()) {

                        int currentWindowHeight = getHeight();

                        int dynamicImageHeight = (int) (currentWindowHeight * 0.4);

                        imageLabel.setIcon(getScaledIcon(imagePaths.get(0), dynamicImageHeight));

                        imageLabel.setPreferredSize(new Dimension(0, dynamicImageHeight));

                        detailPanel.revalidate();
                        detailPanel.repaint();

                        instructionArea.setText(String.join("\n\n", ex.instructions));
                    }
                }
            }
        });
        regionCombo.addActionListener(e -> {
            String selected = (String) regionCombo.getSelectedItem();
            listModel.clear();

            if (selected == null) return;

            for (Exercise ex : library.getAllExercises()) {
                if (selected.equals("All Muscles")) {
                    listModel.addElement(ex.name);
                } else {
                    String searchKey = selected.toLowerCase();
                    if (ex.primaryMuscles != null && ex.primaryMuscles.contains(searchKey)) {
                        listModel.addElement(ex.name);
                    }
                }
            }
        });
        addButton.addActionListener(e -> {
            String selectedName = exerciseJList.getSelectedValue();
            Exercise selectedEx = library.getExerciseByName(selectedName);

            if (selectedEx == null) {
                JOptionPane.showMessageDialog(this, "Please select an exercise from the list first!");
                return;
            }

            try {
                String dayName = dayField.getText().trim();
                int sets = Integer.parseInt(setField.getText().trim());
                int reps = Integer.parseInt(repField.getText().trim());

                if (dayName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter a day (e.g., Monday)");
                    return;
                }

                // Backend bağlantısı
                WorkoutDay day = myProgram.getDayByName(dayName);
                if (day == null) {
                    day = new WorkoutDay(dayName);
                    myProgram.days.add(day);
                }

                day.addExercise(selectedEx, sets, reps);

                JOptionPane.showMessageDialog(this, selectedName + " added to " + dayName + "!");
                setField.setText("");
                repField.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Sets and Reps must be numbers!");
            }
        });
        viewFullProgramButton.addActionListener(e -> showProgramDashboard());
    }
    private ImageIcon getScaledIcon(String path, int targetHeight) {
        ImageIcon originalIcon = new ImageIcon(path);
        Image img = originalIcon.getImage();

        int originalW = img.getWidth(null);
        int originalH = img.getHeight(null);

        double ratio = (double) originalW / originalH;

        int targetWidth = (int) (targetHeight * ratio);

        Image scaledImage = img.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);

        return new ImageIcon(scaledImage);
    }
    private String capitalize(String str){
        if(str == null || str.isEmpty()) return str;
        String[] words = str.split(" ");
        StringBuilder result = new StringBuilder();

        for(String word : words){
            if(!word.isEmpty()){
                result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase()).append(" ");
            }
        }
        return result.toString().trim();
    }
}
