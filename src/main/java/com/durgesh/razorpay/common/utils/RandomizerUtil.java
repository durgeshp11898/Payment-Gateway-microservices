package com.durgesh.razorpay.common.utils;

import java.security.SecureRandom;
import java.util.Base64;

public class RandomizerUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom(); //Thread-Safe

    public static String randomBase64(int length){
        byte[] buffer = new byte[length];
        SECURE_RANDOM.nextBytes(buffer);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer); // use url encoder dosent include chars output is safe for URL.

    }
}
