package tutorial.server;

import java.util.List;
import java.util.Optional;

import tutorial.domain.Employee;

public interface EmployeeRepository {
    List<Employee> findAll();
    Optional<Employee> findById(int id);
}
