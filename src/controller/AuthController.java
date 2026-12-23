package controller;

import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import api.AuthApiClient;
import model.User;
import view.LoginPanel;

public class AuthController {
    private final LoginPanel loginPanel;
    private final AuthApiClient authApiClient;
    private final Consumer<User> onLoginSuccess;

    public AuthController(LoginPanel loginPanel) {
        this(loginPanel, new AuthApiClient(), user -> loginPanel.showMessage(
                "Login berhasil. Selamat datang, " + user.getNama() + ".", false));
    }

    public AuthController(LoginPanel loginPanel, Consumer<User> onLoginSuccess) {
        this(loginPanel, new AuthApiClient(), onLoginSuccess);
    }

    public AuthController(LoginPanel loginPanel, AuthApiClient authApiClient, Consumer<User> onLoginSuccess) {
        this.loginPanel = loginPanel;
        this.authApiClient = authApiClient;
        this.onLoginSuccess = onLoginSuccess;
        loginPanel.getLoginButton().addActionListener(event -> login());
    }

    private void login() {
        String email = loginPanel.getEmail();
        String password = loginPanel.getPassword();
        if (email.isBlank() || password.isBlank()) {
            loginPanel.showMessage("Email dan kata sandi wajib diisi.", true);
            return;
        }

        loginPanel.showMessage(" ", true);
        loginPanel.setSubmitting(true);
        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return authApiClient.login(email, password);
            }

            @Override
            protected void done() {
                try {
                    onLoginSuccess.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    loginPanel.showMessage("Proses login terhenti. Silakan coba lagi.", true);
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    loginPanel.showMessage(cause == null ? "Login gagal." : cause.getMessage(), true);
                } finally {
                    loginPanel.setSubmitting(false);
                }
            }
        }.execute();
    }
}