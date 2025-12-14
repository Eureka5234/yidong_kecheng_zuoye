package com.example.casper.jnuexperiment2025;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

// 测试数据读写（需要Android环境）
@RunWith(AndroidJUnit4.class)
public class ShopStorageTest {

    private SharedPreferences testPrefs;
    private static final String TEST_KEY = "test_shops";

    @Before
    public void setUp() {
        // 获取应用上下文，使用独立的测试Prefs文件
        Context context = ApplicationProvider.getApplicationContext();
        testPrefs = context.getSharedPreferences("TestPrefs", Context.MODE_PRIVATE);
        testPrefs.edit().clear().apply(); // 每次测试前清空数据
    }

    // 模拟“修改一本书”的操作：先保存，再修改，最后验证
    @Test
    public void testSaveAndUpdateShopData() {
        // 步骤1: 保存初始数据 ("添加一本书")
        String originalData = "{\"name\":\"原始店名\", \"memo\":\"原始备注\"}";
        testPrefs.edit().putString(TEST_KEY, originalData).apply();

        // 验证保存成功
        String loadedOriginal = testPrefs.getString(TEST_KEY, "");
        assertEquals(originalData, loadedOriginal);

        // 步骤2: 修改数据 ("修改一本书")
        String updatedData = "{\"name\":\"修改后的店名\", \"memo\":\"修改后的备注\"}";
        testPrefs.edit().putString(TEST_KEY, updatedData).apply();

        // 步骤3: 验证修改成功
        String loadedUpdated = testPrefs.getString(TEST_KEY, "");
        assertEquals(updatedData, loadedUpdated);
        assertNotEquals(originalData, loadedUpdated); // 确认数据已改变
    }

    // 测试清除数据
    @Test
    public void testClearData() {
        testPrefs.edit().putString(TEST_KEY, "一些数据").apply();
        testPrefs.edit().remove(TEST_KEY).apply(); // 模拟删除操作
        assertNull(testPrefs.getString(TEST_KEY, null));
    }
}