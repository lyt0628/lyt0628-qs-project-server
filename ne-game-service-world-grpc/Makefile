PROTOC = protoc
PROTO_PATH = src/main/proto
JAVA_OUT = src/main/java
PROTO_FILES = $(PROTO_PATH)/world.proto

.PHONY: proto
proto:
	$(PROTOC) \
		--java_out=$(JAVA_OUT) \
		--grpc-java_out=$(JAVA_OUT) \
		--proto_path=$(PROTO_PATH) \
		$(PROTO_FILES)

.PHONY: clean-proto
clean-proto:
	rm -rf $(JAVA_OUT)/top/kzre/negame/worldgrpc/proto/*