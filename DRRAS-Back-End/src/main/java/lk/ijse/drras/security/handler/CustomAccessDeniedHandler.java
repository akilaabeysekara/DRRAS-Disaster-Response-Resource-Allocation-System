    package lk.ijse.drras.security.handler;

    import jakarta.servlet.ServletException;
    import jakarta.servlet.http.HttpServletRequest;
    import jakarta.servlet.http.HttpServletResponse;
    import lombok.extern.slf4j.Slf4j;
    import org.springframework.security.access.AccessDeniedException;
    import org.springframework.security.web.access.AccessDeniedHandler;
    import org.springframework.stereotype.Component;

    import java.io.IOException;

    @Slf4j
    @Component
    public class CustomAccessDeniedHandler implements AccessDeniedHandler {

        @Override
        public void handle(
                HttpServletRequest request,
                HttpServletResponse response,
                AccessDeniedException accessDeniedException
        ) throws IOException, ServletException {

            log.warn("Rejected unauthorized {} {}", request.getMethod(), pathOf(request));
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");

            response.getWriter().write("""
            {
                "status":403,
                "message":"Forbidden - Access denied"
            }
            """);
        }

        private static String pathOf(HttpServletRequest request) {
            String path = request.getRequestURI() == null ? "" : request.getRequestURI();
            int query = path.indexOf('?');
            if (query >= 0) {
                path = path.substring(0, query);
            }
            return path;
        }
    }