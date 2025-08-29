import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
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

class Payment {
    int paymentId;
    int empId;
    double amount;
    LocalDateTime paymentTime;

    Payment(int id, int empId, double amount, String dateTime) {
        this.paymentId = id;
        this.empId = empId;
        this.amount = amount;
        this.paymentTime = LocalDateTime.parse(dateTime.replace(" ", "T"));
    }
}

public class SQLQuestion1 {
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

        // Payments
        List<Payment> payments = List.of(
            new Payment(1, 2, 65784.00, "2025-01-01T13:44:12.824"),
            new Payment(2, 4, 62736.00, "2025-01-06T18:36:37.892"),
            new Payment(3, 1, 69437.00, "2025-01-01T10:19:21.563"),
            new Payment(4, 3, 67183.00, "2025-01-02T17:21:57.341"),
            new Payment(5, 2, 66273.00, "2025-02-01T11:49:15.764"),
            new Payment(6, 5, 71475.00, "2025-01-01T07:24:14.453"),
            new Payment(7, 1, 70837.00, "2025-02-03T19:11:31.553"),
            new Payment(8, 6, 69628.00, "2025-01-02T10:41:15.113"),
            new Payment(9, 4, 71876.00, "2025-02-01T12:16:47.807"),
            new Payment(10, 3, 70098.00, "2025-02-03T10:11:17.341"),
            new Payment(11, 6, 67827.00, "2025-02-02T19:21:27.753"),
            new Payment(12, 5, 69871.00, "2025-02-05T17:54:17.453"),
            new Payment(13, 2, 72984.00, "2025-03-05T09:37:35.974"),
            new Payment(14, 1, 67982.00, "2025-03-01T06:09:51.983"),
            new Payment(15, 6, 70198.00, "2025-03-02T10:34:35.753"),
            new Payment(16, 4, 74998.00, "2025-03-02T09:27:26.162")
        );

        // Find highest salary NOT on 1st day
        Payment maxPayment = payments.stream()
            .filter(p -> p.paymentTime.getDayOfMonth() != 1)
            .max(Comparator.comparingDouble(p -> p.amount))
            .orElse(null);

        if (maxPayment != null) {
            Employee e = employees.stream().filter(emp -> emp.empId == maxPayment.empId).findFirst().orElse(null);
            if (e != null) {
                String name = e.firstName + " " + e.lastName;
                int age = e.getAge();
                String dept = departments.get(e.departmentId).departmentName;

                System.out.println("SALARY: " + maxPayment.amount);
                System.out.println("NAME: " + name);
                System.out.println("AGE: " + age);
                System.out.println("DEPARTMENT_NAME: " + dept);
            }
        }
    }
}
