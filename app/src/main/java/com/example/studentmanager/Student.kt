package com.example.studentmanager

// Lớp này định nghĩa 1 sinh viên có những thông tin gì
data class Student(
    val id: String = java.util.UUID.randomUUID().toString(), // Mã số tự động
    val hoTen: String,      // Họ tên
    val mssv: String,       // Mã số sinh viên
    val lop: String,        // Lớp
    val ngaySinh: String,   // Ngày sinh
    val gioiTinh: String    // Giới tính: Nam/Nữ
)