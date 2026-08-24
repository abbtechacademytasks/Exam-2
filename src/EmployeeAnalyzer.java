import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class EmployeeAnalyzer {
    private static final double HIGH_SALARY_THRESHOLD = 2000;
    private static final Comparator<Employee> BY_SALARY = Comparator
            .comparingDouble(Employee::salary);

    List<Employee> readEmployees(Path path) throws IOException {
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return lines
                    .filter(line -> !line.isBlank())
                    .map(this::parseEmployee)
                    .toList();
        } catch (IOException e) {
            throw new IOException("Error reading employees from file: " + path, e);
        }
    }

    Map<String, List<Employee>> groupByDepartment(List<Employee> employees) {
        return employees.stream()
                .collect(Collectors.groupingBy(Employee::department));
    }

    Map<String, Double> calculateAverageSalaries(List<Employee> employees) {
        return employees.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.averagingDouble(Employee::salary)));
    }

    List<Employee> findHighSalaryEmployees(List<Employee> employees) {
        return employees.stream()
                .filter(employee -> employee.salary() > HIGH_SALARY_THRESHOLD)
                .toList();
    }

    List<Employee> sortBySalaryDescending(List<Employee> employees) {
        return employees.stream()
                .sorted(BY_SALARY.reversed())
                .toList();
    }

    Optional<Employee> findHighestPaid(List<Employee> employees) {
        return employees.stream().max(BY_SALARY);
    }

    String joinEmployeeNames(List<Employee> employees) {
        return employees.stream()
                .map(Employee::name)
                .collect(Collectors.joining(", "));
    }

    Map<String, Long> countByDepartment(List<Employee> employees) {
        return employees.stream()
                .collect(Collectors.groupingBy(Employee::department, Collectors.counting()));
    }

    String createReport(List<Employee> employees) {
        Map<String, List<Employee>> grouped =
                groupByDepartment(employees);

        Map<String, Double> averages =
                calculateAverageSalaries(employees);

        List<Employee> highSalary =
                findHighSalaryEmployees(employees);

        List<Employee> sorted =
                sortBySalaryDescending(employees);

        Optional<Employee> highest =
                findHighestPaid(employees);

        String names = joinEmployeeNames(employees);

        Map<String, Long> counts =
                countByDepartment(employees);

        String separator = System.lineSeparator();

        return "Employees by department:" +
                separator + grouped + separator + separator +

                "Average salaries:" +
                separator + averages + separator + separator +

                "Employees with salary > 2000:" +
                separator + highSalary + separator + separator +

                "Employees sorted by salary descending:" +
                separator + sorted + separator + separator +

                "Highest-paid employee:" +
                separator +
                highest
                    .map(Employee::toString)
                    .orElse("No employees") +
                separator + separator +

                "All employee names:" + separator + names + separator + separator +

                "Employee count by department:" + separator + counts;
    }

    void writeReport(Path path, String report) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(
                path,
                report,
                StandardCharsets.UTF_8
        );
    }

    private Employee parseEmployee(String line) {
        String[] data = line.split(",");

        if (data.length != 4) {
            throw new IllegalArgumentException("Invalid employee line: " + line);
        }

        return new Employee(data[0].trim(), data[1].trim(), Double.parseDouble(data[2].trim()),
                Integer.parseInt(data[3].trim()));
    }
}
