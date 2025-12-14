package com.example.casper.jnuexperiment2025.activity;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.casper.jnuexperiment2025.R;
import com.example.casper.jnuexperiment2025.adapter.ViewPagerAdapter;
import com.example.casper.jnuexperiment2025.fragment.WebViewFragment;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class Hello01187Activity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_hello01187);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupViewPagerAndTabs();
    }

    private void setupViewPagerAndTabs() {
        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tab_layout);

        // 设置ViewPager2适配器
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // 连接TabLayout和ViewPager2
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("图书");
                            break;
                        case 1:
                            tab.setText("搜索");
                            break;
                        case 2:
                            tab.setText("地图");
                            break;
                        case 3: // 新增时钟Tab
                            tab.setText("时钟");
                            break;
                        case 4:
                            tab.setText("游戏");
                            break;
                    }
                }
        ).attach();
    }

    @Override
    public void onBackPressed() {
        // 处理WebViewFragment中的返回按钮
        int currentItem = viewPager.getCurrentItem();
        if (currentItem == 1) { // 搜索标签页
            WebViewFragment webViewFragment = (WebViewFragment) getSupportFragmentManager()
                    .findFragmentByTag("f" + viewPager.getCurrentItem());
            if (webViewFragment != null && webViewFragment.canGoBack()) {
                webViewFragment.goBack();
                return;
            }
        }
        super.onBackPressed();
    }
}