package tutorial.server;

import org.springframework.stereotype.Repository;
import tutorial.domain.Employee;

import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryEmployeeRepository implements EmployeeRepository {

    public final List<Employee> employees;

    public InMemoryEmployeeRepository() {
        employees = List.of(
                Employee.builder().id(1).name("John Dow").build(),
                Employee.builder().id(2).name("Mary Brown").build(),
                Employee.builder().id(3).name("Sam Wilson").build()
        );
    }

    @Override
    public List<Employee> findAll() {
        return employees;
    }

    @Override
    public Optional<Employee> findById(int id) {
        return employees.stream()
                .filter(employee -> employee.getId() == id)
                .findFirst();
    }

}
