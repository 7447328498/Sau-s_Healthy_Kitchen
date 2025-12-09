package com.ecom.config;

import java.io.IOException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.ecom.model.UserDtls;
import com.ecom.repository.UserRepository;
import com.ecom.service.UserService;
import com.ecom.util.AppConstant;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthFailureHandlerImpl extends SimpleUrlAuthenticationFailureHandler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    private static final String INVALID_CREDENTIALS = "Invalid email or password.";
    private static final String ACCOUNT_LOCKED = "Your account is locked due to multiple failed attempts.";
    private static final String ACCOUNT_INACTIVE = "Your account is inactive.";
    private static final String ACCOUNT_UNLOCKED = "Your account is now unlocked. Please try to login again.";
    private static final String ACCOUNT_STILL_LOCKED = "Your account is still locked. Please try again later.";

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {

        String email = request.getParameter("username");
        Optional<UserDtls> optionalUser = userRepository.findByEmail(email);

        if (!optionalUser.isPresent()) {
            exception = new LockedException(INVALID_CREDENTIALS);
            redirectFailure(request, response, exception);
            return;
        }

        UserDtls user = optionalUser.get();

        if (!user.getIsEnable()) {
            exception = new LockedException(ACCOUNT_INACTIVE);
            redirectFailure(request, response, exception);
            return;
        }

        if (!user.getAccountNonLocked()) {
            if (userService.unlockAccountTimeExpired(user)) {
                exception = new LockedException(ACCOUNT_UNLOCKED);
                userService.resetFailedAttempts(user);
            } else {
                exception = new LockedException(ACCOUNT_STILL_LOCKED);
            }
            redirectFailure(request, response, exception);
            return;
        }

        if (user.getFailedAttempt() < AppConstant.ATTEMPT_TIME - 1) {
            userService.increaseFailedAttempt(user);
        } else {
            userService.userAccountLock(user);
            exception = new LockedException(ACCOUNT_LOCKED);
        }

        redirectFailure(request, response, exception);
    }

    // CHANGED: Redirect to /signin instead of /login
    private void redirectFailure(HttpServletRequest request, HttpServletResponse response,
                                AuthenticationException exception) throws IOException, ServletException {
        super.setDefaultFailureUrl("/signin?error=true");
        super.onAuthenticationFailure(request, response, exception);
    }
}