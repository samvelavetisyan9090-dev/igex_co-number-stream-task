package org.example;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.example.grpc.NumberRequest;
import org.example.grpc.NumberStreamServiceGrpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class NumberStreamClient {
    private static final Logger log = LoggerFactory.getLogger(NumberStreamClient.class);

    public static void main(String[] args) throws Exception {
        log.info("numbers Client is starting...");

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        NumberStreamServiceGrpc.NumberStreamServiceStub stub =
                NumberStreamServiceGrpc.newStub(channel);

        AtomicInteger pendingValue = new AtomicInteger(0);
        AtomicBoolean hasNewValue  = new AtomicBoolean(false);
        AtomicBoolean streamDone   = new AtomicBoolean(false);

        NumberRequest request = NumberRequest.newBuilder()
                .setFirstValue(1)
                .setLastValue(10)
                .build();

        stub.streamNumbers(request, new ClientStreamObserver(pendingValue, hasNewValue, streamDone));

        int currentValue = 1;
        log.info("currentValue:{}", currentValue);

        while (true) {
            Thread.sleep(1000);
            if (streamDone.get()) break;

            int serverContrib = 0;
            if (hasNewValue.getAndSet(false)) {
                serverContrib = pendingValue.get();
            }

            currentValue = currentValue + serverContrib + 1;
            log.info("currentValue:{}", currentValue);
        }

        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }
}