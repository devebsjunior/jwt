package com.example.demo.service;
 
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.demo.model.Users;
import com.example.demo.repository.UsersRepository;


@Component
public class UsersService {
   
	private static final Logger logger = LoggerFactory.getLogger(UsersService.class);
    
	private final UsersRepository repository;
    private final BCryptService bCryptService;
    private final TokenService tokenService;

    public UsersService(
            UsersRepository repository,
            BCryptService bCryptService,
            TokenService tokenService) {
        this.repository = repository;
        this.bCryptService = bCryptService;
        this.tokenService = tokenService;
    }

    public Users gravar(Users user) {
        if (repository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email já cadastrado");
        }
        user.setSenha(
                bCryptService.hash(user.getSenha())
        );
        return repository.save(user);
    }
 
    
    public String autenticar(String email, String senha) {
        Optional<Users> usuario =
                repository.findByEmail(email);
        if (usuario.isEmpty()) {
            throw new RuntimeException(
                    "Usuário não encontrado");
        }
        if (!senha.equals(usuario.get().getSenha())) {
            throw new RuntimeException(
                    "Senha inválida");
        }
        return tokenService.gerarToken(usuario.get());
    }

	public Users buscarPorEmail(String email) {
		 return repository.findByEmail(email)
				 .orElseThrow(() ->
		 new RuntimeException("Usuário não encontrado"));
	}
	
	
	 public String obterEmailToken(String token) {
		 return tokenService.getEmailToken(token);
      }

	 
	  public String obterNomeToken(String token) {   
		  return tokenService.getNomeToken(token); 
	 }
 

  
	   

	      /**
	       * Valida se o token é válido.
	       */
	      public boolean validarToken(String token) {
	          return tokenService.tokenValido(token);
	      }

	      /**
	       * Obtém o email contido no token.
	       */
	    

	      /**
	       * Valida se o email informado corresponde ao token.
	       */
	      public boolean validarEmailToken(
	              String token,
	              String email) {
	          return tokenService.validarPorEmail(
	                  token,
	                  email);
	      }

	      
	      public boolean validarUsernameEmailToken(
	              String token,
	              String username,
	              String email) {
	          return tokenService.validarPorNomeEmail(
	                  token,
	                  username,
	                  email);
	      }

	      
	      public boolean validarTokenUsuario(String token) {
	          String email =
	                  tokenService.getEmailToken(token);
	          if (email == null) {
	              return false;
	          }
	          Users usuario = buscarPorEmail(email);
	          return tokenService.validarAcessoCompleto(
	                  token,
	                  usuario);
	      }

	      public Users obterUsuarioDoToken(String token) {
	          String email =
	                  tokenService.getEmailToken(token);
	          if (email == null) {
	              throw new RuntimeException("Token inválido");
	          }
	          return buscarPorEmail(email);
	      }

	      public boolean validarTempoRestante(
	              String token,
	              long minutos) {

	          return tokenService.validoPorMaisXMinutos(
	                  token,
	                  minutos);
	      }

	       
	      public long obterTempoRestanteToken(String token) {
	          return tokenService.getTempoRestanteEmMinutos(
	                  token);
	      }

	      /**
	       * Verifica autorização por perfil.
	       */
	      public boolean autorizado(
	              String token,
	              String perfil) {
	          String email =
	                  tokenService.getEmailToken(token);

	          if (email == null) {
	              return false;
	          }
	          return tokenService.autorizado(
	                  token,
	                  email,
	                  perfil);
	      }

	      public String autenticar2(String email, String senha) {

	    	    logger.info("Tentando autenticar usuário: {}", email);

	    	    Optional<Users> usuario = repository.findByEmail(email);

	    	    if (usuario.isEmpty()) {
	    	        logger.error("Usuário não encontrado: {}", email);
	    	        throw new RuntimeException("Usuário não encontrado");
	    	    }

	    	    logger.info("Usuário encontrado: {}", usuario.get().getEmail());

	    	    try {

	    	        if (!bCryptService.matches(
	    	                senha,
	    	                usuario.get().getSenha())) {

	    	            logger.error("Senha inválida para {}", email);
	    	            throw new RuntimeException("Senha inválida");
	    	        }

	    	        String token = tokenService.gerarToken(usuario.get());

	    	        logger.info("Token gerado com sucesso para {}", email);

	    	        return token;

	    	    } catch (Exception e) {

	    	        logger.error("Erro durante autenticação", e);

	    	        throw new RuntimeException(
	    	                "Erro ao autenticar usuário",
	    	                e);
	    	    }
	    	}
	      public boolean isAdmin(String token) {
	          return autorizado(
	                  token,
	                  "ADMIN");
	      }

	   
	      public boolean isUser(String token) {

	          return autorizado(
	                  token,
	                  "USER");
    }
 }