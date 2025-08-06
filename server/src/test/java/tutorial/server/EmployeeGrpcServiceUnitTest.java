package tutorial.server;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tutorial.domain.Employee;
import tutorial.proto.EmployeeIdRequest;
import tutorial.proto.EmployeeResponse;
import tutorial.proto.Empty;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeGrpcServiceUnitTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private StreamObserver<EmployeeResponse> streamResponseObserver;

    private EmployeeGrpcService service;

    @BeforeEach
    public void setUp() {
        service = new EmployeeGrpcService(employeeRepository);
    }

    @Test
    public void getAll_OK() {
        doReturn(Flux.fromIterable(List.of(
                new Employee(1, "name 1"),
                new Employee(2, "name 2")
        ))).when(employeeRepository).findAll();
        service.getAll(Empty.newBuilder().build(), streamResponseObserver);
        ArgumentCaptor<EmployeeResponse> captor = ArgumentCaptor.forClass(EmployeeResponse.class);
        verify(streamResponseObserver, times(2)).onNext(captor.capture());
        verify(streamResponseObserver).onCompleted();
        verify(streamResponseObserver, never()).onError(any());
        List<EmployeeResponse> responses = captor.getAllValues();
        Assertions.assertEquals(2, responses.size());
        EmployeeResponse response = responses.getFirst();
        Assertions.assertEquals(1, response.getId());
        Assertions.assertEquals("name 1", response.getName());
        response = responses.get(1);
        Assertions.assertEquals(2, response.getId());
        Assertions.assertEquals("name 2", response.getName());
    }

    @Test
    public void getAll_error() {
        doReturn(Flux.error(new RuntimeException("DB failed")))
                .when(employeeRepository).findAll();
        service.getAll(Empty.getDefaultInstance(), streamResponseObserver);
        verify(streamResponseObserver).onError(any(Throwable.class));
        verify(streamResponseObserver, never()).onCompleted();
    }

    @Test
    public void getById_OK() {
        doReturn(Mono.just(new Employee(42, "name")))
                .when(employeeRepository)
                .findById(42);
        service.getById( EmployeeIdRequest.newBuilder().setId(42).build(), streamResponseObserver);
        verify(streamResponseObserver).onNext(any());
        verify(streamResponseObserver).onCompleted();
        verify(streamResponseObserver, never()).onError(any());
    }

    @Test
    public void getById_notFound() {
        doReturn(Mono.empty())
                .when(employeeRepository)
                .findById(1);
        service.getById( EmployeeIdRequest.newBuilder().setId(1).build(), streamResponseObserver);
        verify(streamResponseObserver, never()).onNext(any());
        verify(streamResponseObserver, never()).onCompleted();
        ArgumentCaptor<StatusRuntimeException> exceptionCaptor = ArgumentCaptor.forClass(StatusRuntimeException.class);
        verify(streamResponseObserver).onError(exceptionCaptor.capture());
        final StatusRuntimeException exception = exceptionCaptor.getValue();
        Assertions.assertEquals(Status.Code.NOT_FOUND, exception.getStatus().getCode());
    }

}
