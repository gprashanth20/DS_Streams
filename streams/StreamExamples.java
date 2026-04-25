package streams;

import java.util.*;
import java.util.stream.*;
import java.util.function.*;

/**
 * Java Streams API and functional programming patterns.
 * Demonstrates: map/filter/reduce, collectors, grouping, flatMap, custom collectors.
 */
public class StreamExamples {

    record Employee(String name, String dept, double salary, int yearsExp) {}

    public static void main(String[] args) {

        List<Employee> employees = List.of(
            new Employee("Alice",   "Engineering", 95000, 5),
            new Employee("Bob",     "Engineering", 82000, 3),
            new Employee("Carol",   "Marketing",   71000, 7),
            new Employee("Dave",    "Engineering", 110000, 10),
            new Employee("Eve",     "HR",          65000, 2),
            new Employee("Frank",   "Marketing",   78000, 4),
            new Employee("Grace",   "HR",          69000, 6),
            new Employee("Heidi",   "Engineering", 92000, 4)
        );

        // 1. Filter and sort
        System.out.println("=== Engineers earning > 90K ===");
        employees.stream()
            .filter(e -> e.dept().equals("Engineering") && e.salary() > 90000)
            .sorted(Comparator.comparingDouble(Employee::salary).reversed())
            .forEach(e -> System.out.printf("  %-10s $%.0f%n", e.name(), e.salary()));

        // 2. Average salary by department
        System.out.println("\n=== Avg salary by department ===");
        employees.stream()
            .collect(Collectors.groupingBy(Employee::dept,
                     Collectors.averagingDouble(Employee::salary)))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .forEach(e -> System.out.printf("  %-15s $%.0f%n", e.getKey(), e.getValue()));

        // 3. Top earner per department
        System.out.println("\n=== Top earner per department ===");
        employees.stream()
            .collect(Collectors.groupingBy(Employee::dept,
                     Collectors.maxBy(Comparator.comparingDouble(Employee::salary))))
            .forEach((dept, emp) ->
                emp.ifPresent(e -> System.out.printf("  %-15s %s ($%.0f)%n", dept, e.name(), e.salary())));

        // 4. Total payroll
        double totalPayroll = employees.stream()
            .mapToDouble(Employee::salary)
            .sum();
        System.out.printf("%n=== Total payroll: $%.0f ===%n", totalPayroll);

        // 5. Partition by senior (5+ years)
        System.out.println("\n=== Senior vs Junior ===");
        Map<Boolean, List<Employee>> partitioned = employees.stream()
            .collect(Collectors.partitioningBy(e -> e.yearsExp() >= 5));
        System.out.println("  Senior (5+ yrs): " + partitioned.get(true).stream()
            .map(Employee::name).collect(Collectors.joining(", ")));
        System.out.println("  Junior (<5 yrs): " + partitioned.get(false).stream()
            .map(Employee::name).collect(Collectors.joining(", ")));

        // 6. Statistical summary
        System.out.println("\n=== Salary Statistics ===");
        DoubleSummaryStatistics stats = employees.stream()
            .mapToDouble(Employee::salary)
            .summaryStatistics();
        System.out.printf("  Min: $%.0f | Max: $%.0f | Avg: $%.0f | Count: %d%n",
            stats.getMin(), stats.getMax(), stats.getAverage(), stats.getCount());

        // 7. FlatMap — produce all skill combinations (example)
        System.out.println("\n=== FlatMap example ===");
        List<List<String>> skillSets = List.of(
            List.of("Java", "Spring", "AWS"),
            List.of("Python", "ML", "AWS"),
            List.of("Java", "Kafka", "Docker")
        );
        long uniqueSkills = skillSets.stream()
            .flatMap(Collection::stream)
            .distinct()
            .peek(s -> System.out.print(s + " "))
            .count();
        System.out.println("\n  Unique skills: " + uniqueSkills);

        // 8. Custom reduce — weighted average salary
        System.out.println("\n=== Weighted avg salary by experience ===");
        double[] result = employees.stream()
            .reduce(new double[]{0, 0},
                (acc, e) -> new double[]{acc[0] + e.salary() * e.yearsExp(), acc[1] + e.yearsExp()},
                (a, b) -> new double[]{a[0] + b[0], a[1] + b[1]});
        System.out.printf("  Weighted average: $%.0f%n", result[0] / result[1]);
    }
}
