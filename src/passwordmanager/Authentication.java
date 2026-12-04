package passwordmanager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Authentication {

    private static final Path AUTH_FILE =
            Paths.get("data", "auth.dat");

    private static final int ITERATIONS = 600000;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;

    private final SecureRandom random = new SecureRandom();

//    generateSalt
    private byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }

//    generateHash
    private byte[] generateHash(String password, byte[] salt)
            throws GeneralSecurityException {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                HASH_LENGTH * 8
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } finally {
            spec.clearPassword();
        }
    }

    public boolean isSetup() {
    	
    	
        return Files.exists(AUTH_FILE);
    }

//    setup
    public void setup(String password)
            throws IOException, GeneralSecurityException {

    	validatePassword(password);
    	
        if (isSetup()) {
        	
             throw new IllegalStateException(
              "Master password is already configured."
            );
        }

        Files.createDirectories(AUTH_FILE.getParent());

        byte[] salt = generateSalt();
        byte[] hash = generateHash(password, salt);

        List<String> lines = List.of(
                Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash)
        );

        Files.write(AUTH_FILE, lines);
    }

//    login
    public boolean login(String password)
            throws IOException, GeneralSecurityException {

    	 validatePassword(password);
        if (!isSetup()) {
            return false;
        }

        List<String> lines = Files.readAllLines(AUTH_FILE);

        if (lines.size() != 2) {
            throw new IOException("Invalid authentication file.");
        }

        byte[] salt = Base64.getDecoder().decode(lines.get(0));
        byte[] storedHash = Base64.getDecoder().decode(lines.get(1));

        byte[] enteredHash = generateHash(password, salt);

        return MessageDigest.isEqual(storedHash, enteredHash);
    }
    
    
    private void validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Master password cannot be empty."
            );
        }
    }
    
    public List<String> createAuthData(String password)
            throws GeneralSecurityException {

        validatePassword(password);

        byte[] salt = generateSalt();
        byte[] hash = generateHash(password, salt);

        return List.of(
                Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash)
        );
    }
    
    
    public void writeAuthData(Path target, List<String> lines)
            throws IOException {

        Files.createDirectories(target.getParent());
        Files.write(target, lines);
    }
    
    

public boolean loginFromFile(String password, Path file)
        throws IOException, GeneralSecurityException {

    validatePassword(password);

    if (!Files.exists(file)) {
        return false;
    }

    List<String> lines = Files.readAllLines(file);

    if (lines.size() != 2) {
        throw new IOException("Invalid backup authentication file.");
    }

    byte[] salt = Base64.getDecoder().decode(lines.get(0));

    byte[] storedHash =
            Base64.getDecoder().decode(lines.get(1));

    byte[] enteredHash = generateHash(password, salt);

    return MessageDigest.isEqual(storedHash, enteredHash);
}

}
