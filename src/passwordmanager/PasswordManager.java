package passwordmanager;

import java.util.Arrays;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.Iterator;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class PasswordManager {

	private String masterPassword;
	
	  private ArrayList<Credential> credentials;
	    
	  private static final Path VAULT_FILE =
		        Paths.get("data", "credentials.dat");
	  
	  private static final Path AUTH_FILE =
		        Paths.get("data", "auth.dat");
	  
	  // Temporary and backup files
	  private static final Path TEMP_VAULT =
		        Paths.get("data", "credentials.tmp");

		private static final Path TEMP_AUTH =
		        Paths.get("data", "auth.tmp");

		private static final Path BACKUP_VAULT =
		        Paths.get("data", "credentials.backup");

		private static final Path BACKUP_AUTH =
		        Paths.get("data", "auth.backup");

	public PasswordManager(String masterPassword)
	        throws IOException, GeneralSecurityException {

	    this.masterPassword = masterPassword;

	  
	    credentials = new ArrayList<>();
	    loadCredentials();

	    
	}
	private void moveFile(Path source, Path target) throws IOException {
		
		 try {
		        Files.move(source, target,
		                StandardCopyOption.ATOMIC_MOVE,
		                StandardCopyOption.REPLACE_EXISTING);

		    } catch (AtomicMoveNotSupportedException e) {

		        Files.move(source, target,
		                StandardCopyOption.REPLACE_EXISTING);
		    }
	}
	    
	    
//	    AddCredential
	    public void addCredential(String website, String username, String password) throws IOException, GeneralSecurityException {

	        Credential c = new Credential(website, username, password);

	        credentials.add(c);
	        saveCredentials();

	        System.out.println("Credential added successfully!");
	    }
	    
//	    ViewCredential
	    public void viewCredentials() {

	        if (credentials.isEmpty()) {
	            System.out.println("No credentials found!");
	            return;
	        }

	        for (Credential c : credentials) {

	            System.out.println("Website: " + c.getWebsite());

	            System.out.println("Username: " + c.getUsername());

	            System.out.println("------------------------");
	        }
	    }
	    
	    
//	    SearchCredential
	    public void searchCredential(String website) {

	        boolean found = false;

	        for (Credential c : credentials) {

	            if (c.getWebsite().equalsIgnoreCase(website)) {

	                System.out.println("Website: " + c.getWebsite());

	                System.out.println("Username: " + c.getUsername());

	                found = true;
	                break;
	            }
	        }

	        if (!found) {
	            System.out.println("Credential not found!");
	        }
	    }
	    
	    
//	  UpdateCredential 
	    public void updateCredential(String website, String newUsername,
	            String newPassword) throws IOException, GeneralSecurityException {

	        boolean found = false;

	        for (Credential c : credentials) {

	            if (c.getWebsite().equalsIgnoreCase(website)) {

	                c.setUsername(newUsername);
	                c.setPassword(newPassword);
	                saveCredentials();

	                System.out.println("Credential updated successfully!");
	                
	            

	                found = true;
	                break;
	            }
	        }

	        if (!found) {
	            System.out.println("Credential not found!");
	        }
	    }
	    
	    

	 // Delete Credential

	    public void deleteCredential(String website)
	            throws IOException, GeneralSecurityException {

	        boolean found = false;

	        Iterator<Credential> iterator = credentials.iterator();

	        while (iterator.hasNext()) {

	            Credential c = iterator.next();

	            if (c.getWebsite().equalsIgnoreCase(website)) {

	                iterator.remove();

	                saveCredentials();

	                System.out.println("Credential deleted successfully!");

	                found = true;
	                break;
	            }
	        }

	        if (!found) {
	            System.out.println("Credential not found!");
	        }
	    }
	    
//	    serializeCredentials()
	    private byte[] serializeCredentials() throws IOException {

	        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();

	        DataOutputStream dataStream = new DataOutputStream(byteStream);

	        dataStream.writeInt(credentials.size());

	        for (Credential c : credentials) {

	            dataStream.writeUTF(c.getWebsite());
	            dataStream.writeUTF(c.getUsername());
	            dataStream.writeUTF(c.getPassword());
	        }

	        dataStream.flush();

	        return byteStream.toByteArray();
	    }
	    
//	    deserializeCredentials()
	    private void deserializeCredentials(byte[] data) throws IOException {

	        ByteArrayInputStream byteStream = new ByteArrayInputStream(data);

	        DataInputStream dataStream = new DataInputStream(byteStream);

	        int count = dataStream.readInt();

	        if (count < 0 || count > 10000) {
	            throw new IOException("Invalid credential count!");
	        }

	        ArrayList<Credential> loadedCredentials = new ArrayList<>();

	        for (int i = 0; i < count; i++) {

	            String website = dataStream.readUTF();
	            String username = dataStream.readUTF();
	            String password = dataStream.readUTF();

	            Credential credential = new Credential(website, username, password);

	            loadedCredentials.add(credential);
	        }

	        if (byteStream.available() != 0) {
	            throw new IOException("Invalid vault data!");
	        }

	        credentials = loadedCredentials;
	    }
	    
	    
//	    saveCredentials()
    private void saveCredentials()
           throws IOException, GeneralSecurityException {

	        byte[] data = serializeCredentials();

            byte[] encryptedData =
	                EncryptionUtil.encryptVaultData(data, masterPassword);

	        FileHandler.saveToFile(encryptedData);

	        System.out.println("Credentials saved securely!");
	    }
	    
//		loadCredentials()
		private void loadCredentials()
		        throws IOException, GeneralSecurityException {

		    if (!Files.exists(VAULT_FILE)) {
		        System.out.println("No existing vault found. Starting fresh.");
		        return;
		    }

		    byte[] encryptedData = FileHandler.readFromFile();

		    byte[] decryptedData =
		            EncryptionUtil.decryptVaultData(encryptedData, masterPassword);

		    deserializeCredentials(decryptedData);

		    System.out.println("Credentials loaded successfully!");
		}
		
		
//		changeMasterPassword()
public void changeMasterPassword(String newPassword)
        throws IOException, GeneralSecurityException {

    if (newPassword == null || newPassword.isEmpty()) {
        throw new IllegalArgumentException(
                "New master password cannot be empty.");
    }

    if (newPassword.equals(masterPassword)) {
        throw new IllegalArgumentException(
                "New password must be different.");
    }

    Files.createDirectories(VAULT_FILE.getParent());

    try {

        // 1. Serialize existing credentials
        byte[] data = serializeCredentials();

        // 2. Encrypt vault using new password
        byte[] encryptedData =
                EncryptionUtil.encryptVaultData(data, newPassword);

        // 3. Generate new authentication data
        Authentication auth = new Authentication();

        List<String> authData = auth.createAuthData(newPassword);

        // 4. Save temporary files
        FileHandler.saveToFile(encryptedData, TEMP_VAULT);

        auth.writeAuthData(TEMP_AUTH, authData);

        // 5. Verify new encrypted vault
        byte[] verification =
                EncryptionUtil.decryptVaultData(
                        Files.readAllBytes(TEMP_VAULT), newPassword);

        if (!Arrays.equals(data, verification)) {
            throw new IOException("Vault verification failed!");
        }

        // 6. Create backups
        boolean vaultExists = Files.exists(VAULT_FILE);
        boolean authExists = Files.exists(AUTH_FILE);

        if (vaultExists) {
            Files.copy(VAULT_FILE, BACKUP_VAULT,
                    StandardCopyOption.REPLACE_EXISTING);
        }

        if (authExists) {
            Files.copy(AUTH_FILE, BACKUP_AUTH,
                    StandardCopyOption.REPLACE_EXISTING);
        }

        // 7. Replace original files
        try {

            moveFile(TEMP_VAULT, VAULT_FILE);

            moveFile(TEMP_AUTH, AUTH_FILE);

            masterPassword = newPassword;

            System.out.println(
                    "Master password changed successfully!");

        } catch (IOException e) {

            // 8. Rollback if replacement fails
            try {
                if (vaultExists) {
                    Files.copy(BACKUP_VAULT, VAULT_FILE,
                            StandardCopyOption.REPLACE_EXISTING);
                } else {
                    Files.deleteIfExists(VAULT_FILE);
                }

                if (authExists) {
                    Files.copy(BACKUP_AUTH, AUTH_FILE,
                            StandardCopyOption.REPLACE_EXISTING);
                } else {
                    Files.deleteIfExists(AUTH_FILE);
                }

            } catch (IOException rollbackError) {
                e.addSuppressed(rollbackError);
            }

            throw e;
        }

    } finally {

        Files.deleteIfExists(TEMP_VAULT);
        Files.deleteIfExists(TEMP_AUTH);
    }
}


public void restoreBackup(String backupMasterPassword)
        throws IOException, GeneralSecurityException {

    if (!Files.exists(BACKUP_VAULT) ||
            !Files.exists(BACKUP_AUTH)) {

        System.out.println("Backup files not found!");
        return;
    }

    Authentication auth = new Authentication();

    // 1. Verify previous master password
    if (!auth.loginFromFile(backupMasterPassword, BACKUP_AUTH)) {
        System.out.println("Incorrect backup master password!");
        return;
    }

    // 2. Decrypt backup vault
    byte[] encryptedData = Files.readAllBytes(BACKUP_VAULT);

    byte[] decryptedData =
            EncryptionUtil.decryptVaultData(
                    encryptedData, backupMasterPassword);

    // 3. Validate backup data
    ArrayList<Credential> currentCredentials =
            new ArrayList<>(credentials);

    try {
        deserializeCredentials(decryptedData);
    } catch (IOException e) {
        credentials = currentCredentials;
        throw new IOException("Backup vault is corrupted!", e);
    }

    // 4. Restore original files
    try {
        Files.copy(BACKUP_VAULT, VAULT_FILE,
                StandardCopyOption.REPLACE_EXISTING);

        Files.copy(BACKUP_AUTH, AUTH_FILE,
                StandardCopyOption.REPLACE_EXISTING);

        masterPassword = backupMasterPassword;

        System.out.println("Backup restored successfully!");

    } catch (IOException e) {

        credentials = currentCredentials;
        throw e;
    }
}


}
