package studysync;

import javax.swing.*;
import java.io.IOException;
import account.AccountManager;
import account.LoginPage;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                AccountManager accountManager =
                    new AccountManager();

                LoginPage loginPage =
                    new LoginPage(accountManager);

                loginPage.setVisible(true);

            } catch (IOException e) {

                JOptionPane.showMessageDialog(
                    null,
                    "Unable to load student accounts.",
                    "System Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
