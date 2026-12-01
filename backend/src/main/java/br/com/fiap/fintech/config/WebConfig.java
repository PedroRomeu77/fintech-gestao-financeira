package br.com.fiap.fintech.config;

import br.com.fiap.fintech.exception.RegraException;
import br.com.fiap.fintech.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TokenService tokenService;

    public WebConfig(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registroInterceptadores) {
        registroInterceptadores
                .addInterceptor(
                        new HandlerInterceptor() {
                            @Override
                            public boolean preHandle(
                                    HttpServletRequest requisicao,
                                    HttpServletResponse resposta,
                                    Object handler
                            ) {
                                String metodo = requisicao.getMethod();
                                String caminho = requisicao.getRequestURI();
                                if (metodo.equals("OPTIONS")) return true;
                                if (
                                        metodo.equals("POST") &&
                                                (caminho.equals("/api/auth/login") ||
                                                        caminho.equals("/api/auth/logout") ||
                                                        caminho.equals("/api/usuarios"))
                                ) return true;
                                Long idUsuario = tokenService.identificar(
                                        requisicao.getHeader("Authorization")
                                );
                                requisicao.setAttribute("usuarioId", idUsuario);
                                return true;
                            }
                        }
                )
                .addPathPatterns("/api/**");
    }
}