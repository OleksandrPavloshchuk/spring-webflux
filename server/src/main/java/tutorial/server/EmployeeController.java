package tutorial.server;

import lombok.AllArgsConstructor;
import lombok.extern.java.Log;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tutorial.domain.Employee;

@RestController
@RequestMapping("/employee")
@AllArgsConstructor
@Log
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    @GetMapping("/")
    public Flux<Employee> getAll() {
        log.info("Getting all employees");
        return Flux.fromIterable(employeeRepository.findAll());
    }

    @GetMapping("/{id}")
    public Mono<Employee> getById(@PathVariable int id) {
        log.info("Getting employee by id: " + id);
        return employeeRepository.findById(id)
                .map(Mono::just)
                .orElse(Mono.empty());
    }
}
