package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Users;
import com.example.demo.service.BCryptService;
import com.example.demo.service.TokenService;
import com.example.demo.service.UsersService;

@RestController
@RequestMapping("/usuarios")
public class UsersController {

    private final UsersService usersService;
    private final TokenService tokenService;
    private final BCryptService bcryptService;

 

    public UsersController(UsersService usersService,
    		TokenService tokenService,
    		BCryptService bcryptService) {
		super();
		this.usersService = usersService;
		this.tokenService = tokenService;
		this.bcryptService = bcryptService;
	}
    

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestParam String email,
            @RequestParam String senha) {
                  String token = usersService.autenticar(
                    email,
                    senha);
            return ResponseEntity.ok(token);
        
    }
	
 
    @PostMapping("/gravar")
    public ResponseEntity<Users> gravar(
            @RequestHeader("Authorization") String bearerToken,
            @RequestBody Users user) {
        String token = bearerToken.replace("Bearer ", "");
        String emailLogado = tokenService.validarToken(token);
        if (emailLogado == null || emailLogado.isBlank()) {
            return ResponseEntity.status(401).build();
        }
        Users usuarioSalvo = usersService.gravar(user);
        return ResponseEntity.ok(usuarioSalvo);
    }

 
    
    @PostMapping("/token")
    public ResponseEntity<String> gerarTokens(
            @RequestParam String email) {

        Users usuario = usersService.buscarPorEmail(email);

        String token = tokenService.gerarToken(usuario);

        return ResponseEntity.ok(token);
    }

    @PostMapping("/validar")
    public ResponseEntity<String> validarToken(
            @RequestHeader("Authorization") String bearerToken) {

        String token = bearerToken.replace("Bearer ", "");

        String email = tokenService.validarToken(token);

        if (email == null || email.isBlank()) {
            return ResponseEntity.status(401)
                    .body("Token inválido ou expirado");
        }

        return ResponseEntity.ok(
                "Token válido para: " + email);
    }

  
    
    @GetMapping("/email-token")
    public ResponseEntity<String> obterEmailToken(
            @RequestParam String token) {

        return ResponseEntity.ok(
                usersService.obterEmailToken(token));
    }
    
    @GetMapping("/validar-email")
    public ResponseEntity<Boolean> validarEmail(
            @RequestParam String token,
            @RequestParam String email) {

        return ResponseEntity.ok(
                usersService.validarEmailToken(
                        token,
                        email));
    }
    
    @GetMapping("/usuario-token")
    public ResponseEntity<Users> obterUsuarioToken(
            @RequestParam String token) {

        return ResponseEntity.ok(
                usersService.obterUsuarioDoToken(token));
    }
    
    
    @GetMapping("/validar-usuario")
    public ResponseEntity<Boolean> validarUsuario(
            @RequestParam String token) {

        return ResponseEntity.ok(
                usersService.validarTokenUsuario(token));
    }
    
    @GetMapping("/tempo-restante")
    public ResponseEntity<Long> tempoRestante(
            @RequestParam String token) {

        return ResponseEntity.ok(
                usersService.obterTempoRestanteToken(token));
    }
    
    
    @GetMapping("/autorizado")
    public ResponseEntity<Boolean> autorizado(
            @RequestParam String token,
            @RequestParam String perfil) {

        return ResponseEntity.ok(
                usersService.autorizado(
                        token,
                        perfil));
    }
    
    
    @GetMapping("/admin")
    public ResponseEntity<Boolean> admin(
            @RequestParam String token) {

        return ResponseEntity.ok(
                usersService.isAdmin(token));
    }
    
    
    @GetMapping("/user")
    public ResponseEntity<Boolean> user(
            @RequestParam String token) {

        return ResponseEntity.ok(
                usersService.isUser(token));
    }
    
    
    
    
    
 
}