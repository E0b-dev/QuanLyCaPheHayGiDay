package com.e0bpda.dto;

import java.math.BigDecimal;

public class SanPhamDTO {
    private int maSanPham;
    private String tenSanPham;
    private BigDecimal gia;
    private int maDanhMuc;
    private boolean trangThai;
    private String hinhAnh; // Lưu tên file ảnh (vd: "ga_ran.jpg")

    // Constructors
    public SanPhamDTO() {}

    // Getters và Setters
    public int getMaSanPham() { return maSanPham; }
    public void setMaSanPham(int maSanPham) { this.maSanPham = maSanPham; }
    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }
    public BigDecimal getGia() { return gia; }
    public void setGia(BigDecimal gia) { this.gia = gia; }
    public int getMaDanhMuc() { return maDanhMuc; }
    public void setMaDanhMuc(int maDanhMuc) { this.maDanhMuc = maDanhMuc; }
    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }
    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }
}
