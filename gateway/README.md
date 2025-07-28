

## 生成文件

根目录执行

```text
protoc -I proto -I googleapis --go_out=./gateway --go_opt=paths=source_relative --go-grpc_out=./gateway --go-grpc_opt=paths=source_relative --grpc-gateway_out=./gateway --grpc-gateway_opt=paths=source_relative --openapiv2_out=./gateway --openapiv2_opt logtostderr=true --openapiv2_opt allow_merge=true proto/top/ssyo/mbd/grpc/v1/*.proto
```

启动

```
go run ./cmd/main.go --grpc-server-endpoint=localhost:9090
```
