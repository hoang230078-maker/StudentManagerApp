package com.example.studentmanager

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

// Lớp này quản lý danh sách sinh viên
class StudentViewModel : ViewModel() {

    // Danh sách sinh viên (tự động cập nhật giao diện khi thay đổi)
    private val _students = mutableStateListOf<Student>()
    val students: List<Student> = _students

    init {
        // Tạo 3 sinh viên mẫu khi khởi động
        _students.addAll(
            listOf(
                Student(
                    hoTen = "Nguyễn Văn A",
                    mssv = "SV001",
                    lop = "CNTT1",
                    ngaySinh = "01/01/2003",
                    gioiTinh = "Nam"
                ),
                Student(
                    hoTen = "Trần Thị B",
                    mssv = "SV002",
                    lop = "CNTT2",
                    ngaySinh = "15/03/2003",
                    gioiTinh = "Nữ"
                ),
                Student(
                    hoTen = "Lê Văn C",
                    mssv = "SV003",
                    lop = "CNTT1",
                    ngaySinh = "20/05/2002",
                    gioiTinh = "Nam"
                )
            )
        )
    }

    // Hàm thêm sinh viên mới
    fun themSinhVien(student: Student) {
        _students.add(student)
    }

    // Hàm sửa thông tin sinh viên
    fun suaSinhVien(student: Student) {
        val index = _students.indexOfFirst { it.id == student.id }
        if (index != -1) {
            _students[index] = student
        }
    }

    // Hàm xóa sinh viên
    fun xoaSinhVien(student: Student) {
        _students.remove(student)
    }

    // Hàm tìm kiếm
    fun timKiem(tuKhoa: String): List<Student> {
        if (tuKhoa.isBlank()) return students
        return students.filter {
            it.hoTen.contains(tuKhoa, ignoreCase = true) ||
                    it.mssv.contains(tuKhoa, ignoreCase = true)
        }
    }

    // Sắp xếp A-Z
    fun sapXepAZ() {
        _students.sortBy { it.hoTen }
    }

    // Sắp xếp Z-A
    fun sapXepZA() {
        _students.sortByDescending { it.hoTen }
    }
}