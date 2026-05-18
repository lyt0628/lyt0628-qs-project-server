package top.kzre.neframework.network;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;


@Data
public class DefaultRequest <T> implements Request<T> {
    private final String path;
    private  T data;
    private final boolean expectingResponse;

    public DefaultRequest(String path, boolean expectingResponse, T data) {
        this.path = path;
        this.data = data;
        this.expectingResponse = expectingResponse;
    }
    public DefaultRequest(String path, boolean expectingResponse) {
        this.path = path;
        this.expectingResponse = expectingResponse;
    }
}
