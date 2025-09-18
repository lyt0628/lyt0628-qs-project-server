package icu.lyt0628.qs.jfbx;

public enum FBXDataCategory {
    BASIC, ARRAY, SPECIAL;

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}