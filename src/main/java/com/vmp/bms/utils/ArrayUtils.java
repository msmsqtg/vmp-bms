package com.vmp.bms.utils;

import com.vmp.bms.modules.whitelist.dto.WhitelistDataPropertyDTO;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

public class ArrayUtils {
    public byte[] toByteArray(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[1024]; // You can adjust the buffer size

        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }

        return buffer.toByteArray();
    }
    //    判空处理: 首先检查输入的 list 是否为空或 null，如果是则直接返回。
    //    使用 Stream 和 Collectors.toMap:
    //            list.stream(): 将 List 转换为 Stream 进行处理。
    //            .collect(Collectors.toMap(...)): 将 Stream 的元素收集到一个 Map 中。
    //    WhitelistDataPropertyDTO::getCode: Key Mapper Function - 指定使用 WhitelistDataPropertyDTO 对象的 code 字段作为 Map 的键。
    //    dto -> dto: Value Mapper Function - 指定使用 WhitelistDataPropertyDTO 对象本身作为 Map 的值。
    //            (existing, replacement) -> existing: Merge Function - 当遇到具有相同 code 的重复元素时，这个函数决定保留哪个值。这里我们选择保留 existing (即第一个遇到的具有该 code 的对象)。
    //    java.util.LinkedHashMap::new: Map Supplier - 指定使用 LinkedHashMap 作为 Map 的实现。LinkedHashMap 可以保持元素插入的顺序，因此去重后的 List 会保留原始列表中第一个出现的相同 code 的元素的顺序。如果你不关心顺序，可以使用 HashMap::new。
    //    提取 Map 的值并转换为 List:
    //            .values(): 获取 Map 中所有的值 (即去重后的 WhitelistDataPropertyDTO 对象集合)。
    //            .stream(): 将 Collection 的值转换为 Stream。
    //            .collect(Collectors.toList()): 将 Stream 的元素收集到一个新的 List 中。
    public static List<WhitelistDataPropertyDTO> distinctByCode(List<WhitelistDataPropertyDTO> list) {
        if (list == null || list.isEmpty()) {
            return list;
        }
        return list.stream()
                .collect(Collectors.toMap(
                        WhitelistDataPropertyDTO::getCode,
                        dto -> dto,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ))
                .values()
                .stream()
                .collect(Collectors.toList());
    }

    public static List<WhitelistDataPropertyDTO> findDuplicatesByCode(List<WhitelistDataPropertyDTO> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> seenCodes = new HashSet<>();
        List<WhitelistDataPropertyDTO> duplicates = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            WhitelistDataPropertyDTO dto = list.get(i);
            if (!seenCodes.add(dto.getCode())) {
                duplicates.add(dto);
            }
            int index = i; // The current index
            System.out.println("Index: " + index + ", DTO: " + dto);
        }
        return duplicates;
    }

    /**
     * 求 list1 相对于 list2 的差集 (元素在 list1 中但不在 list2 中，基于 code 字段比较)
     *
     * @param list1 第一个列表
     * @param list2 第二个列表
     * @return 差集列表
     */
    public static List<WhitelistDataPropertyDTO> difference(List<WhitelistDataPropertyDTO> list1, List<WhitelistDataPropertyDTO> list2) {
        if (list1 == null || list1.isEmpty()) {
            return new ArrayList<>();
        }
        if (list2 == null || list2.isEmpty()) {
            return new ArrayList<>(list1); // 如果 list2 为空，则 list1 就是差集
        }

        Set<String> codesInList2 = list2.stream()
                .map(WhitelistDataPropertyDTO::getCode)
                .collect(Collectors.toSet());

        return list1.stream()
                .filter(item1 -> !codesInList2.contains(item1.getCode()))
                .collect(Collectors.toList());
    }

    public static List<WhitelistDataPropertyDTO> filterByStatus(List<WhitelistDataPropertyDTO> list, Integer statusValue) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream()
                .filter(dto -> statusValue != null && statusValue.equals(dto.getStatus()))
                .collect(Collectors.toList());
    }

    public static boolean contains(int target, int[] array) {
        if (array == null || array.length == 0) {
            return false;
        }
        return Arrays.stream(array).anyMatch(element -> element == target);
    }
}
