package com.e0bpda.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data               // Tự động tạo Getter, Setter, toString, equals, hashCode
@NoArgsConstructor  // Tạo Constructor không tham số (Bắt buộc cho Gson/Jackson)
@AllArgsConstructor // Tạo Constructor đầy đủ tham số
public class UserDTO {
    private Long id;
    private String username;
    private String password; // Thường dùng khi gửi từ Client lên Login
    private String fullname;
    private String email;
    private String phone;
    private String avatar;   // Chuỗi Base64 của ảnh đại diện
    //private String role;
    private Long getid(){return id;}
    private void setid(Long id){this.id=id;}
    private String getusername(){return username;}
    private void setusername(String username){this.username=username;}
    public String getfullname(){return fullname;}
    private void setfullname(String fullname){this.fullname=fullname;}
    private String getpassword(){return password;}
    private void setpassword(String password){this.password=password;}
    private String getemail(){return email;}
    private void setemail(String email){this.email=email;}
    private String getphone(){return phone;}
    private void setphone(String phone){this.phone=phone;}
    private String getavatar(){return avatar;}
    private void setavatar(String avatar){this.avatar=avatar;}
}