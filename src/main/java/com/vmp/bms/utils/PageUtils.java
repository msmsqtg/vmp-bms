package com.vmp.bms.utils;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import java.util.List;
import java.util.function.Supplier;

/**
 * 分页工具类
 */
public class PageUtils {

    /**
     * 启动分页并处理结果。
     *
     * @param <T>         分页数据的类型
     * @param pageNum     页码
     * @param pageSize    每页大小
     * @param dataLoader  一个 Supplier 函数，用于加载数据。它应该返回一个 List<T>。
     * @return 包含分页信息的 JSONObject
     */
    public static <T> JSONObject getPageResult(int pageNum, int pageSize, Supplier<List<T>> dataLoader) {
        // 启动 PageHelper 分页
        PageHelper.startPage(pageNum, pageSize);

        // 调用数据加载器获取数据
        List<T> dataList = dataLoader.get();

        // 使用 PageInfo 封装结果
        PageInfo<T> pageInfo = new PageInfo<>(dataList);

        // 构造返回的 JSON 对象
        JSONObject result = new JSONObject();
        result.put("pages", pageInfo.getPages());
        result.put("total", pageInfo.getTotal());
        result.put("pageSize", pageInfo.getPageSize());
        result.put("pageNum", pageInfo.getPageNum());
        result.put("data", JsonUtils.listToJsonArray(pageInfo.getList()));

        return result;
    }

    /**
     * 启动分页并处理结果。
     *
     * @param <T>         分页数据的类型
     * @param pageNum     页码
     * @param pageSize    每页大小
     * @return 包含分页信息的 JSONObject
     */
    public static <T> JSONObject getPageResult(int pageNum, int pageSize, List<T> dataList) {
        // 启动 PageHelper 分页
        PageHelper.startPage(pageNum, pageSize);

        // 使用 PageInfo 封装结果
        PageInfo<T> pageInfo = new PageInfo<>(dataList);

        // 构造返回的 JSON 对象
        JSONObject result = new JSONObject();
        result.put("pages", pageInfo.getPages());
        result.put("total", pageInfo.getTotal());
        result.put("pageSize", pageInfo.getPageSize());
        result.put("pageNum", pageInfo.getPageNum());
        result.put("data", JsonUtils.listToJsonArray(pageInfo.getList()));

        return result;
    }
}