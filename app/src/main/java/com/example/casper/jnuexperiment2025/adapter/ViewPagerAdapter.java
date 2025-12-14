package com.example.casper.jnuexperiment2025.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.casper.jnuexperiment2025.fragment.BookListFragment;
import com.example.casper.jnuexperiment2025.fragment.GameViewFragment;
import com.example.casper.jnuexperiment2025.fragment.WebViewFragment;
import com.example.casper.jnuexperiment2025.fragment.TencentMapFragment;
import com.example.casper.jnuexperiment2025.fragment.ClockFragment; // 新增导入

public class ViewPagerAdapter extends FragmentStateAdapter {

    private static final int TAB_COUNT = 5; // 从3改为4，添加时钟Tab

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new BookListFragment();
            case 1:
                return new WebViewFragment();
            case 2:
                return new TencentMapFragment();
            case 3: // 新增时钟Tab
                return new ClockFragment();
            case 4:
                return new GameViewFragment();
            default:
                return new BookListFragment();
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}