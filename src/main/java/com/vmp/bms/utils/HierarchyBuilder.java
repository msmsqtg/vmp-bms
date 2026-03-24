package com.vmp.bms.utils;

import com.vmp.bms.modules.report.pojo.ImpAdminDept;

import java.util.*;
import java.util.stream.Collectors;

public class HierarchyBuilder {
    /**
     * 按层级封装机构列表。同一个 pid 的机构放到一个子列表中，层层嵌套。
     *
     * @param organizations 机构列表。
     * @param rootPid       根节点的 pid。通常为 null 或 0。
     * @return 封装后的层级结构，最外层是一个 List，每个元素代表一个层级的子列表。
     */
    public static List<Object> buildOrganizationHierarchy(List<ImpAdminDept> organizations, Long rootPid) {
        Map<Long, List<ImpAdminDept>> childrenMap = organizations.stream()
                .collect(Collectors.groupingBy(ImpAdminDept::getPid));

        return buildHierarchyRecursive(childrenMap, rootPid);
    }

    private static List<Object> buildHierarchyRecursive(Map<Long, List<ImpAdminDept>> childrenMap, Long parentId) {
        List<Object> currentLevel = new ArrayList<>();
        List<ImpAdminDept> children = childrenMap.getOrDefault(parentId, Collections.emptyList());

        for (ImpAdminDept org : children) {
            Map<String, Object> node = new HashMap<>();
            node.put("organization", org);
            List<Object> subLevel = buildHierarchyRecursive(childrenMap, org.getId());
            if (!subLevel.isEmpty()) {
                node.put("children", subLevel);
            }
            currentLevel.add(node);
        }
        return currentLevel;
    }

    /**
     * 按层级封装机构列表，结果为树形结构，每个节点包含机构信息和子节点列表。
     *
     * @param organizations 机构列表。
     * @param rootPid       根节点的 pid。通常为 null 或 0。
     * @return 封装后的树形结构，最外层是一个 List，每个元素代表一个根节点。
     */
    public static List<Map<String, Object>> buildOrganizationTree(List<ImpAdminDept> organizations, Long rootPid) {
        Map<Long, List<ImpAdminDept>> childrenMap = organizations.stream()
                .collect(Collectors.groupingBy(ImpAdminDept::getPid));

        return buildTreeRecursive(childrenMap, rootPid);
    }

    private static List<Map<String, Object>> buildTreeRecursive(Map<Long, List<ImpAdminDept>> childrenMap, Long parentId) {
        List<Map<String, Object>> treeNodes = new ArrayList<>();
        List<ImpAdminDept> children = childrenMap.getOrDefault(parentId, Collections.emptyList());

        for (ImpAdminDept org : children) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", org.getId());
            node.put("name", org.getName());
            List<Map<String, Object>> subNodes = buildTreeRecursive(childrenMap, org.getId());
            if (!subNodes.isEmpty()) {
                node.put("children", subNodes);
            }
            treeNodes.add(node);
        }
        return treeNodes;
    }
}
