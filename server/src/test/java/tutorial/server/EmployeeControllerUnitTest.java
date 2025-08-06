package tutorial.server;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tutorial.domain.Employee;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmployeeControllerUnitTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeController employeeController;

    @Test
    public void getAll() {
        final int COUNT = 5;
        when(employeeRepository.findAll())
                .thenReturn(Flux.fromIterable(createEmployees(COUNT)));

        StepVerifier.create(employeeController.getAll())
                .expectNextMatches(employee -> employeeMatches(employee, 0, "name0"))
                .expectNextMatches(employee -> employeeMatches(employee, 1, "name1"))
                .expectNextMatches(employee -> employeeMatches(employee, 2, "name2"))
                .expectNextMatches(employee -> employeeMatches(employee, 3, "name3"))
                .expectNextMatches(employee -> employeeMatches(employee, 4, "name4"))
                .verifyComplete();
    }

    @Test
    public void getById_found() {
        final int ID = 100;
        final String NAME = "someone";
        when(employeeRepository.findById(ID))
                .thenReturn(Mono.just(Employee.builder().id(ID).name(NAME).build()));
        StepVerifier.create(employeeController.getById(ID))
                .expectNextMatches(entity ->
                        entity.getStatusCode() == HttpStatus.OK
                        && employeeMatches(entity.getBody(), ID, NAME)
                )
                .verifyComplete();
    }

    @Test
    public void getById_notFound() {
        when(employeeRepository.findById(anyInt())).thenReturn(Mono.empty());
        StepVerifier.create(employeeController.getById(100))
                .expectNextMatches(entity ->
                        entity.getStatusCode() == HttpStatus.NOT_FOUND
                                && entity.getBody() == null)
                .verifyComplete();
    }

    private static boolean employeeMatches(Employee employee, int id, String name) {
        return employee != null && employee.getId() == id && employee.getName().equals(name);
    }

    private static List<Employee> createEmployees(int count) {
        List<Employee> employees = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            employees.add(Employee.builder().id(i).name("name" + i).build());
        }
        return employees;
    }

}
