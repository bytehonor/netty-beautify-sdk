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
