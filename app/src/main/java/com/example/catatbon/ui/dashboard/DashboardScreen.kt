package com.example.catatbon.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.catatbon.ui.components.ConfirmActionDialog
import com.example.catatbon.ui.components.EmptyStateView
import com.example.catatbon.ui.components.ErrorView
import com.example.catatbon.ui.components.LoadingView
import com.example.catatbon.ui.components.SummaryCard
import com.example.catatbon.ui.theme.AmberWarning
import com.example.catatbon.ui.theme.GreenPaid
import com.example.catatbon.ui.theme.RedOverdue
import com.example.catatbon.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToContacts: () -> Unit,
    onNavigateToDebts: () -> Unit,
    onNavigateToAddDebt: () -> Unit,
    onNavigateToCsvReports: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onLoggedOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadSummary() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard CatatBon", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.loadSummary() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profil")
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Keluar")
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingView(Modifier.padding(innerPadding))
            !uiState.errorMessage.isNullOrBlank() -> ErrorView(
                message = uiState.errorMessage!!,
                onRetry = { viewModel.loadSummary() },
                modifier = Modifier.padding(innerPadding)
            )
            else -> {
                val summary = uiState.summary
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Halo, ${uiState.userName.ifBlank { "Pengguna" }}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryCard(
                            title = "Jumlah Orang Ngutang",
                            value = "${summary.totalActiveDebtors} Orang",
                            subtitle = "${summary.breakdown.belumLunas.count} catatan aktif",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            title = "Total Sisa Hutang",
                            value = FormatUtils.formatRupiah(summary.totalRemainingDebt),
                            subtitle = "Terkumpul: ${FormatUtils.formatRupiah(summary.totalCollected)}",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    SummaryCard(
                        title = "Total Piutang Tercatat (${summary.totalDebtsCount} Transaksi)",
                        value = FormatUtils.formatRupiah(summary.totalInitialDebt),
                        subtitle = "Tanggal pembaruan: ${summary.asOfDate.ifBlank { FormatUtils.todayDateString() }}",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Ringkasan Grafik Status Hutang", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (summary.totalDebtsCount == 0) {
                                EmptyStateView(
                                    title = "Grafik masih kosong",
                                    subtitle = "Tambahkan catatan penghutang pertama Anda untuk melihat visualisasi status hutang."
                                )
                            } else {
                                val nonOverdueActive = (summary.breakdown.belumLunas.count - summary.breakdown.overdue.count).coerceAtLeast(0)
                                val overdueCount = summary.breakdown.overdue.count.coerceAtLeast(0)
                                val lunasCount = summary.breakdown.lunas.count.coerceAtLeast(0)
                                val totalCount = (nonOverdueActive + overdueCount + lunasCount).coerceAtLeast(1)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    DebtDonutChart(
                                        activeCount = nonOverdueActive,
                                        overdueCount = overdueCount,
                                        lunasCount = lunasCount,
                                        modifier = Modifier.size(110.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ChartBarRow("Belum Lunas (${summary.breakdown.belumLunas.count})", FormatUtils.formatRupiah(summary.breakdown.belumLunas.amount), summary.breakdown.belumLunas.count.toFloat() / totalCount, AmberWarning)
                                        ChartBarRow("Lewat dari Batas (${summary.breakdown.overdue.count})", FormatUtils.formatRupiah(summary.breakdown.overdue.amount), summary.breakdown.overdue.count.toFloat() / totalCount, RedOverdue)
                                        ChartBarRow("Lunas (${summary.breakdown.lunas.count})", FormatUtils.formatRupiah(summary.breakdown.lunas.amount), summary.breakdown.lunas.count.toFloat() / totalCount, GreenPaid)
                                    }
                                }
                            }
                        }
                    }

                    Text("Menu Utama", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Button(onClick = onNavigateToAddDebt, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tambah Penghutang")
                    }
                    OutlinedButton(onClick = onNavigateToDebts, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Daftar Penghutang")
                    }
                    OutlinedButton(onClick = onNavigateToContacts, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Icon(Icons.Default.Contacts, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tambah & Kelola Kontak")
                    }
                    OutlinedButton(onClick = onNavigateToCsvReports, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Icon(Icons.Default.Description, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Laporan CSV")
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Konfirmasi Keluar",
            message = "Apakah Anda yakin ingin keluar dari akun?",
            confirmText = "Ya",
            dismissText = "Tidak",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout(onLoggedOut)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun DebtDonutChart(
    activeCount: Int,
    overdueCount: Int,
    lunasCount: Int,
    modifier: Modifier = Modifier
) {
    val total = (activeCount + overdueCount + lunasCount).toFloat().coerceAtLeast(1f)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Canvas(modifier = modifier) {
        val strokeWidth = 22.dp.toPx()
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
        val arcSize = Size(diameter, diameter)

        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )

        var startAngle = -90f
        val segments = listOf(
            activeCount to AmberWarning,
            overdueCount to RedOverdue,
            lunasCount to GreenPaid
        )
        for ((count, color) in segments) {
            if (count > 0) {
                val sweep = (count / total) * 360f
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
                startAngle += sweep
            }
        }
    }
}

@Composable
private fun ChartBarRow(label: String, valueText: String, fraction: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text(valueText, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        }
        Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
            Box(modifier = Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
        }
    }
}