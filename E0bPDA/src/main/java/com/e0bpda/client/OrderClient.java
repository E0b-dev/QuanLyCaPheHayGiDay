package com.e0bpda.client;

import com.e0bpda.LocalDateTimeAdapter;
import com.e0bpda.dto.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderClient {
    private final HttpClient httpClient;
    private Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();
    // URL trỏ tới Server Spring Boot đang chạy
   // private final String BASE_URL = "https://chasmal-lindsey-mediately.ngrok-free.dev/api/pda/auth";
    //private final String BAN_URL = "https://chasmal-lindsey-mediately.ngrok-free.dev/api/ban";
    //private final String MENU_URL = "https://chasmal-lindsey-mediately.ngrok-free.dev/api/danhmuc";
    //private final String PRODUCT_URL = "https://chasmal-lindsey-mediately.ngrok-free.dev/api/sanpham";
    //private final String ORDER_URL = "https://chasmal-lindsey-mediately.ngrok-free.dev/api/orders";
    private final String BASE_URL = "http://localhost:8080/api/pda/auth";
    private final String BAN_URL = "http://localhost:8080/api/ban";
    private final String MENU_URL = "http://localhost:8080/api/danhmuc";
    private final String PRODUCT_URL = "http://localhost:8080/api/sanpham";
    private final String ORDER_URL = "http://localhost:8080/api/orders";

    public OrderClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

    }

    public UserDTO login(String username, String password) {
        try {
            // Tạo request body theo định dạng JSON
            String jsonBody = String.format("{\"username\":\"%s\", \"password\":\"%s\"}", username, password);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/login"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                // Parse kết quả trả về từ Server thành Object UserDTO
                return gson.fromJson(response.body(), UserDTO.class);
            } else {
                System.out.println("Đăng nhập thất bại. Mã lỗi: " + response.statusCode());
                return null;
            }
        } catch (Exception e) {
            System.err.println("Lỗi kết nối Server: " + e.getMessage());
            return null;
        }
    }
    public List<DanhMucDTO> getAllCategories() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(MENU_URL))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Type listType = new TypeToken<ArrayList<DanhMucDTO>>(){}.getType();
                return gson.fromJson(response.body(), listType);
            }
        } catch (Exception e) {
            System.err.println("Lỗi lấy danh mục: " + e.getMessage());
        }
        return null;
    }

    // 2. Hàm lấy Sản Phẩm theo mã danh mục
    public List<SanPhamDTO> getProductsByCategory(int maDM) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(PRODUCT_URL + "/filter/" + maDM))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Type listType = new TypeToken<ArrayList<SanPhamDTO>>(){}.getType();
                return gson.fromJson(response.body(), listType);
            }
        } catch (Exception e) {
            System.err.println("Lỗi lấy sản phẩm: " + e.getMessage());
        }
        return null;
    }
    public List<KhuVucDTO> getAllKhuVuc() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/khuvuc"))
                    .GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return gson.fromJson(response.body(), new TypeToken<List<KhuVucDTO>>(){}.getType());
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
    public boolean updateTableStatus(int tableId, int status) {
        try {
            // API: PUT http://localhost:8080/api/ban/{id}/status?status=1
            String url = String.format("http://localhost:8080/api/ban/%d/status?status=%d", tableId, status);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .PUT(HttpRequest.BodyPublishers.noBody()) // Gửi PUT request
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<BanAnDTO> getTablesByKhuVuc(int khuVucId) {
        try {
            // URL khớp với Backend: /api/ban/khuvuc/{id}
            String url = BAN_URL + "/khuvuc/" + khuVucId;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                // Sử dụng TypeToken để parse List từ JSON
                Type listType = new TypeToken<ArrayList<BanAnDTO>>(){}.getType();
                return gson.fromJson(response.body(), listType);
            } else {
                System.err.println("Lỗi Server: " + response.statusCode());
            }
        } catch (Exception e) {
            System.err.println("Lỗi kết nối API: " + e.getMessage());
            e.printStackTrace();
        }
        return new ArrayList<>(); // Trả về list rỗng nếu lỗi để tránh NullPointerException ở UI
    }
    public boolean sendOrderToServer(OrderRequest requestData) {
        try {
            // 1. Chuyển Object sang chuỗi JSON
            String jsonBody = gson.toJson(requestData);

            // 2. Tạo Request POST
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(ORDER_URL + "/send-order"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            // 3. Gửi và nhận phản hồi
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<CartItemDTO> getActiveDetails(int tableId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ORDER_URL + "/active-detail/" + tableId))
                    .GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return gson.fromJson(response.body(), new TypeToken<List<CartItemDTO>>(){}.getType());
            }
        } catch (Exception e) { e.printStackTrace(); }
        return new ArrayList<>();
    }

    public List<HoaDonDTO> getActiveInvoices() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/hoadon"))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return gson.fromJson(response.body(), new TypeToken<List<HoaDonDTO>>(){}.getType());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public boolean cancelOrder(int hoaDonId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ORDER_URL + "/cancel/" + hoaDonId))
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // DEBUG: Xem Server trả về gì
            System.out.println("Status Code: " + response.statusCode());
            System.out.println("Response Body: " + response.body());

            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false; // Hàm catch này bị gọi nếu mất kết nối hoặc sai URL
        }
    }
    public boolean splitOrMergeOrder(SplitOrMergeRequest request) {
        try {
            // Sử dụng thư viện Gson hoặc Jackson để chuyển object thành JSON
            String jsonBody = new com.google.gson.Gson().toJson(request);

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(ORDER_URL + "/process-split"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    // Trong OrderClient.java
    public BanAnDTO getTableInfo(int tableId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BAN_URL + "/" + tableId))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return new com.google.gson.Gson().fromJson(response.body(), BanAnDTO.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public boolean checkoutOrder(int hoaDonId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ORDER_URL + "/checkout/" + hoaDonId))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public DashboardStatsDTO getDashboardStats() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/dashboard/stats/today"))
                    .GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return gson.fromJson(response.body(), DashboardStatsDTO.class);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

}

