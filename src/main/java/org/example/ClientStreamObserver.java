package org.example;

import io.grpc.stub.StreamObserver;
import org.example.grpc.NumberResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientStreamObserver implements StreamObserver<NumberResponse> {
    private static final Logger log = LoggerFactory.getLogger(ClientStreamObserver.class);

    private final AtomicInteger pendingValue;
    private final AtomicBoolean hasNewValue;
    private final AtomicBoolean streamDone;

    public ClientStreamObserver(AtomicInteger pendingValue, AtomicBoolean hasNewValue, AtomicBoolean streamDone) {
        this.pendingValue = pendingValue;
        this.hasNewValue = hasNewValue;
        this.streamDone = streamDone;
    }

    @Override
    public void onNext(NumberResponse response) {
        int v = response.getValue();
        pendingValue.set(v);
        hasNewValue.set(true);
        log.info("new value:{}", v);
    }

    @Override
    public void onError(Throwable t) {
        log.error("stream error: {}", t.getMessage());
        streamDone.set(true);
    }

    @Override
    public void onCompleted() {
        log.info("request completed");
        streamDone.set(true);
    }
}
