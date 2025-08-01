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
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class DatabaseEmployeeRepositoryUnitTest {

    @Mock
    private DatabaseClient databaseClient;

    @Mock
    private DatabaseClient.GenericExecuteSpec executeSpec;

    @Mock
    private RowsFetchSpec<Employee> fetchSpec;

    private DatabaseEmployeeRepository repository;

    @BeforeEach
    public void setUp() {
        repository = new DatabaseEmployeeRepository(databaseClient);
        doReturn(executeSpec).when(databaseClient).sql(anyString());
        doReturn(fetchSpec).when(executeSpec).map(any(BiFunction.class));
    }

    @Test
    public void getAll() {
        doReturn(Flux.fromIterable(List.of(
                Employee.builder().id(1).name("name 1").build(),
                Employee.builder().id(2).name("name 2").build()
        )))
                .when(fetchSpec)
                .all();
        StepVerifier.create(repository.findAll())
                .expectNextMatches(employee ->
                        employee.getId() == 1 && employee.getName().equals("name 1"))
                .expectNextMatches(employee ->
                        employee.getId() == 2 && employee.getName().equals("name 2"))
                .verifyComplete();
    }

    @Test
    public void getById_found() {
        doReturn(Mono.just(
                Employee.builder().id(101).name("real user").build()
        ))
                .when(fetchSpec)
                .one();
        doReturn(executeSpec).when(executeSpec).bind(anyString(), any(Object.class));
        StepVerifier.create(repository.findById(101))
                .expectNextMatches(employee ->
                        employee.getId() == 101 && employee.getName().equals("real user"))
                .verifyComplete();
        final ArgumentCaptor<String> nameCaptor = ArgumentCaptor.forClass(String.class);
        final ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(executeSpec).bind(nameCaptor.capture(), valueCaptor.capture());
        Assertions.assertEquals("id", nameCaptor.getValue());
        Assertions.assertEquals(101, valueCaptor.getValue());
    }

    @Test
    public void getById_notFound() {
        doReturn(Mono.empty())
                .when(fetchSpec)
                .one();
        doReturn(executeSpec).when(executeSpec).bind(anyString(), any(Object.class));
        StepVerifier.create(repository.findById(42))
                .verifyComplete();
        final ArgumentCaptor<String> nameCaptor = ArgumentCaptor.forClass(String.class);
        final ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(executeSpec).bind(nameCaptor.capture(), valueCaptor.capture());
        Assertions.assertEquals("id", nameCaptor.getValue());
        Assertions.assertEquals(42, valueCaptor.getValue());
    }
}
