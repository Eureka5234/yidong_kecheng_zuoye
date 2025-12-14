package com.example.casper.jnuexperiment2025.dataop;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class DataDownloader {

    // 修改为静态方法，以便直接调用
    public static String getJsonContent() {
        String urlString = "https://file.notion.so/f/f/3500cdb4-2af2-4803-b797-b49933980410/8332c677-d2bd-461f-97da-5a84839038f4/shop.json?table=block&id=143148a1-26c1-8090-acdf-d425c3687691&spaceId=3500cdb4-2af2-4803-b797-b49933980410&expirationTimestamp=1765699200000&signature=__lmpzfG1Fujc_-3Iw2H_GmIapiQqrosdewX_fSgwDY&downloadName=shop.json";
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));
            StringBuilder content = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                content.append(line);
            }

            reader.close();
            connection.disconnect();
            return content.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static List<Shop> parseShopListWithJSONObject() {
        // 直接调用静态方法
        String jsonContent = getJsonContent();
        List<Shop> shopList = new ArrayList<>();

        // 如果下载失败，返回空列表
        if (jsonContent == null || jsonContent.isEmpty()) {
            return shopList;
        }

        try {
            JSONObject jsonObject = new JSONObject(jsonContent);
            JSONArray shopsArray = jsonObject.getJSONArray("shops");

            for (int i = 0; i < shopsArray.length(); i++) {
                JSONObject shopObject = shopsArray.getJSONObject(i);

                Shop shop = new Shop();
                shop.setName(shopObject.getString("name"));
                shop.setLatitude(Double.parseDouble(shopObject.getString("latitude")));
                shop.setLongitude(Double.parseDouble(shopObject.getString("longitude")));
                shop.setMemo(shopObject.getString("memo"));

                shopList.add(shop);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return shopList;
    }
}