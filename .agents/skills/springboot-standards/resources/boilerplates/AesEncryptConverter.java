package com.company.project.common.converter;

import com.company.project.util.AESUtil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;

/**
 * Standard JPA AttributeConverter for transparently encrypting sensitive Entity columns
 * before persisting to the database, and automatically decrypting when read by Hibernate.
 *
 * Uses AES-256 with random IV per encryption for maximum security against frequency analysis.
 */
@Converter
public class AesEncryptConverter implements AttributeConverter<String, String> {

    private static final Logger logger = LoggerFactory.getLogger(AesEncryptConverter.class);
    private static final String SYSTEM_SECRET = "EnterpriseSecretMasterKey2026!#$";
    private static final String SYSTEM_SALT = "EnterpriseSystemSaltKey2026";

    private final SecretKey secretKey;

    public AesEncryptConverter() {
        try {
            this.secretKey = AESUtil.getKeyFromPassword(SYSTEM_SECRET, SYSTEM_SALT);
        } catch (Exception e) {
            logger.error("Failed to initialize AES SecretKey for JPA converter: ", e);
            throw new IllegalStateException("AES Converter initialization error", e);
        }
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null || attribute.trim().isEmpty()) {
            return attribute;
        }
        try {
            return AESUtil.encryptStringWithIv(attribute, secretKey);
        } catch (Exception e) {
            logger.error("Encryption error for attribute: ", e);
            throw new RuntimeException("Data encryption failed", e);
        }
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return dbData;
        }
        try {
            return AESUtil.decryptStringWithIv(dbData, secretKey);
        } catch (Exception e) {
            logger.error("Decryption error for database column: ", e);
            throw new RuntimeException("Data decryption failed", e);
        }
    }
}
