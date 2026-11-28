package io.github.CaioRibas2003.bk_control.Security;

import io.github.CaioRibas2003.bk_control.Model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class FirstAccessFilter extends OncePerRequestFilter {

    private static final String CHANGE_PASSWORD_PATH = "/auth/first-access/password";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.getPrincipal() instanceof User user
                && user.isFirstAccess()
                && !CHANGE_PASSWORD_PATH.equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Troca de senha obrigatoria no primeiro acesso");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
