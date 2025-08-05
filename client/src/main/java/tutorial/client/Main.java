package tutorial.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import tutorial.domain.Employee;
import tutorial.proto.EmployeeIdRequest;
import tutorial.proto.EmployeeResponse;
import tutorial.proto.EmployeeServiceGrpc;

import java.util.concurrent.CountDownLatch;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        runGrpc();
        runRest();
    }


    private static void runGrpc() {
        final ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();
        final EmployeeServiceGrpc.EmployeeServiceBlockingStub stub = EmployeeServiceGrpc.newBlockingStub(channel);
        final EmployeeResponse response = stub.getById(
                EmployeeIdRequest.newBuilder()
                        .setId(2)
                        .build());
        System.out.println(response);


    }

    private static void runRest() throws InterruptedException {
        final WebClient client = WebClient.create("http://localhost:8081");
        CountDownLatch latch = new CountDownLatch(1);
        client.get()
                .uri("/employee/")
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToFlux(Employee.class)
                .doOnNext(System.out::println)
                .doOnError(throwable -> {
                    System.err.println(throwable);
                    latch.countDown();
                })
                .doOnComplete(latch::countDown)
                .subscribe();
        latch.await();
    }

}
