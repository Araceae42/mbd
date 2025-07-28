package top.ssyo.mbd.server.component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

/**
 * 用于加密 ID
 *
 * <p>比如用户ID和订单ID 必须使用 ECB，不然输出的结果不一样会让前端不好判断
 */
@Component
public class IdEncryptor {

  private static final Logger LOGGER = LoggerFactory.getLogger(IdEncryptor.class);

  private static final String ALGORITHM = "AES";
  private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";

  @Value("${id.encryption.key}")
  private String encryptionKey;

  @PostConstruct
  public void validateKeyLength() {
    int length = encryptionKey.getBytes(StandardCharsets.UTF_8).length;
    if (length != 16 && length != 24 && length != 32) {
      throw new IllegalArgumentException("encryptionKey 必须为 16、24 或 32 字节");
    }
  }

  private Cipher initCipher(int mode) throws Exception {
    SecretKeySpec secretKey =
        new SecretKeySpec(encryptionKey.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    Cipher cipher = Cipher.getInstance(TRANSFORMATION);
    cipher.init(mode, secretKey);
    return cipher;
  }

  public String encrypt(String plainText) {
    if (plainText == null) return null;
    try {
      Cipher cipher = initCipher(Cipher.ENCRYPT_MODE);
      byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(encrypted);
    } catch (Exception e) {
      LOGGER.error("加密失败: {}", plainText, e);
      return null;
    }
  }

  public String decrypt(String encryptedText) {
    if (encryptedText == null || encryptedText.isEmpty()) {
      throw new IllegalArgumentException("密文不能为空");
    }
    try {
      Cipher cipher = initCipher(Cipher.DECRYPT_MODE);
      byte[] decoded = Base64.getUrlDecoder().decode(encryptedText);
      byte[] decrypted = cipher.doFinal(decoded);
      return new String(decrypted, StandardCharsets.UTF_8);
    } catch (Exception e) {
      LOGGER.error("解密失败: {}", encryptedText, e);
      throw new IllegalArgumentException("密文格式错误或 key 无效");
    }
  }

  // === 支持 Integer ===
  public String encryptInteger(Integer id) {
    return id == null ? null : encrypt(String.valueOf(id));
  }

  public Integer decryptInteger(String encrypted) {
    return encrypted == null ? null : Integer.valueOf(decrypt(encrypted));
  }

  // === 支持 Long ===
  public String encryptLong(Long id) {
    return id == null ? null : encrypt(String.valueOf(id));
  }

  public Long decryptLong(String encrypted) {
    return encrypted == null ? null : Long.valueOf(decrypt(encrypted));
  }

  // === 支持 UUID ===
  public String encryptUUID(UUID uuid) {
    return uuid == null ? null : encrypt(uuid.toString());
  }

  public UUID decryptUUID(String encrypted) {
    return encrypted == null ? null : UUID.fromString(decrypt(encrypted));
  }
}
