import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.logging.Logger;

@Component
public class RouteInterceptor implements HandlerInterceptor {
    private static final Logger logger = LoggerFactory.getLogger(RouteInterceptor.class);
    private static final String ROUTE_START_TIME = "routeStartTime";
    private static final String ROUTE_MAPPING = "routeMapping";

    /**
     * PRE-HANDLER: Antes do handler processar
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. Armazena tempo de início
        // 2. Loga mapeamento de rota
        // 3. Valida se deve processar
        return true;
    }

    /**
     * POST-HANDLER: Depois do handler processar
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {
        // 1. Calcula tempo de execução
        // 2. Loga resultado
        // 3. Detecta rotas lentas
    }

    /**
     * COMPLETION: Após resposta enviada
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 1. Loga status final
        // 2. Limpa atributos
        // 3. Trata exceções
    }
}