package top.kzre.neframework.envelope;


import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.envelope.protocol.Envelope;

@Getter
@Slf4j
public class RequestContext {
    private final Envelope requestEnvelope;

    private final Session session;

    public RequestContext(Envelope requestEnvelope, Session session) {
        this.requestEnvelope = requestEnvelope;
        this.session = session;
    }


}