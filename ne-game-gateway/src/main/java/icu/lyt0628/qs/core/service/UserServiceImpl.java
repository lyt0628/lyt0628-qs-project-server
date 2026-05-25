package icu.lyt0628.qs.core.service;

import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Override
    @Deprecated
    public boolean login(String playerId, String password) {
        return false;
    }

    @Override
    public boolean logup(String playerId, String password) {
        return true;
    }
}