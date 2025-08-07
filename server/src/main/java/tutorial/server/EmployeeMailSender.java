package tutorial.server;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tutorial.domain.Employee;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeMailSender {

    private static final String TO = "to@example.com";
    private static final String FROM = "from@example.com";

    private final JavaMailSender javaMailSender;

    public void sendById(Mono<Employee> monoEmployee) {
        sendEmployees("getById", Flux.from(monoEmployee));
    }

    public void sendAll(Flux<Employee> fluxEmployees) {
        sendEmployees("getAll", fluxEmployees);
    }

    private void sendEmployees(String subject, Flux<Employee> employee) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(FROM);
        message.setTo(TO);
        message.setSubject(subject);
        toText(employee)
                .flatMap(body ->  {
                    message.setText(body);
                    javaMailSender.send(message);
                    return Mono.empty();
                })
                .subscribe();
    }

    private static Mono<String> toText(Flux<Employee> employees) {
        return employees
                .map( EmployeeMailSender::toText)
                .collect(Collectors.joining());
    }

    private static String toText(Employee employee) {
        final StringBuilder sb = new StringBuilder();
        sb
                .append("id: ").append(employee.getId()).append("\n")
                .append("name: ").append(employee.getName()).append("\n\n");
        return sb.toString();
    }

}
