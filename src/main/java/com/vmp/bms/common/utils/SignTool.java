package com.vmp.bms.common.utils;

import org.bouncycastle.crypto.digests.SM3Digest;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.encoders.Hex;

import java.nio.charset.StandardCharsets;
import java.util.TreeMap;

public class SignTool {
//    public static void main(String[] args) {
//        TreeMap<String, String> data = new TreeMap<>();
//
//        data.put("event", "JOIN_ACTIVITY");
//        data.put("shareCode", "shareCode");
//        data.put("mchUserCode", "mchUserCode");
//
//        String key = "UKosDPgj6ImE0MSKbuXP0gTegYOBoocY2pXAg9XFp4DQ==";  //正式环境秘钥还未给
//
//        String encryptedResult = SM3Encrypt(data, key);
//        System.out.println("Encrypted Result: " + encryptedResult);
//    }
    public static String SM3Encrypt(TreeMap<String, String> data, String key) {
        String src = generateParamsStr(data);
        byte[] srcByte = src.getBytes(StandardCharsets.UTF_8);
        byte[] keyByte = key.getBytes(StandardCharsets.UTF_8);
        KeyParameter keyParameter = new KeyParameter(keyByte);
        SM3Digest sm3 = new SM3Digest();
        HMac hMac = new HMac(sm3);
        hMac.init(keyParameter);
        hMac.update(srcByte, 0, srcByte.length);
        byte[] result = new byte[hMac.getMacSize()];
        hMac.doFinal(result, 0);
        return ByteUtils.toHexString(result);
    }

    private static String generateParamsStr(TreeMap<String, String> data) {
        StringBuilder sb = new StringBuilder();
        for (String key : data.keySet()) {
            String value = data.get(key);
            if (value != null && !value.isEmpty()) {
                sb.append(key).append("=").append(value).append("&");
            }
        }
        if (sb!=null && sb.length()!=0) {
            sb.deleteCharAt(sb.length() - 1);
        }
        System.out.println("待验签字符串: " + sb);
        return sb.toString();
    }

    private static class ByteUtils {
        public static String toHexString(byte[] bytes) {
            return Hex.toHexString(bytes);
        }
    }
}