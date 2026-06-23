package com.cloud.cloudstorage.service;

import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

@Service
public class EncryptionService {

    private static final String KEY =
            "CloudStore12345!";

    public byte[] encrypt(byte[] data)
            throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(
                KEY.getBytes(), "AES"
        );
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        return cipher.doFinal(data);
    }

    public byte[] decrypt(byte[] data)
            throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(
                KEY.getBytes(), "AES"
        );
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, keySpec);
        return cipher.doFinal(data);
    }
}