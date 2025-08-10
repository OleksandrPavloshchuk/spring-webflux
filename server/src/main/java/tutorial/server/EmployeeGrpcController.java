package tutorial.server;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import reactor.core.publisher.Mono;
import tutorial.proto.*;

@GrpcService
@RequiredArgsConstructor
public class EmployeeGrpcController extends EmployeeServiceGrpc.EmployeeServiceImplBase {

    private final EmployeeService service;

    @Override
    public void getById(
            EmployeeIdRequest request,
            StreamObserver<EmployeeResponse> responseObserver) {

        service.findById(request.getId())
                .map(EmployeeGrpcController::buildEmployeeResponse)
                .switchIfEmpty(Mono.error(new StatusRuntimeException(Status.NOT_FOUND)))
                .subscribe(
                        response ->  {
                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                        },responseObserver::onError
                );
    }

    @Override
    public void getAll(
            Empty empty,
            StreamObserver<EmployeeResponse> responseObserver
    ) {
        service.findAll()
                .map(EmployeeGrpcController::buildEmployeeResponse)
                .doOnNext(responseObserver::onNext)
                .doOnComplete(responseObserver::onCompleted)
                .doOnError(responseObserver::onError)
                .subscribe();
    }

    private static EmployeeResponse buildEmployeeResponse(tutorial.domain.Employee employee) {
        return EmployeeResponse.newBuilder()
                .setId(employee.getId())
                .setName(employee.getName())
                .build();
    }
}
