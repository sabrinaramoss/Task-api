package br.com.testeapi.todolist.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import at.favre.lib.crypto.bcrypt.BCrypt;
import br.com.testeapi.todolist.user.UserModel;


import br.com.testeapi.todolist.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class FilterTaskAuth extends OncePerRequestFilter {

	private final UserRepository userRepository;

	public FilterTaskAuth(UserRepository userRepository) {
		this.userRepository = userRepository;	
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {

		String caminho = request.getServletPath();

		boolean ignorar = !(caminho.equals("/task") || caminho.startsWith("/task/"));

		System.out.println("Filter - caminho:" + caminho);

		System.out.println("Filter - ignorar:" + ignorar);

		return ignorar;

	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		System.out.println("Filter - Entrou no doFilterInternal");

		System.out.println("Filter - URI: "+ request.getRequestURI());

		String authorization = request.getHeader("Authorization");

		if(authorization == null || !authorization.regionMatches(true, 0, "Basic ", 0, 6)) {

			System.out.println("Filter - Basic Auth ausente ou inválido");

			negarAcesso(response);

			return;	

		}

		String base64 = authorization.substring(6).trim();

		if(base64.isEmpty() || base64.length()>8192) {

			negarAcesso(response);

			return;				

		}

		String credenciais;

		try {

			byte[] bytes = Base64.getDecoder().decode(base64);

			credenciais = new String(bytes, StandardCharsets.UTF_8);

		} catch(IllegalArgumentException erro) {

			System.out.println("Filter - base64 inválido");

			negarAcesso(response);

			return;

		}

		int separador = credenciais.indexOf(":");

		if(separador <= 0) {

			negarAcesso(response);

			return;	

		}

		String usuario = credenciais.substring(0, separador);

		String senha = credenciais.substring(separador +1);

		UserModel usuarioBanco = userRepository.findByNome(usuario);

		if(usuarioBanco == null || usuarioBanco.getSenha() == null) {

			System.out.println("Filter - Credenciais rejeitadas");

			negarAcesso(response);

			return;

		}

		boolean senhaValida;

		try {

			senhaValida = BCrypt.verifyer().verify(senha.toCharArray(),usuarioBanco.getSenha()).verified;

		} catch(IllegalArgumentException erro) {

			System.out.println("Filter - Hash BCrypt inválido");

			negarAcesso(response);

			return;

		}

		if(!senhaValida) {

			System.out.println("Filter - Credenciais rejeitadas");

			negarAcesso(response);

			return;

		}

		Long idUser = usuarioBanco.getId();

		System.out.println("Filter - ID autenticado: " + idUser);

		if(idUser == null) {

			throw new ServletException("Usuario autenticado sem ID");

		}

		request.setAttribute("idUser", idUser);

		System.out.println("Filter - Atributo armazenado: " + request.getAttribute("idUser"));

		filterChain.doFilter(request, response);		

	}

	private void negarAcesso(HttpServletResponse response) 
		throws IOException {

			response.setHeader("WWW-Authenticate", "Basic realm=\"Task API\", charset=\"UTF-8\"");

			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Usuário ou senha inválidos");

		}

}




