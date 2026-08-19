package com.lld.fileupload.util;

import java.io.InputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;

public class HashUtil {
    public static String calculateHash(InputStream is) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (DigestInputStream dis = new DigestInputStream(is, md)) {
            byte[] buffer = new byte[8192];
            while (dis.read(buffer) != -1);
            byte[] hashedBytes = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) sb.append(String.format("%02x", b));
            return sb.toString();
        }
    }
}