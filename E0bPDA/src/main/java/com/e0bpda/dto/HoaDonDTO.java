package com.e0bpda.dto;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class HoaDonDTO {
    private Integer id;
    private int banId;
    private String maHoaDon; // Nếu bạn có mã này trong DB
    private Double tongTien;
    private String tenBan;
    private LocalDateTime ngayTao;// Lấy thông qua JOIN từ bảng BanAn
    // Getters và Setters
}