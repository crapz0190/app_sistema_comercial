package com.appcomercial.comercial.services;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Service
public class TokenBlacklistService {
    // Un set thread-safe para guardar los tokens invalidados
    private final Set<String> blacklist = Collections.synchronizedSet(new HashSet<>());

    public void addToBlacklist(String token) {
        blacklist.add(token);
    }

    public boolean isBlacklisted(String token) {
        return blacklist.contains(token);
    }
}
