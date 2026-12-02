package com.demo.security;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import java.util.regex.Pattern;

@ValidAuthenticationInput
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class AuthenticationInputValidationInterceptor {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    @AroundInvoke
    public Object validateInput(InvocationContext context) throws Exception {
        Object[] parameters = context.getParameters();
        if (parameters.length != 2
                || !(parameters[0] instanceof String email)
                || !(parameters[1] instanceof String password)
                || email.length() > 150
                || !EMAIL_PATTERN.matcher(email).matches()
                || password.isBlank()) {
            return null;
        }

        return context.proceed();
    }
}
