package quizz.config;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import quizz.repository.GuestUserRepository;
import quizz.repository.UserRepository;
import quizz.security.PlayerIdentity;
import quizz.security.PlayerPrincipal;
import quizz.security.PlayerType;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;

    private final UserRepository userRepository;
    private final GuestUserRepository guestUserRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String token = getToken(request);
        if (token != null
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                String type = jwtUtil.getPlayerType(token);
                Long id = jwtUtil.getPlayerId(token);

                UserDetails userDetails;
                PlayerType playerType;
                if ("USER".equals(type)) {
                    playerType = PlayerType.USER;
                    userDetails = userRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Player not found"));
                } else if ("GUEST".equals(type)) {
                    playerType = PlayerType.GUEST;
                    userDetails = guestUserRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Player not found"));
                } else {
                    throw new IllegalArgumentException("Unknown player type");
                }

                if (jwtUtil.isTokenValid(token, userDetails)) {
                    PlayerIdentity identity = new PlayerIdentity(id, playerType);
                    PlayerPrincipal principal = new PlayerPrincipal(identity, userDetails);
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    principal, null, principal.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (JwtException | IllegalArgumentException ex) {
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid or expired token");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private String getToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        return null;
    }
}
