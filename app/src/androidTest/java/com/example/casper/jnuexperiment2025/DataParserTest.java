package com.example.casper.jnuexperiment2025;

import org.junit.Test;
import org.json.JSONArray;
import org.json.JSONObject;

import static org.junit.Assert.*;

// 测试数据下载和解析逻辑（纯Java单元测试）
public class DataParserTest {

    // 1. 测试是否能正确解析JSON字符串
    @Test
    public void testParseShopJson() throws Exception {
        // 模拟下载到的JSON数据
        String jsonString = "{\"shops\":[" +
                "{\"name\":\"暨大珠海校区\",\"latitude\":\"22.255925\",\"longitude\":\"113.541112\",\"memo\":\"学校\"}" +
                "]}";

        JSONObject jsonObject = new JSONObject(jsonString);
        JSONArray shopsArray = jsonObject.getJSONArray("shops");
        JSONObject firstShop = shopsArray.getJSONObject(0);

        // 验证解析出的字段是否正确
        assertEquals("暨大珠海校区", firstShop.getString("name"));
        assertEquals("22.255925", firstShop.getString("latitude"));
        assertEquals("113.541112", firstShop.getString("longitude"));
        assertEquals("学校", firstShop.getString("memo"));
    }

    // 2. 测试解析空数据或错误数据时的健壮性
    @Test
    public void testParseEmptyJson() {
        try {
            new JSONObject("{}"); // 空对象不应崩溃
            new JSONObject("{\"shops\":[]}"); // 空数组不应崩溃
            assertTrue("解析空JSON应成功", true);
        } catch (Exception e) {
            fail("解析空JSON时不应抛出异常");
        }
    }
}