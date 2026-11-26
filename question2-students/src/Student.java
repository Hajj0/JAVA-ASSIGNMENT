import java.util.Date;

/** One student record. */
public class Student {
    private final int id;
    private final String name;
    private final String course;
    private final double mark;
    private final Date added;

    public Student(int id, String name, String course, double mark, Date added) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.mark = mark;
        this.added = added;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCourse() { return course; }
    public double getMark() { return mark; }
    public Date getAdded() { return added; }

    /** One line of students.txt: id,name,course,mark,timestamp */
    public String toCsv(java.text.SimpleDateFormat fmt) {
        return id + "," + name + "," + course + "," + mark + "," + fmt.format(added);
    }

    @Override
    public String toString() {
        return String.format("ID %d | %s | %s | %.1f | added %s", id, name, course, mark, added);
    }
}
