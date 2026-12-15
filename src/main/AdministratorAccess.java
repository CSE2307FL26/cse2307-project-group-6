
package main;

final class AdministratorAccess {
    private static final String DEMO_PASSWORD = "ab123";
    private boolean authenticated;

    boolean login(String password) {
        authenticated = DEMO_PASSWORD.equals(password);
        return authenticated;
    }

    void logout() {
        authenticated = false;
    }

    void requireLogin() {
        if (!authenticated) {
            throw new IllegalStateException(
                "Administrator login required.");
        }
    }
}
