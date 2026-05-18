package top.kzre.neframework.network;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import reactor.core.publisher.Flux;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DefaultStreamRequest<T> implements StreamRequest<T>{
    private Flux<T> data;
    private String path;
}
