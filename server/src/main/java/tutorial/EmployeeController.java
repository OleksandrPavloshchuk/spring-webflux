package tutorial;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/employee")
@AllArgsConstructor
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    @GetMapping("/")
    public Flux<Employee> getAll() {
        return Flux.fromIterable(employeeRepository.findAll());
    }

    @GetMapping("/{id}")
    public Mono<Employee> getById(@PathVariable int id) {
        return employeeRepository.findById(id)
                .map(Mono::just)
                .orElse(Mono.empty());
    }
}
