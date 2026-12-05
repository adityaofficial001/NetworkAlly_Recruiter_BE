package com.networkally.recruiter.config;

/**
 * Identity headers set by the API gateway after it validates the user's token.
 */
public final class GatewayHeaders {

    public static final String USER_ID = "X-User-Id";
    public static final String USER_EMAIL = "X-User-Email";

    private GatewayHeaders() {
    }
}
