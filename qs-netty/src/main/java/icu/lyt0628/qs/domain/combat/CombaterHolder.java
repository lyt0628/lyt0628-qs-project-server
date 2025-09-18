package icu.lyt0628.qs.domain.combat;

public interface CombaterHolder {
    Combater getCombater();
    void setCombater(Combater combater);
    void addCombaterListener(CombaterListener listener);
    void removeCombaterListener(CombaterListener listener);
}
