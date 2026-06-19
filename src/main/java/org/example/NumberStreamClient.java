package org.example;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import org.example.grpc.NumberRequest;
import org.example.grpc.NumberResponse;
import org.example.grpc.NumberStreamServiceGrpc;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class NumberStreamClient {

    public static void main(String[] args) throws Exception {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        NumberStreamServiceGrpc.NumberStreamServiceStub stub =
                NumberStreamServiceGrpc.newStub(channel);

        AtomicInteger pendingValue = new AtomicInteger(0);
        AtomicBoolean hasNewValue  = new AtomicBoolean(false);

        NumberRequest request = NumberRequest.newBuilder()
                .setFirstValue(0)
                .setLastValue(30)
                .build();

        stub.streamNumbers(request, new StreamObserver<NumberResponse>() {
            @Override
            public void onNext(NumberResponse response) {
                int v = response.getValue();
                pendingValue.set(v);
                hasNewValue.set(true);
                System.out.println("    число от сервера:" + v);
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Stream error: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("    [stream completed]");
            }
        });

        int currentValue = 0;
        for (int i = 0; i < 50; i++) {
            Thread.sleep(1000);

            int serverContrib = 0;
            if (hasNewValue.getAndSet(false)) {
                serverContrib = pendingValue.get();
            }

            currentValue = currentValue + serverContrib + 1;
            System.out.println("currentValue:" + currentValue);
        }

        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }
}
