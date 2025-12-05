package io.openmessaging.hub.encryption;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Base64;

/**
 * Message Encryption Service for encrypting and decrypting messages using AES-256-GCM.
 * Provides secure message exchange between logistics terminals and the message hub.
 */
@Service
public class MessageEncryptionService {
    private static final Logger logger = LoggerFactory.getLogger(MessageEncryptionService.class);
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int KEY_SIZE = 256;
    private static final int IV_SIZE = 12;
    private static final int TAG_SIZE = 16;

    private final SecretKey secretKey;

    static {
        // Add Bouncy Castle provider for additional security algorithms
        Security.addProvider(new BouncyCastleProvider());
    }

    @Value("${encryption.secret.key}")
    private String encryptionKey;

    public MessageEncryptionService() {
        try {
            if (encryptionKey == null || encryptionKey.isEmpty()) {
                // Generate a new key if not provided
                KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
                keyGenerator.init(KEY_SIZE);
                secretKey = keyGenerator.generateKey();
                logger.warn("Generated new encryption key. For production, please set encryption.secret.key property.");
            } else {
                // Use provided key
                byte[] keyBytes = Base64.getDecoder().decode(encryptionKey);
                secretKey = new SecretKeySpec(keyBytes, "AES");
                logger.info("Loaded encryption key from configuration");
            }
        } catch (Exception e) {
            logger.error("Failed to initialize encryption service", e);
            throw new RuntimeException("Encryption service initialization failed", e);
        }
    }

    /**
     * Encrypts a message using AES-256-GCM.
     * @param plaintext the message to encrypt
     * @return the encrypted message as a Base64 encoded string
     * @throws Exception if encryption fails
     */
    public String encrypt(String plaintext) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        
        // Generate IV
        byte[] iv = new byte[IV_SIZE];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
        byte[] encryptedBytes = cipher.doFinal(plaintext.getBytes("UTF-8"));

        // Combine IV and encrypted data
        byte[] result = new byte[IV_SIZE + encryptedBytes.length];
        System.arraycopy(iv, 0, result, 0, IV_SIZE);
        System.arraycopy(encryptedBytes, 0, result, IV_SIZE, encryptedBytes.length);

        return Base64.getEncoder().encodeToString(result);
    }

    /**
     * Decrypts a message using AES-256-GCM.
     * @param ciphertext the encrypted message as a Base64 encoded string
     * @return the decrypted message
     * @throws Exception if decryption fails
     */
    public String decrypt(String ciphertext) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        
        byte[] decoded = Base64.getDecoder().decode(ciphertext);
        
        // Extract IV and encrypted data
        byte[] iv = new byte[IV_SIZE];
        System.arraycopy(decoded, 0, iv, 0, IV_SIZE);
        byte[] encryptedBytes = new byte[decoded.length - IV_SIZE];
        System.arraycopy(decoded, IV_SIZE, encryptedBytes, 0, encryptedBytes.length);

        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        return new String(decryptedBytes, "UTF-8");
    }

    /**
     * Generates a new encryption key and returns it as a Base64 encoded string.
     * @return the generated key
     * @throws Exception if key generation fails
     */
    public String generateNewKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(KEY_SIZE);
        SecretKey newKey = keyGenerator.generateKey();
        return Base64.getEncoder().encodeToString(newKey.getEncoded());
    }
}