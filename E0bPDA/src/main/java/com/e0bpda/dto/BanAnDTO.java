package com.e0bpda.dto;


import com.google.gson.annotations.SerializedName;


public class BanAnDTO {
    private int id;
    @SerializedName("ten_ban")
    private String tenBan;    // Khớp với JSON "tenBan"
    private int khuVucId;
    @SerializedName("trang_thai")// Khớp với JSON "khuVucId"
    private int trang_thai;
    @SerializedName("tongTien")
    private double tongTien;

    private Integer hoaDonId; // Hoặc currentHoaDonId tùy bạn đặt tên


    // Getters và Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTenBan() { return tenBan; }
    public void setTenBan(String tenBan) { this.tenBan = tenBan; }
    public int getTrangThai() { return trang_thai; }
    public void setTrangThai(int trangThai) { this.trang_thai = trangThai; }
    public double getTongTien() { return tongTien; }
    public void setTongTien(long tongTien) { this.tongTien = tongTien; }
    public Integer getHoaDonId() {
        return hoaDonId;
    }

    public void setHoaDonId(Integer hoaDonId) {
        this.hoaDonId = hoaDonId;
    }
}