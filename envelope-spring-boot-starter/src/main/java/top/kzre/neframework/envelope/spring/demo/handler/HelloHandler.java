package top.kzre.neframework.envelope.spring.demo.handler;

import ch.qos.logback.classic.encoder.JsonEncoder;
import ch.qos.logback.core.net.ObjectWriterFactory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.CharSet;
import org.springframework.boot.json.JacksonJsonParser;
import reactor.core.publisher.Mono;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.IServerRequestHandler;
import top.kzre.neframework.envelope.RequestContext;

import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;

import java.nio.charset.StandardCharsets;

@Slf4j
@EnvelopeHandler(messageType = 100, mapperClass = HelloHandler.class)
public class HelloHandler implements
        IServerRequestHandler<HelloHandler.HelloRequest, HelloHandler.HelloResponse>,
        IMessageMapper<HelloHandler.HelloResponse, HelloHandler.HelloRequest>
  {
    @Override
    public Mono<HelloResponse> handle(HelloRequest request, RequestContext context) {
        log.info("get client connected successfully.");
        return Mono.just(new HelloResponse("hello"));
    }

      @Override
      public byte[] serializeOutMessage(HelloResponse request) {
          return  request.message.getBytes(StandardCharsets.US_ASCII);
      }

      @Override
      public HelloRequest deserializeInMessage(byte[] body) {
          return new HelloRequest();
      }

      public static class HelloRequest{}
    @Data
    @AllArgsConstructor
    public static class HelloResponse{
        private String message;
    }
}
