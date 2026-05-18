package top.kzre.neframework.envelope;

public interface RequestEntry
{
    boolean isStream();

    int getMessageType();

    Class<?> getRequestType();

    Class<?> getResponseType();

    InternalMessageMapper getMapper();

}