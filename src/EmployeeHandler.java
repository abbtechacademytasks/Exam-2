import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class EmployeeHandler {
    void run() throws IOException {
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer();

        Path input = Path.of("data", "employees.txt");
        Path output = Path.of("data", "salary_report.txt");

        List<Employee> employees = analyzer.readEmployees(input);
        String report = analyzer.createReport(employees);

        System.out.println(report);

        analyzer.writeReport(output, report);
    }
}
