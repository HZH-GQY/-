package org.example.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.utils.JwtUtils;

import java.io.IOException;

@Slf4j
@WebFilter(urlPatterns = "/*")
public class TokenFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        //1.获取到请求路径
       String requestURI = request.getRequestURI();

        //2.判断是否为登录请求，是则放行
        if (requestURI.equals("/login")) {
            log.info("登录请求,放行");
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }
        //3.获取请求头中的token
        String token = request.getHeader("token");
        //4.判断token是否存在,不存在则返回401
        if(token == null || token.isEmpty()){
            log.info("令牌为空,响应401");
            response.setStatus(401);
            return;
        }
        //5.若存在则校验令牌,若校验失败则返回401
        try {
            JwtUtils.parseJWT(token);
        }catch (Exception e){
            log.info("令牌非法,响应401");
            response.setStatus(401);
            return;
        }
        //6.校验成功则放行
        log.info("令牌合法,放行");
        filterChain.doFilter(servletRequest, servletResponse);
    }
}
