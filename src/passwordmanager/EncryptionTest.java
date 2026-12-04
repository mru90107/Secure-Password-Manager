package passwordmanager;

import java.security.SecureRandom;
import java.util.Arrays;

public class EncryptionTest {

    public static void main(String[] args) throws Exception {

        String password = "MySecure@123";

        String message = "My Gmail password is Secret@456";

        byte[] data = message.getBytes("UTF-8");

        byte[] salt = new byte[16];
        byte[] nonce = new byte[12];

        SecureRandom random = new SecureRandom();

        random.nextBytes(salt);
        random.nextBytes(nonce);

        // Encryption
        byte[] encrypted = EncryptionUtil.encrypt(
                data, password, salt, nonce);

        System.out.println("Encrypted Data: "
                + Arrays.toString(encrypted));

        // Decryption
        byte[] decrypted = EncryptionUtil.decrypt(
                encrypted, password, salt, nonce);

        System.out.println("Decrypted Message: "
                + new String(decrypted, "UTF-8"));
    }
    
   }