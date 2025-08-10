package tutorial.server;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tutorial.domain.Employee;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeMailSender employeeMailSender;

    @Override
    public Flux<Employee> findAll() {
        final Flux<Employee> result = employeeRepository.findAll();
        employeeMailSender.sendAll(result);
        return result;
    }

    @Override
    public Mono<Employee> findById(int id) {
        final Mono<Employee> result = employeeRepository.findById(id);
        employeeMailSender.sendById(result);
        return result;
    }
}
