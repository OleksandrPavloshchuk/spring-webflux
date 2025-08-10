package tutorial.server;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tutorial.domain.Employee;

public interface EmployeeService {
    Flux<Employee> findAll();
    Mono<Employee> findById(int id);
}
