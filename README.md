# gRPC Number Stream

A Java demo of a server-side streaming gRPC service that streams a range of integers from server to client, with the client combining server values and its own counter in real time.

## Architecture

```
NumberStreamClient  ──(gRPC stream)──►  NumberStreamServer
        │                                       │
  ClientStreamObserver                 NumberStreamServiceImpl
  (handles onNext/onError/onCompleted)  (streams numbers with 2 s delay)
```

**Proto contract** (`src/main/proto/numbers.proto`):

```protobuf
service NumberStreamService {
  rpc StreamNumbers(NumberRequest) returns (stream NumberResponse);
}
```

The server streams every integer in `(firstValue, lastValue]` with a 2-second pause between each value.

## Prerequisites

| Tool | Version |
|------|---------|
| JDK  | 21+     |
| Maven | 3.8+   |

## Build

```bash
mvn clean package
```

Protobuf/gRPC sources are generated automatically during `compile` via `protobuf-maven-plugin`.

## Run

Start the server first, then the client — each in its own terminal.

**Server** (listens on `:9090`):

```bash
mvn exec:java -Dexec.mainClass="org.example.NumberStreamServer"
```

**Client** (connects to `localhost:9090`, requests values 1–10):

```bash
mvn exec:java -Dexec.mainClass="org.example.NumberStreamClient"
```

## How it works

1. The client sends `NumberRequest{firstValue=1, lastValue=10}`.
2. The server streams integers `2, 3, … 10`, one every 2 seconds.
3. On every client-side tick (1 s) the client computes:
   ```
   currentValue = currentValue + serverContrib + 1
   ```
   where `serverContrib` is the latest value received from the server (0 if no new value since the last tick).
4. When the stream completes the client shuts down the channel gracefully.

## Project structure

```
src/
├── main/
│   ├── java/org/example/
│   │   ├── NumberStreamServer.java   # gRPC server + service impl
│   │   ├── NumberStreamClient.java   # async streaming client
│   │   └── ClientStreamObserver.java # StreamObserver implementation
│   ├── proto/
│   │   └── numbers.proto             # service definition
│   └── resources/
│       └── logback.xml               # logging config
```

## Tech stack

- **gRPC / Netty** — `io.grpc:grpc-netty-shaded` 1.64.0
- **Protocol Buffers** — 3.25.1
- **Logback** — structured logging
- **Java 21 virtual threads** — server thread pool via `Executors.newVirtualThreadPerTaskExecutor()`
