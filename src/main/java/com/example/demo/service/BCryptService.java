package com.example.demo.service;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

@Service
public class BCryptService {
 
    public String hash(String senha) {
        return BCrypt.hashpw(senha, BCrypt.gensalt(12));
    }
 
    public boolean matches(String senha, String senhaHash) {
        return BCrypt.checkpw(senha, senhaHash);
    }
}