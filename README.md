# netty-beautify-sdk

bytehonor netty protocol SDK.

## features

- Netty client/server with heartbeat and lifecycle management
- Custom length + checksum frame protocol (`NettyFrameCodec`)
- Typed `NettyPayload` JSON transport and subject consumer dispatch
- Optional AES zero-padding compatibility utilities

## protocol

```
head(1) + length(4) + data(N) + check(4) + end(1)
length = data.length + check.length + end.length
check  = sum(length.bytes + data.bytes)
0x24 = $, 0x26 = &
```

see `doc/README.md` for protocol v0 details.

## explicit usage

### client

```java
NettyClient client = NettyClient.builder("127.0.0.1", 90)
    .listener(new NettyClientListener() {
        @Override
        public void onOpen(String stamp) {
            NettyMessageSender.send(stamp, NettyPayload.of("hello"));
        }
    })
    .consumer(new AbstractNettyConsumer<SubscribeResponse>() {
        @Override
        public Class<SubscribeResponse> target() {
            return SubscribeResponse.class;
        }

        @Override
        public void process(String stamp, SubscribeResponse target) {
            // handle payload
        }
    })
    .build();
client.run(); // or builder.start()
```

### server

```java
NettyServer server = NettyServer.builder(85)
    .listener(new NettyServerListener() {
        @Override
        public void onConnected(String stamp) {
        }
    })
    .consumer(new AbstractNettyConsumer<SubscribeRequest>() {
        @Override
        public Class<SubscribeRequest> target() {
            return SubscribeRequest.class;
        }

        @Override
        public void process(String stamp, SubscribeRequest target) {
            // handle payload
        }
    })
    .build();
server.start(); // or builder.start()
```

Only `listener(...)` and `consumer(...)` / `consumers(...)` are exposed by the builder; raw handler APIs are internal to the SDK.
