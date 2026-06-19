package org.example;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import org.example.grpc.NumberRequest;
import org.example.grpc.NumberResponse;
import org.example.grpc.NumberStreamServiceGrpc;

import java.util.concurrent.Executors;

public class NumberStreamServer {

    public static void main(String[] args) throws Exception {
        Server server = ServerBuilder.forPort(9090)
                .executor(Executors.newVirtualThreadPerTaskExecutor())
                .addService(new NumberStreamServiceImpl())
                .build()
                .start();

        System.out.println("Server started on port 9090");
        server.awaitTermination();
    }

    static class NumberStreamServiceImpl extends NumberStreamServiceGrpc.NumberStreamServiceImplBase {
        @Override
        public void streamNumbers(NumberRequest request, StreamObserver<NumberResponse> responseObserver) {
            int first = request.getFirstValue();
            int last  = request.getLastValue();

            try {
                for (int v = first + 1; v <= last; v++) {
                    Thread.sleep(2000);
                    responseObserver.onNext(
                            NumberResponse.newBuilder().setValue(v).build()
                    );
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                responseObserver.onError(e);
                return;
            }

            responseObserver.onCompleted();
        }
    }
}
