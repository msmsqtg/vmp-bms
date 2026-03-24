package com.vmp.bms.common.utils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class MyMapUtils {
    public static <K, V> Map<K, V> of(Object... entries) {
        if (entries == null || entries.length == 0) {
            return Collections.unmodifiableMap(new HashMap<>());
        }
        if (entries.length % 2 != 0) {
            throw new IllegalArgumentException("Invalid number of arguments. Must be an even number.");
        }
        Map<K, V> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            K key = (K) entries[i];
            V value = (V) entries[i + 1];
            map.put(key, value);
        }
        return Collections.unmodifiableMap(map);
    }


    // 可以继续根据需要添加更多的of方法重载

//    public static void main(String[] args) {
//        Map<String, Integer> map1 = MyMapUtils.of("key1", 1);
//        System.out.println(map1);
//
//        Map<String, Integer> map2 = MyMapUtils.of("key1", 1, "key2", 2);
//        System.out.println(map2);
//    }
}