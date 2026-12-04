package passwordmanager;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import java.security.SecureRandom;
import java.util.Arrays;
import java.security.GeneralSecurityException;

public class EncryptionUtil {
	
	private static final int SALT_LENGTH = 16;

	private static final int NONCE_LENGTH = 12;

	private static final int KEY_LENGTH = 32;

	private static final int ITERATIONS = 600000;

	private static final int TAG_LENGTH = 128;

	private static final SecureRandom random = new SecureRandom();

//	generateSalt
	private static byte[] generateSalt() {

	    byte[] salt = new byte[SALT_LENGTH];

	    random.nextBytes(salt);

	    return salt;
	}
	
//	generateNonce
	private static byte[] generateNonce() {

	    byte[] nonce = new byte[NONCE_LENGTH];

	    random.nextBytes(nonce);

	    return nonce;
	}
	
//	generate key
	private static SecretKey generateKey(String password, byte[] salt)
	        throws GeneralSecurityException {

		if (password == null || password.isEmpty()) {
		    throw new IllegalArgumentException(
		            "Master password cannot be null or empty."
		    );
		}

		if (salt == null || salt.length != SALT_LENGTH) {
		    throw new IllegalArgumentException("Invalid salt.");
		}
		
	    PBEKeySpec spec = new PBEKeySpec(
	            password.toCharArray(),
	            salt,
	            ITERATIONS,
	            KEY_LENGTH * 8
	    );

	    try {

	        SecretKeyFactory factory =
	                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

	        byte[] keyBytes = factory.generateSecret(spec).getEncoded();

	        try {
	            return new SecretKeySpec(keyBytes, "AES");
	        } finally {
	            Arrays.fill(keyBytes, (byte) 0);
	        }

	    } finally {

	        spec.clearPassword();

	    }
	}
	
//	Implement AES-GCM encryption
	public static byte[] encrypt(
	        byte[] data,
	        String password,
	        byte[] salt,
	        byte[] nonce
	) throws GeneralSecurityException {
		
		 if (data == null) {
		        throw new IllegalArgumentException("Data cannot be null.");
		    }

		    if (nonce == null || nonce.length != NONCE_LENGTH) {
		        throw new IllegalArgumentException("Invalid nonce.");
		    }

	    SecretKey key = generateKey(password, salt);

	    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

	    GCMParameterSpec spec =
	            new GCMParameterSpec(TAG_LENGTH, nonce);

	    cipher.init(Cipher.ENCRYPT_MODE, key, spec);

	    return cipher.doFinal(data);
	}
	
	
//	Decription
	public static byte[] decrypt(
	        byte[] encryptedData,
	        String password,
	        byte[] salt,
	        byte[] nonce
	) throws GeneralSecurityException {
		
		 if (encryptedData == null || encryptedData.length < 16) {
		        throw new IllegalArgumentException("Invalid encrypted data.");
		    }

		    if (nonce == null || nonce.length != NONCE_LENGTH) {
		        throw new IllegalArgumentException("Invalid nonce.");
		    }

	    SecretKey key = generateKey(password, salt);

	    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

	    GCMParameterSpec spec =
	            new GCMParameterSpec(TAG_LENGTH, nonce);

	    cipher.init(Cipher.DECRYPT_MODE, key, spec);

	    return cipher.doFinal(encryptedData);
	}
	
	 public static byte[] encryptVaultData(
	            byte[] data,
	            String password
	    ) throws GeneralSecurityException {
		 
		 if (data == null) {
			    throw new IllegalArgumentException("Vault data cannot be null.");
			}

			if (password == null || password.isEmpty()) {
			    throw new IllegalArgumentException("Master password cannot be null or empty.");
			}

	        byte[] salt = generateSalt();

	        byte[] nonce = generateNonce();

	        byte[] encrypted = encrypt(data, password, salt, nonce);

	        byte[] result = new byte[4 + SALT_LENGTH
	                + NONCE_LENGTH + encrypted.length];

	        // Version header
	        result[0] =(byte) 'S';
	        result[1] = (byte) 'P';
	        result[2] = (byte) 'M';
	        result[3] = (byte) '1';

	        // Store salt
	        System.arraycopy(salt, 0, result, 4, SALT_LENGTH);

	        // Store nonce
	        System.arraycopy(nonce, 0, result,
	                4 + SALT_LENGTH, NONCE_LENGTH);

	        // Store encrypted data
	        System.arraycopy(encrypted, 0, result,
	                4 + SALT_LENGTH + NONCE_LENGTH,
	                encrypted.length);

	        return result;
	    }
	 
	 
	    
	    public static byte[] decryptVaultData(
	    		
	            byte[] vaultData,
	            String password
	    ) throws GeneralSecurityException {
	    	
	    	 if (vaultData == null) {
	    	        throw new IllegalArgumentException("Vault data cannot be null.");
	    	    }
	    	 
	    	 if (password == null || password.isEmpty()) {
	    		    throw new IllegalArgumentException(
	    		            "Master password cannot be null or empty."
	    		    );
	    		}

	        if (vaultData.length < 4 + SALT_LENGTH
	                + NONCE_LENGTH + 16) {
	            throw new IllegalArgumentException("Invalid vault file.");
	        }

	        if (vaultData[0] != 'S'
	                || vaultData[1] != 'P'
	                || vaultData[2] != 'M'
	                || vaultData[3] != '1') {
	            throw new IllegalArgumentException("Invalid vault format.");
	        }

	        byte[] salt = Arrays.copyOfRange(
	                vaultData, 4, 4 + SALT_LENGTH);

	        byte[] nonce = Arrays.copyOfRange(
	                vaultData, 4 + SALT_LENGTH,
	                4 + SALT_LENGTH + NONCE_LENGTH);

	        byte[] encrypted = Arrays.copyOfRange(
	                vaultData, 4 + SALT_LENGTH + NONCE_LENGTH,
	                vaultData.length);

	        return decrypt(encrypted, password, salt, nonce);
	    }

}
