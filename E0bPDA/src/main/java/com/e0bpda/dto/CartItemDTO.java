package com.e0bpda.dto;

import com.google.gson.annotations.SerializedName;

public class CartItemDTO {
    // Đối tượng sản phẩm chứa đầy đủ: tên, giá, hình ảnh
    @SerializedName("sanPham")
    private SanPhamDTO sanPham;

    @SerializedName("soLuong")
    private int soLuong;

    // Các hàm Getter/Setter
    public SanPhamDTO getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPhamDTO sanPham) {
        this.sanPham = sanPham;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }
}