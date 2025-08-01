package tutorial.server;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tutorial.domain.Employee;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;

@WebFluxTest(EmployeeController.class)
public class EmployeeControllerUnitTest {

    @Autowired
    private WebTestClient client;

    @MockBean
    private EmployeeRepository employeeRepository;

    @Test
    public void getAll() {
        final int COUNT = 5;
        doReturn(Flux.fromIterable(createEmployees(COUNT))).when(employeeRepository).findAll();
        client.get()
                .uri("/employee/")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Employee[].class)
                .value(value -> {
                    Assertions.assertEquals(COUNT, value.length);
                    for (int i=0; i<value.length; i++) {
                        Employee employee = value[i];
                        Assertions.assertEquals(i, employee.getId());
                        Assertions.assertEquals("name" +i, employee.getName());
                    }
                });
    }

    @Test
    public void getById_found() {
        final int ID = 100;
        final String NAME = "someone";
        doReturn(Mono.just(Employee.builder().id(ID).name(NAME).build())).when(employeeRepository).findById(ID);
        client.get()
                .uri("/employee/{id}", ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Employee.class)
                .value(value -> {
                    Assertions.assertEquals(ID, value.getId());
                    Assertions.assertEquals(NAME, value.getName());
                });
    }

    @Test
    public void getById_notFound() {
        doReturn(Mono.empty()).when(employeeRepository).findById(anyInt());
        client.get()
                .uri("/employee/{id}", 100)
                .exchange()
                .expectStatus().isNotFound();
    }

    private static List<Employee> createEmployees(int count) {
        List<Employee> employees = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            employees.add(Employee.builder().id(i).name("name" + i).build());
        }
        return employees;
    }

}
