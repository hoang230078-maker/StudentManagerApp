package com.example.studentmanager

// Lớp sinh viên - bây giờ có thêm điểm và điểm danh
data class Student(
    val id: String = java.util.UUID.randomUUID().toString(),
    val hoTen: String,
    val mssv: String,
    val lop: String,
    val ngaySinh: String,
    val gioiTinh: String,

    // THÊM MỚI: Điểm các môn học
    val diem: MutableMap<String, Float> = mutableMapOf(
        "Toán" to 0f,
        "Lý" to 0f,
        "Hóa" to 0f,
        "Văn" to 0f,
        "Anh" to 0f
    ),

    // THÊM MỚI: Lịch sử điểm danh (ngày -> có mặt hay không)
    val diemDanh: MutableMap<String, Boolean> = mutableMapOf()
) {
    // Tính điểm trung bình
    fun diemTrungBinh(): Float {
        val diemList = diem.values.filter { it > 0 }
        return if (diemList.isEmpty()) 0f
        else diemList.average().toFloat()
    }

    // Đếm số buổi có mặt
    fun soBuoiCoMat(): Int {
        return diemDanh.values.count { it == true }
    }

    // Đếm số buổi vắng
    fun soBuoiVang(): Int {
        return diemDanh.values.count { it == false }
    }

    // Tính % điểm danh
    fun tyLeDiemDanh(): Float {
        if (diemDanh.isEmpty()) return 0f
        return (soBuoiCoMat().toFloat() / diemDanh.size) * 100
    }
}

// Lớp dữ liệu để lưu trữ toàn bộ
data class AppData(
    val students: List<Student> = emptyList()
)