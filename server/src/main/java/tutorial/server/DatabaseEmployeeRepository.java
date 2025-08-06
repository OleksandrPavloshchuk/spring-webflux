package tutorial.server;

import io.r2dbc.spi.Row;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tutorial.domain.Employee;

@Repository
@RequiredArgsConstructor
public class DatabaseEmployeeRepository implements EmployeeRepository {

    private final DatabaseClient databaseClient;

    @Override
    public Flux<Employee> findAll() {
        return databaseClient.sql("SELECT id, name FROM employee")
                .map((row, metadata) -> createFromRow(row))
                .all();
    }

    @Override
    public Mono<Employee> findById(int id) {
        return databaseClient.sql("SELECT id, name FROM employee WHERE id=:id")
                .bind("id", id)
                .map((row, metadata) -> createFromRow(row))
                .one();
    }

    private static Employee createFromRow(Row row) {
        return Employee.builder()
                .id(row.get("id", Integer.class))
                .name(row.get("name", String.class))
                .build();
    }


}
