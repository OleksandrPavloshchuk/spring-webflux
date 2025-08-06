package tutorial.server;

import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tutorial.domain.Employee;

public interface EmployeeRepository {
    Flux<Employee> findAll();
    Mono<Employee> findById(int id);
}
