import java.time.LocalDate;
import java.time.Period;
import java.util.*;

class Department {
    int departmentId;
    String departmentName;

    Department(int id, String name) {
        this.departmentId = id;
        this.departmentName = name;
    }
}

class Employee {
    int empId;
    String firstName;
    String lastName;
    LocalDate dob;
    String gender;
    int departmentId;

    Employee(int id, String fName, String lName, String dob, String gender, int deptId) {
        this.empId = id;
        this.firstName = fName;
        this.lastName = lName;
        this.dob = LocalDate.parse(dob);
        this.gender = gender;
        this.departmentId = deptId;
    }

    int getAge() {
        return Period.between(dob, LocalDate.now()).getYears();
    }
}

public class SQLQuestion2{
    public static void main(String[] args) {
        // Departments
        Map<Integer, Department> departments = Map.of(
            1, new Department(1, "HR"),
            2, new Department(2, "Finance"),
            3, new Department(3, "Engineering"),
            4, new Department(4, "Sales"),
            5, new Department(5, "Marketing"),
            6, new Department(6, "IT")
        );

        // Employees
        List<Employee> employees = List.of(
            new Employee(1, "John", "Williams", "1980-05-15", "Male", 3),
            new Employee(2, "Sarah", "Johnson", "1990-07-20", "Female", 2),
            new Employee(3, "Michael", "Smith", "1985-02-10", "Male", 3),
            new Employee(4, "Emily", "Brown", "1992-11-30", "Female", 4),
            new Employee(5, "David", "Jones", "1988-09-05", "Male", 5),
            new Employee(6, "Olivia", "Davis", "1995-04-12", "Female", 1),
            new Employee(7, "James", "Wilson", "1983-03-25", "Male", 6),
            new Employee(8, "Sophia", "Anderson", "1991-08-17", "Female", 4),
            new Employee(9, "Liam", "Miller", "1979-12-01", "Male", 1),
            new Employee(10, "Emma", "Taylor", "1993-06-28", "Female", 5)
        );

        // Output: EMP_ID, FIRST_NAME, LAST_NAME, DEPARTMENT_NAME, YOUNGER_EMPLOYEES_COUNT
        employees.stream()
            .sorted((e1, e2) -> Integer.compare(e2.empId, e1.empId)) // order by EMP_ID descending
            .forEach(emp -> {
                long youngerCount = employees.stream()
                    .filter(other -> other.departmentId == emp.departmentId) // same dept
                    .filter(other -> other.getAge() < emp.getAge()) // younger
                    .count();

                String deptName = departments.get(emp.departmentId).departmentName;

                System.out.printf("EMP_ID: %d | NAME: %s %s | DEPARTMENT: %s | YOUNGER_EMPLOYEES_COUNT: %d%n",
                        emp.empId, emp.firstName, emp.lastName, deptName, youngerCount);
            });
    }
}
