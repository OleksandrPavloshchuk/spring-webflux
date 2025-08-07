package tutorial.server;

import io.r2dbc.spi.Row;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tutorial.domain.Employee;

@RequiredArgsConstructor
@Repository
public class DatabaseEmployeeRepository implements EmployeeRepository {

    private final DatabaseClient databaseClient;
    private final EmployeeMailSender employeeMailSender;

    @Override
    public Flux<Employee> findAll() {
        final Flux<Employee> result = databaseClient.sql("SELECT id, name FROM employee")
                .map((row, metadata) -> createFromRow(row))
                .all();
        employeeMailSender.sendAll(result);
        return result;
    }

    @Override
    public Mono<Employee> findById(int id) {
        final Mono<Employee> result = databaseClient.sql("SELECT id, name FROM employee WHERE id=:id")
                .bind("id", id)
                .map((row, metadata) -> createFromRow(row))
                .one();
        employeeMailSender.sendById(result);
        return result;
    }

    private static Employee createFromRow(Row row) {
        return Employee.builder()
                .id(row.get("id", Integer.class))
                .name(row.get("name", String.class))
                .build();
    }


}
