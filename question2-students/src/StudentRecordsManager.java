import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;

/** Program 2 - Student Records Manager (Swing window + AWT event handling). */
public class StudentRecordsManager extends JFrame {

    private static final String TXT_FILE = "students.txt";
    private static final String BAK_FILE = "students.bak";
    private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private final Vector<Student> records = new Vector<>();   // in-memory storage
    private final Stack<Student> undoStack = new Stack<>();   // for Undo
    private final Random random = new Random();

    private final JTextField nameField = new JTextField(15);
    private final JTextField courseField = new JTextField(15);
    private final JTextField markField = new JTextField(15);
    private final JTextArea output = new JTextArea(12, 50);

    public StudentRecordsManager() {
        super("Student Records Manager");
        setLayout(new BorderLayout(5, 5));

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("Name:"));   form.add(nameField);
        form.add(new JLabel("Course:")); form.add(courseField);
        form.add(new JLabel("Mark:"));   form.add(markField);

        JButton add = new JButton("Add");
        JButton save = new JButton("Save");
        JButton load = new JButton("Load");
        JButton display = new JButton("Display");
        JButton undo = new JButton("Undo");
        JButton search = new JButton("Search (Console)");

        JPanel buttons = new JPanel(new FlowLayout());
        for (JButton b : new JButton[]{add, save, load, display, undo, search}) buttons.add(b);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        output.setEditable(false);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);

        // Each button handled by an ActionListener
        add.addActionListener(e -> addRecord());
        save.addActionListener(e -> saveRecords());
        load.addActionListener(e -> loadRecords());
        display.addActionListener(e -> displayRecords());
        undo.addActionListener(e -> undoLast());
        search.addActionListener(e -> new Thread(this::consoleSearch).start());

        // Window closes properly via WindowAdapter
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.out.println("Closing Student Records Manager. Goodbye.");
                dispose();
                System.exit(0);
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    // ---------- Add ----------
    private void addRecord() {
        String name = nameField.getText().trim().replace(',', ' ');
        String course = courseField.getText().trim().replace(',', ' ');
        if (name.isEmpty() || course.isEmpty()) {
            message("Name and course cannot be empty.");
            return;
        }
        double mark;
        try {
            mark = Double.parseDouble(markField.getText().trim());
        } catch (NumberFormatException ex) {
            message("Invalid mark: please enter a number (e.g. 72.5).");
            return;
        }
        if (mark < 0 || mark > 100) {
            message("Mark must be between 0 and 100.");
            return;
        }

        Date stamp = new GregorianCalendar().getTime();   // date + time added
        Student s = new Student(newUniqueId(), name, course, mark, stamp);
        records.addElement(s);
        undoStack.push(s);
        message("Added: " + s);
        nameField.setText(""); courseField.setText(""); markField.setText("");
    }

    private int newUniqueId() {
        int id;
        do {
            id = 1000 + random.nextInt(9000);             // 1000-9999
        } while (idExists(id));
        return id;
    }

    private boolean idExists(int id) {
        for (Student s : records) if (s.getId() == id) return true;
        return false;
    }

    // ---------- Undo ----------
    private void undoLast() {
        if (undoStack.empty()) {
            message("Nothing to undo.");
            return;
        }
        Student last = undoStack.peek();
        undoStack.pop();
        records.remove(last);
        message("Undone: " + last);
    }

    // ---------- Display (Enumeration) ----------
    private void displayRecords() {
        output.setText("");
        if (records.isEmpty()) {
            output.append("No records.\n");
            return;
        }
        Enumeration<Student> en = records.elements();
        while (en.hasMoreElements()) {
            output.append(en.nextElement() + "\n");
        }
    }

    // ---------- Save ----------
    private void saveRecords() {
        StringBuilder sb = new StringBuilder();
        for (Student s : records) sb.append(s.toCsv(fmt)).append(System.lineSeparator());

        // character stream -> students.txt
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(TXT_FILE))) {
            bw.write(sb.toString());
        } catch (IOException ex) {
            message("Could not write " + TXT_FILE + ": " + ex.getMessage());
            return;
        }
        // byte stream -> students.bak
        try (FileOutputStream fos = new FileOutputStream(BAK_FILE)) {
            fos.write(sb.toString().getBytes());
        } catch (IOException ex) {
            message("Saved " + TXT_FILE + " but backup failed: " + ex.getMessage());
            return;
        }
        message("Saved " + records.size() + " record(s) to " + TXT_FILE + " and " + BAK_FILE);
    }

    // ---------- Load (StringTokenizer) ----------
    private void loadRecords() {
        Vector<Student> loaded = new Vector<>();
        int bad = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(TXT_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                StringTokenizer st = new StringTokenizer(line, ",");
                if (st.countTokens() != 5) { bad++; continue; }
                try {
                    int id = Integer.parseInt(st.nextToken());
                    String name = st.nextToken();
                    String course = st.nextToken();
                    double mark = Double.parseDouble(st.nextToken());
                    Date when = fmt.parse(st.nextToken());
                    loaded.addElement(new Student(id, name, course, mark, when));
                } catch (NumberFormatException | ParseException ex) {
                    bad++;
                }
            }
        } catch (FileNotFoundException ex) {
            message(TXT_FILE + " not found. Save some records first.");
            return;
        } catch (IOException ex) {
            message("Error reading " + TXT_FILE + ": " + ex.getMessage());
            return;
        }
        records.clear();
        records.addAll(loaded);
        undoStack.clear();
        message("Loaded " + records.size() + " record(s)" + (bad > 0 ? " (" + bad + " bad line(s) skipped)" : ""));
    }

    // ---------- Console search (Scanner) ----------
    private void consoleSearch() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter student name to search: ");
        if (!sc.hasNextLine()) return;
        String target = sc.nextLine().trim();
        boolean found = false;
        for (Student s : records) {
            if (s.getName().equalsIgnoreCase(target)) {
                System.out.println(s);
                found = true;
            }
        }
        if (!found) System.out.println("No student named \"" + target + "\" found.");
    }

    private void message(String text) {
        output.append(text + "\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentRecordsManager().setVisible(true));
    }
}
