package icu.lyt0628.qs.util.idgenerator;

public class QSId {
    private static QSIdSpec qsIdSpec;

    public static IdGenerator playerId(){
        return qsIdSpec.playerId();
    }
}
