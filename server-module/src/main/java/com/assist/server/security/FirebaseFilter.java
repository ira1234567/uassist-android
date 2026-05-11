package com.assist.server.security;

import com.assist.server.model.dto.FirebaseUserPrincipal;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class FirebaseFilter extends OncePerRequestFilter {

    private final FirebaseAuth firebaseAuth;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        //Шукаємо заголовок Authorization
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7); //Обрізаємо "Bearer "

            try {
                //перевірка токена
                FirebaseToken decodedToken = firebaseAuth.verifyIdToken(token);
                FirebaseUserPrincipal principal = new FirebaseUserPrincipal(
                        decodedToken.getUid(),
                        decodedToken.getEmail()
                );

                //створюєм об'єкт авторизації
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        principal, null, new ArrayList<>()
                );

                //Кладемо юзера в контекст спрінга
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (FirebaseAuthException e) {
                //Якщо токен підроблений або прострочений
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }

        //Йдемо далі до наступного фільтра або контролера
        filterChain.doFilter(request, response);
    }
}
