package top.kzre.neframework.network;

public interface Request<T> {
    /**
     * 获取领域请求数据。
     */
    T getData();

    String getPath();

    boolean isExpectingResponse();
}
