package tutorial.client;

import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import tutorial.domain.Employee;
import tutorial.proto.EmployeeIdRequest;
import tutorial.proto.EmployeeResponse;
import tutorial.proto.EmployeeServiceGrpc;
import tutorial.proto.Empty;

import java.util.Iterator;
import java.util.concurrent.CountDownLatch;

@Slf4j
public class Main {

    public static void main(String[] args) throws InterruptedException {
        runGrpcById(3);
        runGrpcById(1);
        runGrpcAll();
        runRest();
    }

    private static void runGrpcById(int id) {
        final EmployeeServiceGrpc.EmployeeServiceBlockingStub stub = getEmployeeServiceBlockingStub();
        final EmployeeResponse response = stub.getById(
                EmployeeIdRequest.newBuilder()
                        .setId(id)
                        .build());
        log.info("=== GRPC (one):");
        logEmployee(fromResponse(response));
    }

    private static void runGrpcAll() {
        final EmployeeServiceGrpc.EmployeeServiceBlockingStub stub = getEmployeeServiceBlockingStub();
        final Iterator<EmployeeResponse> response = stub.getAll(Empty.newBuilder().build());
        log.info("=== GRPC (all):");
        while (response.hasNext()) {
            logEmployee(fromResponse(response.next()));
        }
    }

    private static void runRest() throws InterruptedException {
        System.out.println("=== REST (all):");
        final WebClient client = WebClient.create("http://localhost:8081");
        CountDownLatch latch = new CountDownLatch(1);
        client.get()
                .uri("/employee/")
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToFlux(Employee.class)
                .doOnNext(Main::logEmployee)
                .doOnError(throwable -> {
                    log.error(String.valueOf(throwable));
                    latch.countDown();
                })
                .doOnComplete(latch::countDown)
                .subscribe();
        latch.await();
    }

    private static Employee fromResponse(EmployeeResponse response) {
        return Employee.builder()
                .id(response.getId())
                .name(response.getName())
                .build();
    }

    private static void logEmployee(Employee employee) {
        log.info("> {}", employee);
    }

    private static EmployeeServiceGrpc.EmployeeServiceBlockingStub getEmployeeServiceBlockingStub() {
        return EmployeeServiceGrpc.newBlockingStub(ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build());
    }



}
