package tutorial.server;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import tutorial.proto.EmployeeIdRequest;
import tutorial.proto.EmployeeResponse;
import tutorial.proto.EmployeeServiceGrpc;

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
                .defaultIfEmpty(EmployeeResponse.getDefaultInstance())
                .subscribe(
                        response ->  {
                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                        },
                        error -> responseObserver.onError(error)
                );

    }
}
