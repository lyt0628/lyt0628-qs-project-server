package top.kzre.neframework.network;

public interface RequestContext {
    String getPath();
    String getTag();
    long getTimestamp();
    Session getSession();

}
