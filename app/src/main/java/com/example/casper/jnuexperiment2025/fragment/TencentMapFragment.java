package com.example.casper.jnuexperiment2025.fragment;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.casper.jnuexperiment2025.R;
import com.example.casper.jnuexperiment2025.dataop.DataDownloader;
import com.example.casper.jnuexperiment2025.dataop.Shop;
import com.tencent.tencentmap.mapsdk.maps.CameraUpdate;
import com.tencent.tencentmap.mapsdk.maps.CameraUpdateFactory;
import com.tencent.tencentmap.mapsdk.maps.TencentMap;
import com.tencent.tencentmap.mapsdk.maps.TextureMapView;
import com.tencent.tencentmap.mapsdk.maps.model.BitmapDescriptorFactory;
import com.tencent.tencentmap.mapsdk.maps.model.CameraPosition;
import com.tencent.tencentmap.mapsdk.maps.model.LatLng;
import com.tencent.tencentmap.mapsdk.maps.model.Marker;
import com.tencent.tencentmap.mapsdk.maps.model.MarkerOptions;

import java.util.List;

public class TencentMapFragment extends Fragment {

    private TextureMapView mapView;
    private TencentMap tencentMap;
    private DownloadShopTask downloadTask;

    public TencentMapFragment() {
    }

    public static TencentMapFragment newInstance() {
        return new TencentMapFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_tencent_map, container, false);
        mapView = rootView.findViewById(R.id.map_view_content);
        tencentMap = mapView.getMap();
        tencentMap.getUiSettings().setZoomControlsEnabled(true);

        LatLng centerPoint = new LatLng(22.249942, 113.534341);
        CameraUpdate cameraSigma = CameraUpdateFactory.newCameraPosition(new CameraPosition(
                centerPoint,
                14,
                0f,
                0f));
        tencentMap.moveCamera(cameraSigma);

        addJnuMarker(centerPoint);

        downloadTask = new DownloadShopTask();
        downloadTask.execute();

        return rootView;
    }

    private void addJnuMarker(LatLng position) {
        Bitmap smallIcon = resizeBitmap(R.drawable.jnu_logo, 96, 96);
        MarkerOptions markerOptions = new MarkerOptions(position)
                .title("暨南大学珠海校区")
                .snippet("地址：珠海市香洲区前山路206号");

        if (smallIcon != null) {
            markerOptions.icon(BitmapDescriptorFactory.fromBitmap(smallIcon));
        } else {
            markerOptions.icon(BitmapDescriptorFactory.defaultMarker());
        }

        Marker marker = tencentMap.addMarker(markerOptions);
        marker.setClickable(true);

        tencentMap.setOnMarkerClickListener(marker1 -> {
            if (isAdded() && getActivity() != null) {
                Toast.makeText(getActivity(), marker1.getTitle(), Toast.LENGTH_SHORT).show();
            }
            return true;
        });
    }

    private void addShopMarkers(List<Shop> shops) {
        // 关键修复：检查Fragment状态
        if (!isAdded() || getActivity() == null || getActivity().isFinishing()) {
            return;
        }

        if (shops == null || shops.isEmpty()) {
            Toast.makeText(getActivity(), "没有找到商店数据", Toast.LENGTH_SHORT).show();
            return;
        }

        for (Shop shop : shops) {
            LatLng shopLocation = new LatLng(shop.getLatitude(), shop.getLongitude());
            MarkerOptions markerOptions = new MarkerOptions(shopLocation)
                    .title(shop.getName())
                    .snippet(shop.getMemo())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));
            tencentMap.addMarker(markerOptions);
        }

        Toast.makeText(getActivity(), "已加载 " + shops.size() + " 个商店位置", Toast.LENGTH_SHORT).show();
    }

    private Bitmap resizeBitmap(int resourceId, int width, int height) {
        Bitmap originalBitmap = BitmapFactory.decodeResource(getResources(), resourceId);
        if (originalBitmap == null) {
            return null;
        }
        Bitmap scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, false);
        originalBitmap.recycle();
        return scaledBitmap;
    }

    private class DownloadShopTask extends AsyncTask<Void, Void, List<Shop>> {
        @Override
        protected List<Shop> doInBackground(Void... voids) {
            return DataDownloader.parseShopListWithJSONObject();
        }

        @Override
        protected void onPostExecute(List<Shop> shops) {
            // 关键修复：检查Fragment状态后再更新UI
            if (isAdded() && getActivity() != null && !getActivity().isFinishing()) {
                addShopMarkers(shops);
            }
        }
    }

    @Override
    public void onDestroyView() {
        // 取消后台任务，防止内存泄漏
        if (downloadTask != null && !downloadTask.isCancelled()) {
            downloadTask.cancel(true);
        }
        super.onDestroyView();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mapView != null) {
            mapView.onDestroy();
        }
    }
}