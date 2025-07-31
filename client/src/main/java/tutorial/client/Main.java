package tutorial.client;

import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import tutorial.domain.Employee;

import java.util.concurrent.CountDownLatch;

public class Main {

    static WebClient client = WebClient.create("http://localhost:8081");

    public static void main(String[] args) throws InterruptedException {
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
