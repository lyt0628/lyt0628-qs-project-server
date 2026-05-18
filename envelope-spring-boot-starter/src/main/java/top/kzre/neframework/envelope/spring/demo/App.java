package top.kzre.neframework.envelope.spring.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import top.kzre.neframework.envelope.spring.EnableEnvelopeServer;

@EnableEnvelopeServer
@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class);
    }
}
