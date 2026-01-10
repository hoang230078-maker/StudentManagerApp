package com.example.studentmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.*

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

@Composable
fun UngDungQuanLySinhVien(viewModel: StudentViewModel = viewModel()) {
    var tabDangChon by remember { mutableStateOf(0) }
    val danhSachTab = listOf("Danh sách", "Thống kê", "Điểm", "Điểm danh", "Xuất/Nhập")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = tabDangChon,
            modifier = Modifier.fillMaxWidth()
        ) {
            danhSachTab.forEachIndexed { index, title ->
                Tab(
                    selected = tabDangChon == index,
                    onClick = { tabDangChon = index },
                    text = { Text(title) }
                )
            }
        }

        when (tabDangChon) {
            0 -> ManHinhDanhSach(viewModel)
            1 -> ManHinhThongKe(viewModel)
            2 -> ManHinhQuanLyDiem(viewModel)
            3 -> ManHinhDiemDanh(viewModel)
            4 -> ManHinhXuatNhap(viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhDanhSach(viewModel: StudentViewModel) {
    var tuKhoaTimKiem by remember { mutableStateOf("") }
    var hienThiMenuSapXep by remember { mutableStateOf(false) }
    var sinhVienDangChon by remember { mutableStateOf<Student?>(null) }
    var hienThiDialogThem by remember { mutableStateOf(false) }
    var hienThiDialogSua by remember { mutableStateOf(false) }
    var hienThiDialogChiTiet by remember { mutableStateOf(false) }

    val danhSachHienThi = remember(tuKhoaTimKiem, viewModel.students, viewModel.lopDangChon) {
        viewModel.timKiem(tuKhoaTimKiem)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý Sinh viên") },
                actions = {
                    IconButton(onClick = { hienThiMenuSapXep = true }) {
                        Icon(Icons.Default.Sort, "Sắp xếp")
                    }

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
            OutlinedTextField(
                value = tuKhoaTimKiem,
                onValueChange = { tuKhoaTimKiem = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = viewModel.lopDangChon == null,
                    onClick = { viewModel.lopDangChon = null },
                    label = { Text("Tất cả (${viewModel.tongSoSinhVien()})") }
                )

                viewModel.danhSachLop().forEach { lop ->
                    val count = viewModel.students.count { it.lop == lop }
                    FilterChip(
                        selected = viewModel.lopDangChon == lop,
                        onClick = { viewModel.lopDangChon = lop },
                        label = { Text("$lop ($count)") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tổng số: ${danhSachHienThi.size} sinh viên",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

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

    if (hienThiDialogThem) {
        DialogNhapSinhVien(
            onDong = { hienThiDialogThem = false },
            onLuu = { sinhVien ->
                viewModel.themSinhVien(sinhVien)
                hienThiDialogThem = false
            }
        )
    }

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
            if (sinhVien.diemTrungBinh() > 0) {
                Text(
                    text = "ĐTB: ${String.format("%.2f", sinhVien.diemTrungBinh())}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhThongKe(viewModel: StudentViewModel) {
    val thongKeLop = viewModel.thongKeLop()
    val thongKeGioiTinh = viewModel.thongKeGioiTinh()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Thống kê") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Tổng số sinh viên",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "${viewModel.tongSoSinhVien()}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text("Theo lớp", style = MaterialTheme.typography.titleLarge)
            thongKeLop.forEach { (lop, soLuong) ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(lop, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "ĐTB: ${String.format("%.2f", viewModel.diemTrungBinhLop(lop))}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            "$soLuong SV",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text("Theo giới tính", style = MaterialTheme.typography.titleLarge)
            thongKeGioiTinh.forEach { (gioiTinh, soLuong) ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(gioiTinh, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$soLuong SV (${(soLuong * 100 / viewModel.tongSoSinhVien())}%)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhQuanLyDiem(viewModel: StudentViewModel) {
    var sinhVienDangChon by remember { mutableStateOf<Student?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý điểm") },
                navigationIcon = {
                    if (sinhVienDangChon != null) {
                        IconButton(onClick = { sinhVienDangChon = null }) {
                            Icon(Icons.Default.ArrowBack, "Quay lại")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (sinhVienDangChon == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.students, key = { it.id }) { sv ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { sinhVienDangChon = sv }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(sv.hoTen, style = MaterialTheme.typography.titleMedium)
                                Text("${sv.mssv} - ${sv.lop}")
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "ĐTB: ${String.format("%.2f", sv.diemTrungBinh())}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            ManHinhNhapDiem(
                sinhVien = sinhVienDangChon!!,
                viewModel = viewModel,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }
}

@Composable
fun ManHinhNhapDiem(
    sinhVien: Student,
    viewModel: StudentViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(sinhVien.hoTen, style = MaterialTheme.typography.titleLarge)
                Text("${sinhVien.mssv} - ${sinhVien.lop}")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Điểm trung bình: ${String.format("%.2f", sinhVien.diemTrungBinh())}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Text("Nhập điểm", style = MaterialTheme.typography.titleLarge)

        sinhVien.diem.keys.sorted().forEach { mon ->
            var diemText by remember { mutableStateOf(sinhVien.diem[mon]?.toString() ?: "0") }

            OutlinedTextField(
                value = diemText,
                onValueChange = { newValue ->
                    diemText = newValue
                    val diem = newValue.toFloatOrNull()
                    if (diem != null && diem in 0f..10f) {
                        viewModel.capNhatDiem(sinhVien.id, mon, diem)
                    }
                },
                label = { Text(mon) },
                modifier = Modifier.fillMaxWidth(),
                suffix = { Text("/10") }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhDiemDanh(viewModel: StudentViewModel) {
    var ngayDangChon by remember {
        mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()))
    }
    var hienThiChonNgay by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Điểm danh") },
                actions = {
                    IconButton(onClick = { hienThiChonNgay = true }) {
                        Icon(Icons.Default.CalendarToday, "Chọn ngày")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ngày điểm danh:", style = MaterialTheme.typography.titleMedium)
                    Text(
                        ngayDangChon,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.students, key = { it.id }) { sv ->
                    val coMat = sv.diemDanh[ngayDangChon] ?: false

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sv.hoTen, style = MaterialTheme.typography.titleMedium)
                                Text("${sv.mssv} - ${sv.lop}")
                                if (sv.diemDanh.isNotEmpty()) {
                                    Text(
                                        "Có mặt: ${sv.soBuoiCoMat()}/${sv.diemDanh.size} " +
                                                "(${String.format("%.1f", sv.tyLeDiemDanh())}%)",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Switch(
                                checked = coMat,
                                onCheckedChange = { checked ->
                                    viewModel.diemDanh(sv.id, ngayDangChon, checked)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (hienThiChonNgay) {
        DialogChonNgay(
            ngayHienTai = ngayDangChon,
            onDong = { hienThiChonNgay = false },
            onChon = { ngay ->
                ngayDangChon = ngay
                hienThiChonNgay = false
            },
            danhSachNgay = viewModel.danhSachNgayDiemDanh()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhXuatNhap(viewModel: StudentViewModel) {
    var csvContent by remember { mutableStateOf("") }
    var thongBao by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Xuất/Nhập dữ liệu") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Xuất dữ liệu", style = MaterialTheme.typography.titleLarge)
            Button(
                onClick = {
                    csvContent = viewModel.xuatCSV()
                    thongBao = "Đã xuất ${viewModel.tongSoSinhVien()} sinh viên"
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Download, null)
                Spacer(Modifier.width(8.dp))
                Text("Xuất CSV")
            }

            if (csvContent.isNotEmpty()) {
                OutlinedTextField(
                    value = csvContent,
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    readOnly = true,
                    label = { Text("Nội dung CSV") }
                )
            }

            HorizontalDivider()

            Text("Nhập dữ liệu", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = csvContent,
                onValueChange = { csvContent = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                label = { Text("Dán nội dung CSV vào đây") },
                placeholder = { Text("MSSV,Họ tên,Lớp,Ngày sinh,Giới tính") }
            )

            Button(
                onClick = {
                    val result = viewModel.nhapCSV(csvContent)
                    thongBao = result.fold(
                        onSuccess = { count -> "Đã nhập thành công $count sinh viên" },
                        onFailure = { e -> "Lỗi: ${e.message}" }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Upload, null)
                Spacer(Modifier.width(8.dp))
                Text("Nhập CSV")
            }

            if (thongBao.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        thongBao,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Hướng dẫn:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("1. Nhấn 'Xuất CSV' để xem định dạng")
                    Text("2. Copy nội dung, chỉnh sửa nếu cần")
                    Text("3. Dán vào ô 'Nhập dữ liệu'")
                    Text("4. Nhấn 'Nhập CSV' để thêm sinh viên")
                }
            }
        }
    }
}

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
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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

                if (sinhVien.diemTrungBinh() > 0) {
                    HorizontalDivider()
                    HangThongTin("Điểm TB:", String.format("%.2f", sinhVien.diemTrungBinh()))
                }

                if (sinhVien.diemDanh.isNotEmpty()) {
                    HorizontalDivider()
                    HangThongTin("Điểm danh:", "${sinhVien.soBuoiCoMat()}/${sinhVien.diemDanh.size}")
                    HangThongTin("Tỷ lệ:", "${String.format("%.1f", sinhVien.tyLeDiemDanh())}%")
                }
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
fun DialogChonNgay(
    ngayHienTai: String,
    onDong: () -> Unit,
    onChon: (String) -> Unit,
    danhSachNgay: List<String>
) {
    AlertDialog(
        onDismissRequest = onDong,
        title = { Text("Chọn ngày điểm danh") },
        text = {
            Column {
                Button(
                    onClick = {
                        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                        onChon(today)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hôm nay")
                }

                Spacer(Modifier.height(16.dp))

                if (danhSachNgay.isNotEmpty()) {
                    Text("Các ngày đã điểm danh:", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        danhSachNgay.take(10).forEach { ngay ->
                            TextButton(
                                onClick = { onChon(ngay) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(ngay)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDong) {
                Text("Đóng")
            }
        }
    )
}

@Composable
fun HangThongTin(nhan: String, giaTri: String) {
    Row {
        Text(text = nhan, modifier = Modifier.width(100.dp))
        Text(text = giaTri, fontWeight = FontWeight.Medium)
    }
}