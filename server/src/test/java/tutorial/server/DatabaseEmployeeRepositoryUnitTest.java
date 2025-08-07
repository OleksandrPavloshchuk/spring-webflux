package tutorial.server;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.r2dbc.core.RowsFetchSpec;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tutorial.domain.Employee;

import java.util.List;
import java.util.function.BiFunction;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DatabaseEmployeeRepositoryUnitTest {

    @Mock
    private DatabaseClient databaseClient;

    @Mock
    private DatabaseClient.GenericExecuteSpec executeSpec;

    @Mock
    private RowsFetchSpec<Employee> fetchSpec;

    @Mock
    private EmployeeMailSender employeeMailSender;

    private DatabaseEmployeeRepository repository;

    @BeforeEach
    public void setUp() {
        repository = new DatabaseEmployeeRepository(databaseClient, employeeMailSender);
        when(databaseClient.sql(anyString()))
                .thenReturn(executeSpec);
        when(executeSpec.map(any(BiFunction.class))).thenReturn(fetchSpec);
    }

    @Test
    public void getAll() {
        when(fetchSpec.all()).thenReturn(
                Flux.fromIterable(List.of(
                        Employee.builder().id(1).name("name 1").build(),
                        Employee.builder().id(2).name("name 2").build()
                )));
        StepVerifier.create(repository.findAll())
                .expectNextMatches(employee ->
                        employee.getId() == 1 && employee.getName().equals("name 1"))
                .expectNextMatches(employee ->
                        employee.getId() == 2 && employee.getName().equals("name 2"))
                .verifyComplete();
        verify(employeeMailSender).sendAll(any());
    }

    @Test
    public void getById_found() {
        when(fetchSpec.one())
                .thenReturn(Mono.just(
                        Employee.builder().id(101).name("real user").build()
                ));
        when(executeSpec.bind(anyString(), any(Object.class)))
                .thenReturn(executeSpec);
        StepVerifier.create(repository.findById(101))
                .expectNextMatches(employee ->
                        employee.getId() == 101 && employee.getName().equals("real user"))
                .verifyComplete();
        final ArgumentCaptor<String> nameCaptor = ArgumentCaptor.forClass(String.class);
        final ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(executeSpec).bind(nameCaptor.capture(), valueCaptor.capture());
        Assertions.assertEquals("id", nameCaptor.getValue());
        Assertions.assertEquals(101, valueCaptor.getValue());
        verify(employeeMailSender).sendById(any());
    }

    @Test
    public void getById_notFound() {
        when(fetchSpec.one())
                .thenReturn(Mono.empty());
        when(executeSpec.bind(anyString(), any(Object.class)))
                .thenReturn(executeSpec);
        StepVerifier.create(repository.findById(42))
                .verifyComplete();
        final ArgumentCaptor<String> nameCaptor = ArgumentCaptor.forClass(String.class);
        final ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(executeSpec).bind(nameCaptor.capture(), valueCaptor.capture());
        Assertions.assertEquals("id", nameCaptor.getValue());
        Assertions.assertEquals(42, valueCaptor.getValue());
    }
}
