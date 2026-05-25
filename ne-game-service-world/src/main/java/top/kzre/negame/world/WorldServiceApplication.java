package top.kzre.negame.world;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Hello world!
 *
 */
@SpringBootApplication(exclude = {
        net.devh.boot.grpc.server.autoconfigure.GrpcServerMicrometerTraceAutoConfiguration.class
})
public class WorldServiceApplication
{
    public static void main( String[] args )
    {

        SpringApplication.run(WorldServiceApplication.class);
    }
}
