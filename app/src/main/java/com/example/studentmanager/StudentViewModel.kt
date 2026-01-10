package com.example.studentmanager

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class StudentViewModel : ViewModel() {

    // Danh sách sinh viên
    private val _students = mutableStateListOf<Student>()
    val students: List<Student> = _students

    // Lớp đang chọn để lọc (null = tất cả)
    var lopDangChon by mutableStateOf<String?>(null)

    init {
        // Tạo dữ liệu mẫu
        taoSinhVienMau()
    }

    private fun taoSinhVienMau() {
        _students.addAll(
            listOf(
                Student(
                    hoTen = "Nguyễn Văn A",
                    mssv = "SV001",
                    lop = "CNTT1",
                    ngaySinh = "01/01/2003",
                    gioiTinh = "Nam",
                    diem = mutableMapOf(
                        "Toán" to 8.5f,
                        "Lý" to 7.0f,
                        "Hóa" to 6.5f,
                        "Văn" to 8.0f,
                        "Anh" to 9.0f
                    ),
                    diemDanh = mutableMapOf(
                        "01/01/2025" to true,
                        "02/01/2025" to true,
                        "03/01/2025" to false
                    )
                ),
                Student(
                    hoTen = "Trần Thị B",
                    mssv = "SV002",
                    lop = "CNTT2",
                    ngaySinh = "15/03/2003",
                    gioiTinh = "Nữ",
                    diem = mutableMapOf(
                        "Toán" to 9.0f,
                        "Lý" to 8.5f,
                        "Hóa" to 8.0f,
                        "Văn" to 7.5f,
                        "Anh" to 8.0f
                    ),
                    diemDanh = mutableMapOf(
                        "01/01/2025" to true,
                        "02/01/2025" to true,
                        "03/01/2025" to true
                    )
                ),
                Student(
                    hoTen = "Lê Văn C",
                    mssv = "SV003",
                    lop = "CNTT1",
                    ngaySinh = "20/05/2002",
                    gioiTinh = "Nam",
                    diem = mutableMapOf(
                        "Toán" to 7.0f,
                        "Lý" to 6.5f,
                        "Hóa" to 7.5f,
                        "Văn" to 8.5f,
                        "Anh" to 7.0f
                    ),
                    diemDanh = mutableMapOf(
                        "01/01/2025" to false,
                        "02/01/2025" to true,
                        "03/01/2025" to true
                    )
                ),
                Student(
                    hoTen = "Phạm Thị D",
                    mssv = "SV004",
                    lop = "CNTT2",
                    ngaySinh = "10/08/2003",
                    gioiTinh = "Nữ",
                    diem = mutableMapOf(
                        "Toán" to 8.0f,
                        "Lý" to 7.5f,
                        "Hóa" to 8.5f,
                        "Văn" to 9.0f,
                        "Anh" to 8.5f
                    )
                )
            )
        )
    }

    // ===== CHỨC NĂNG CƠ BẢN =====

    fun themSinhVien(student: Student) {
        _students.add(student)
    }

    fun suaSinhVien(student: Student) {
        val index = _students.indexOfFirst { it.id == student.id }
        if (index != -1) {
            _students[index] = student
        }
    }

    fun xoaSinhVien(student: Student) {
        _students.remove(student)
    }

    fun timKiem(tuKhoa: String): List<Student> {
        if (tuKhoa.isBlank()) return danhSachTheoLop()
        return danhSachTheoLop().filter {
            it.hoTen.contains(tuKhoa, ignoreCase = true) ||
                    it.mssv.contains(tuKhoa, ignoreCase = true)
        }
    }

    fun sapXepAZ() {
        _students.sortBy { it.hoTen }
    }

    fun sapXepZA() {
        _students.sortByDescending { it.hoTen }
    }

    // ===== PHÂN LOẠI THEO LỚP =====

    // Lấy danh sách tất cả lớp (không trùng)
    fun danhSachLop(): List<String> {
        return students.map { it.lop }.distinct().sorted()
    }

    // Lọc sinh viên theo lớp đang chọn
    fun danhSachTheoLop(): List<Student> {
        return if (lopDangChon == null) {
            students
        } else {
            students.filter { it.lop == lopDangChon }
        }
    }

    // ===== THỐNG KÊ =====

    // Đếm số sinh viên theo lớp
    fun thongKeLop(): Map<String, Int> {
        return students.groupBy { it.lop }
            .mapValues { it.value.size }
    }

    // Đếm số sinh viên theo giới tính
    fun thongKeGioiTinh(): Map<String, Int> {
        return students.groupBy { it.gioiTinh }
            .mapValues { it.value.size }
    }

    // Tổng số sinh viên
    fun tongSoSinhVien(): Int = students.size

    // Điểm trung bình của lớp
    fun diemTrungBinhLop(lop: String): Float {
        val sinhVienLop = students.filter { it.lop == lop }
        if (sinhVienLop.isEmpty()) return 0f
        return sinhVienLop.map { it.diemTrungBinh() }.average().toFloat()
    }

    // ===== QUẢN LÝ ĐIỂM =====

    fun capNhatDiem(studentId: String, mon: String, diem: Float) {
        val index = _students.indexOfFirst { it.id == studentId }
        if (index != -1) {
            _students[index].diem[mon] = diem
            // Trigger UI update
            _students[index] = _students[index].copy()
        }
    }

    // ===== ĐIỂM DANH =====

    fun diemDanh(studentId: String, ngay: String, coMat: Boolean) {
        val index = _students.indexOfFirst { it.id == studentId }
        if (index != -1) {
            _students[index].diemDanh[ngay] = coMat
            // Trigger UI update
            _students[index] = _students[index].copy()
        }
    }

    fun xoaDiemDanh(studentId: String, ngay: String) {
        val index = _students.indexOfFirst { it.id == studentId }
        if (index != -1) {
            _students[index].diemDanh.remove(ngay)
            // Trigger UI update
            _students[index] = _students[index].copy()
        }
    }

    // Lấy danh sách ngày đã điểm danh
    fun danhSachNgayDiemDanh(): List<String> {
        return students.flatMap { it.diemDanh.keys }
            .distinct()
            .sortedDescending()
    }

    // ===== XUẤT/NHẬP DỮ LIỆU =====

    // Xuất danh sách ra CSV format
    fun xuatCSV(): String {
        val header = "MSSV,Họ tên,Lớp,Ngày sinh,Giới tính,Toán,Lý,Hóa,Văn,Anh,Điểm TB\n"
        val rows = students.joinToString("\n") { sv ->
            "${sv.mssv},${sv.hoTen},${sv.lop},${sv.ngaySinh},${sv.gioiTinh}," +
                    "${sv.diem["Toán"] ?: 0f},${sv.diem["Lý"] ?: 0f}," +
                    "${sv.diem["Hóa"] ?: 0f},${sv.diem["Văn"] ?: 0f}," +
                    "${sv.diem["Anh"] ?: 0f},${String.format("%.2f", sv.diemTrungBinh())}"
        }
        return header + rows
    }

    // Nhập từ CSV (format đơn giản)
    fun nhapCSV(csvContent: String): Result<Int> {
        return try {
            val lines = csvContent.trim().split("\n")
            if (lines.size < 2) {
                return Result.failure(Exception("File rỗng hoặc không đúng định dạng"))
            }

            var count = 0
            lines.drop(1).forEach { line ->
                val parts = line.split(",")
                if (parts.size >= 5) {
                    val student = Student(
                        mssv = parts[0].trim(),
                        hoTen = parts[1].trim(),
                        lop = parts[2].trim(),
                        ngaySinh = parts[3].trim(),
                        gioiTinh = parts[4].trim()
                    )

                    // Thêm điểm nếu có
                    if (parts.size >= 10) {
                        student.diem["Toán"] = parts[5].trim().toFloatOrNull() ?: 0f
                        student.diem["Lý"] = parts[6].trim().toFloatOrNull() ?: 0f
                        student.diem["Hóa"] = parts[7].trim().toFloatOrNull() ?: 0f
                        student.diem["Văn"] = parts[8].trim().toFloatOrNull() ?: 0f
                        student.diem["Anh"] = parts[9].trim().toFloatOrNull() ?: 0f
                    }

                    _students.add(student)
                    count++
                }
            }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}