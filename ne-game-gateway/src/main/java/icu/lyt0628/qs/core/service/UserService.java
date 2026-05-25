package icu.lyt0628.qs.core.service;

public interface UserService {
    boolean login(String playerId, String password);

    boolean logup(String playerId, String password);
}
