package com.example.studentmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                UngDungQuanLySinhVien()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UngDungQuanLySinhVien(viewModel: StudentViewModel = viewModel()) {

    // Biến lưu trạng thái
    var tuKhoaTimKiem by remember { mutableStateOf("") }
    var hienThiMenuSapXep by remember { mutableStateOf(false) }
    var sinhVienDangChon by remember { mutableStateOf<Student?>(null) }
    var hienThiDialogThem by remember { mutableStateOf(false) }
    var hienThiDialogSua by remember { mutableStateOf(false) }
    var hienThiDialogChiTiet by remember { mutableStateOf(false) }

    // Danh sách sau khi tìm kiếm
    val danhSachHienThi = remember(tuKhoaTimKiem, viewModel.students) {
        viewModel.timKiem(tuKhoaTimKiem)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý Sinh viên") },
                actions = {
                    // Nút sắp xếp
                    IconButton(onClick = { hienThiMenuSapXep = true }) {
                        Icon(Icons.Default.Sort, "Sắp xếp")
                    }

                    // Menu sắp xếp
                    DropdownMenu(
                        expanded = hienThiMenuSapXep,
                        onDismissRequest = { hienThiMenuSapXep = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("A → Z") },
                            onClick = {
                                viewModel.sapXepAZ()
                                hienThiMenuSapXep = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Z → A") },
                            onClick = {
                                viewModel.sapXepZA()
                                hienThiMenuSapXep = false
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            // Nút thêm sinh viên (nút tròn góc dưới phải)
            FloatingActionButton(onClick = { hienThiDialogThem = true }) {
                Icon(Icons.Default.Add, "Thêm")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Thanh tìm kiếm
            OutlinedTextField(
                value = tuKhoaTimKiem,
                onValueChange = { tuKhoaTimKiem = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Tìm theo tên hoặc MSSV...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (tuKhoaTimKiem.isNotEmpty()) {
                        IconButton(onClick = { tuKhoaTimKiem = "" }) {
                            Icon(Icons.Default.Clear, "Xóa")
                        }
                    }
                }
            )

            // Danh sách sinh viên
            if (danhSachHienThi.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Không có sinh viên")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(danhSachHienThi, key = { it.id }) { sinhVien ->
                        TheSinhVien(
                            sinhVien = sinhVien,
                            onClick = {
                                sinhVienDangChon = sinhVien
                                hienThiDialogChiTiet = true
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialog thêm sinh viên
    if (hienThiDialogThem) {
        DialogNhapSinhVien(
            onDong = { hienThiDialogThem = false },
            onLuu = { sinhVien ->
                viewModel.themSinhVien(sinhVien)
                hienThiDialogThem = false
            }
        )
    }

    // Dialog sửa sinh viên
    if (hienThiDialogSua && sinhVienDangChon != null) {
        DialogNhapSinhVien(
            sinhVien = sinhVienDangChon,
            onDong = { hienThiDialogSua = false },
            onLuu = { sinhVien ->
                viewModel.suaSinhVien(sinhVien)
                hienThiDialogSua = false
                hienThiDialogChiTiet = false
            }
        )
    }

    // Dialog chi tiết
    if (hienThiDialogChiTiet && sinhVienDangChon != null) {
        DialogChiTiet(
            sinhVien = sinhVienDangChon!!,
            onDong = { hienThiDialogChiTiet = false },
            onSua = {
                hienThiDialogChiTiet = false
                hienThiDialogSua = true
            },
            onXoa = {
                viewModel.xoaSinhVien(sinhVienDangChon!!)
                hienThiDialogChiTiet = false
            }
        )
    }
}

// Thẻ hiển thị 1 sinh viên
@Composable
fun TheSinhVien(sinhVien: Student, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = sinhVien.hoTen, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "MSSV: ${sinhVien.mssv}")
            Text(text = "Lớp: ${sinhVien.lop}")
            Row {
                Text(text = "Sinh: ${sinhVien.ngaySinh}")
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "GT: ${sinhVien.gioiTinh}")
            }
        }
    }
}

// Dialog nhập thông tin (dùng cho cả thêm và sửa)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogNhapSinhVien(
    sinhVien: Student? = null,
    onDong: () -> Unit,
    onLuu: (Student) -> Unit
) {
    var hoTen by remember { mutableStateOf(sinhVien?.hoTen ?: "") }
    var mssv by remember { mutableStateOf(sinhVien?.mssv ?: "") }
    var lop by remember { mutableStateOf(sinhVien?.lop ?: "") }
    var ngaySinh by remember { mutableStateOf(sinhVien?.ngaySinh ?: "") }
    var gioiTinh by remember { mutableStateOf(sinhVien?.gioiTinh ?: "Nam") }
    var moMenuGioiTinh by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDong,
        title = { Text(if (sinhVien == null) "Thêm sinh viên" else "Sửa thông tin") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hoTen,
                    onValueChange = { hoTen = it },
                    label = { Text("Họ tên") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mssv,
                    onValueChange = { mssv = it },
                    label = { Text("MSSV") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lop,
                    onValueChange = { lop = it },
                    label = { Text("Lớp") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ngaySinh,
                    onValueChange = { ngaySinh = it },
                    label = { Text("Ngày sinh (dd/mm/yyyy)") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Dropdown chọn giới tính
                ExposedDropdownMenuBox(
                    expanded = moMenuGioiTinh,
                    onExpandedChange = { moMenuGioiTinh = it }
                ) {
                    OutlinedTextField(
                        value = gioiTinh,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Giới tính") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = moMenuGioiTinh)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = moMenuGioiTinh,
                        onDismissRequest = { moMenuGioiTinh = false }
                    ) {
                        listOf("Nam", "Nữ").forEach { loai ->
                            DropdownMenuItem(
                                text = { Text(loai) },
                                onClick = {
                                    gioiTinh = loai
                                    moMenuGioiTinh = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (hoTen.isNotBlank() && mssv.isNotBlank()) {
                        onLuu(
                            Student(
                                id = sinhVien?.id ?: "",
                                hoTen = hoTen,
                                mssv = mssv,
                                lop = lop,
                                ngaySinh = ngaySinh,
                                gioiTinh = gioiTinh
                            )
                        )
                    }
                }
            ) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDong) {
                Text("Hủy")
            }
        }
    )
}

// Dialog hiển thị chi tiết
@Composable
fun DialogChiTiet(
    sinhVien: Student,
    onDong: () -> Unit,
    onSua: () -> Unit,
    onXoa: () -> Unit
) {
    var hienThiXacNhanXoa by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDong,
        title = { Text("Thông tin sinh viên") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HangThongTin("Họ tên:", sinhVien.hoTen)
                HangThongTin("MSSV:", sinhVien.mssv)
                HangThongTin("Lớp:", sinhVien.lop)
                HangThongTin("Ngày sinh:", sinhVien.ngaySinh)
                HangThongTin("Giới tính:", sinhVien.gioiTinh)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onSua) {
                    Icon(Icons.Default.Edit, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Sửa")
                }
                TextButton(
                    onClick = { hienThiXacNhanXoa = true },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Xóa")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDong) {
                Text("Đóng")
            }
        }
    )

    // Dialog xác nhận xóa
    if (hienThiXacNhanXoa) {
        AlertDialog(
            onDismissRequest = { hienThiXacNhanXoa = false },
            title = { Text("Xác nhận xóa") },
            text = { Text("Bạn có chắc muốn xóa ${sinhVien.hoTen}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onXoa()
                        hienThiXacNhanXoa = false
                    }
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                TextButton(onClick = { hienThiXacNhanXoa = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
fun HangThongTin(nhan: String, giaTri: String) {
    Row {
        Text(text = nhan, modifier = Modifier.width(100.dp))
        Text(text = giaTri)
    }
}