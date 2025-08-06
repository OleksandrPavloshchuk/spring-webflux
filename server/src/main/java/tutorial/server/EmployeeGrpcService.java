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
public class EmployeeGrpcService extends EmployeeServiceGrpc.EmployeeServiceImplBase {

    private final EmployeeRepository repository;

    @Override
    public void getById(
            EmployeeIdRequest request,
            StreamObserver<EmployeeResponse> responseObserver) {

        repository.findById(request.getId())
                .map(r -> EmployeeResponse.newBuilder()
                        .setId(r.getId())
                        .setName(r.getName())
                        .build())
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
        repository.findAll()
                .map(r -> EmployeeResponse.newBuilder()
                        .setId(r.getId())
                        .setName(r.getName())
                        .build())
                .doOnNext(responseObserver::onNext)
                .doOnComplete(responseObserver::onCompleted)
                .doOnError(responseObserver::onError)
                .subscribe();
    }
}
