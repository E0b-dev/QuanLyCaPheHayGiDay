package com.e0bpda.dto;


public class DanhMucDTO {
    private int maDanhMuc;
    private String tenDanhMuc;
    private String iconPath;

    // Constructors
    public DanhMucDTO() {}

    // Getters và Setters
    public int getMaDanhMuc() { return maDanhMuc; }
    public void setMaDanhMuc(int maDanhMuc) { this.maDanhMuc = maDanhMuc; }
    public String getTenDanhMuc() { return tenDanhMuc; }
    public void setTenDanhMuc(String tenDanhMuc) { this.tenDanhMuc = tenDanhMuc; }
    public String getIconPath() { return iconPath; }
    public void setIconPath(String iconPath) { this.iconPath = iconPath; }

    @Override
    public String toString() { return tenDanhMuc; }
}