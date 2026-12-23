package api;

import java.net.CookieManager;
import java.net.CookiePolicy;

public final class AuthSession {
    private static final CookieManager COOKIE_MANAGER =
            new CookieManager(null, CookiePolicy.ACCEPT_ALL);

    private AuthSession() {
    }

    public static CookieManager cookieManager() {
        return COOKIE_MANAGER;
    }

    public static void clear() {
        COOKIE_MANAGER.getCookieStore().removeAll();
    }
}