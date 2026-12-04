package passwordmanager;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException, GeneralSecurityException {

        Scanner sc = new Scanner(System.in);

      

Authentication auth = new Authentication();
//first time master password setup

String authenticatedPassword = null;
if (!auth.isSetup()) {

    System.out.println("===== First Time Setup =====");

    System.out.print("Create Master Password: ");

    String newPassword = sc.nextLine();

    auth.setup(newPassword);

    System.out.println("Master Password Created Successfully!");
}

//login authentication
int attempts = 3;
boolean authenticated = false;

while (attempts > 0) {

    System.out.print("Enter Master Password: ");

    String password = sc.nextLine();

    if (auth.login(password)) {

        System.out.println("Login Successful!");
        authenticated = true;
        authenticatedPassword = password;
        break;

    
    } else {

        attempts--;

        System.out.println("Incorrect Password!");

        System.out.println("Attempts remaining: " + attempts);
    }
}

if (!authenticated) {

    System.out.println("Access Denied!");

    sc.close();
    return;
}

PasswordManager pm =
new PasswordManager(authenticatedPassword);


        
        
        int choice;

        while (true) {

            System.out.println("\n==============================");
            System.out.println("   SECURE PASSWORD MANAGER");
            System.out.println("==============================");

            System.out.println("1. Add Credential");
            System.out.println("2. View Credentials");
            System.out.println("3. Search Credential");
            System.out.println("4. Update Credential");
            System.out.println("5. Delete Credential");
            System.out.println("6. Exit");
            System.out.println("7. Change Master Password");
            System.out.println("8. Restore Backup");

            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter Website: ");
                    String website = sc.nextLine();

                    System.out.print("Enter Username: ");
                    String username = sc.nextLine();

                    System.out.print("Enter Password: ");
                    String password = sc.nextLine();

                    pm.addCredential(website, username, password);
                    break;

                case 2:
                    pm.viewCredentials();
                    break;

                case 3:
                    System.out.print("Enter Website to Search: ");
                    website = sc.nextLine();

                    pm.searchCredential(website);
                    break;

                case 4:
                    System.out.print("Enter Website to Update: ");
                    website = sc.nextLine();

                    System.out.print("Enter New Username: ");
                    username = sc.nextLine();

                    System.out.print("Enter New Password: ");
                    password = sc.nextLine();

                    pm.updateCredential(website, username, password);
                    break;

                case 5:
                    System.out.print("Enter Website to Delete: ");
                    website = sc.nextLine();

                    pm.deleteCredential(website);
                    break;

                case 6:
                    System.out.println("Thank you for using Password Manager!");
                    sc.close();
                    return;
                    
                case 7:
                    System.out.print("Enter New Master Password: ");
                    String newMasterPassword = sc.nextLine();

                    System.out.print("Confirm New Master Password: ");
                    String confirmPassword = sc.nextLine();

                    if (!newMasterPassword.equals(confirmPassword)) {
                        System.out.println("Passwords do not match!");
                        break;
                        
                                           }
                    
                    pm.changeMasterPassword(newMasterPassword);
                    break;  
                    
                case 8:
                    System.out.print("Enter Previous Master Password: ");
                    String backupPassword = sc.nextLine();

                    pm.restoreBackup(backupPassword);
                    break;    

                     

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
                                          
    }
    
    
    
}
