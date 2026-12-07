import java.util.List;

/** Generic: the same class builds a report for Products, Orders, or anything else with a toString(). */
public class ReportGenerator<T> {
    private final String title;

    public ReportGenerator(String title) {
        this.title = title;
    }

    public String generate(List<T> data) {
        StringBuilder sb = new StringBuilder();
        sb.append(">>> ").append(title).append(" <<<\n");
        sb.append("Count: ").append(data.size()).append("\n");
        sb.append("-------------------------\n");
        for (int i = 0; i < data.size(); i++) {
            sb.append(i + 1).append(". ").append(data.get(i)).append("\n");
        }
        return sb.toString();
    }
}
