package org.umn.servis_in_project.ui.screens.Order

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.remote.dto.BookingScheduleDto
import org.umn.servis_in_project.data.model.BookingWithWorker
import org.umn.servis_in_project.data.model.PaymentInfo
import org.umn.servis_in_project.data.model.TransactionDto
import org.umn.servis_in_project.data.repository.OrderRepository
import org.umn.servis_in_project.di.SupabaseModule
import org.umn.servis_in_project.ui.components.AppButton
import org.umn.servis_in_project.ui.component.TitlePage
import org.umn.servis_in_project.ui.theme.Servis_In_ProjectTheme
import org.umn.servis_in_project.ui.theme.splashGradientBrush
import org.umn.servis_in_project.viewmodel.Order.OrderDetailHistoryViewModel
import org.umn.servis_in_project.viewmodel.Order.OrderDetailHistoryViewModelFactory
import org.umn.servis_in_project.viewmodel.Order.OrderPaymentUiState
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToLong


@Composable
fun OrderDetailHistoryScreen(
    bookingId: Int,
    booking: BookingWithWorker?,
    isBookingLoading: Boolean = false,
    bookingError: String? = null,
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: OrderDetailHistoryViewModel = viewModel(
        key = "order_detail_history_$bookingId",
        factory = OrderDetailHistoryViewModelFactory(
            OrderRepository(
                supabase = SupabaseModule.client,
                orderCacheDao = ServisInDatabase.getInstance(context.applicationContext).orderCacheDao()
            ),
            bookingId
        )
    )
    val paymentState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(splashGradientBrush)
    ) {

        // BACKGROUND SURFACE
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.72f)
                .align(Alignment.BottomCenter),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface
        ) {}

        // HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 10.dp, end = 20.dp)
        ) {
            TitlePage(
                title = "Order Detail",
                onClick = onBackClick
            )
        }

        // CONTENT
        when {
            booking != null -> OrderDetailHistoryContent(
                order = booking,
                payment = paymentState,
                onRetryPayment = viewModel::loadPayment,
                onBackClick = onBackClick
            )

            isBookingLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            else -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = bookingError ?: "Order tidak ditemukan",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun OrderDetailHistoryContent(
    order: BookingWithWorker,
    payment: OrderPaymentUiState,
    onRetryPayment: () -> Unit,
    onBackClick: () -> Unit
) {
    val booking = order.booking
    val price = (booking.price ?: 0.0).roundToLong()
    val paymentInfo = PaymentInfo.fromTotal(price)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = 120.dp,
                start = 20.dp,
                end = 20.dp,
                bottom = 20.dp
            )
            .verticalScroll(rememberScrollState())
    ) {

        // BOOKING INFORMATION CARD
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            color = Color.White,
            shadowElevation = 8.dp
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {

                // WORKER
                Text(
                    text = "Worker",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelSmall
                )

                Text(
                    text = order.workerName,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ADDRESS
                Row(verticalAlignment = Alignment.CenterVertically) {

                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = "Location",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "Alamat Tujuan",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelSmall
                        )

                        Text(
                            text = booking.serviceAddress?.takeIf { it.isNotBlank() } ?: "-",
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // BOOKING DETAILS
                Text(
                    text = "Details",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                DetailLine("Order ID : #${booking.bookingId}")

                Spacer(modifier = Modifier.height(4.dp))

                DetailLine("Date : ${formatDate(booking.bookingDate)}")

                Spacer(modifier = Modifier.height(4.dp))

                DetailLine("Time : ${booking.startTime.take(5)} - ${booking.endTime.take(5)}")

                durationLabel(booking.startTime, booking.endTime)?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailLine("Duration : $it")
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    DetailLine("Status : ")
                    Text(
                        text = booking.status.replaceFirstChar { it.uppercase() },
                        color = statusColor(booking.status),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                if (!booking.photo.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailLine("Photo : Attached")
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // PAYMENT SECTION
        Text(
            text = "Payment",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        HistoryPaymentRow(
            label = "Negotiated Fee",
            amount = formatRupiah(paymentInfo.negotiatedFare)
        )

        Spacer(modifier = Modifier.height(6.dp))

        HistoryPaymentRow(
            label = "Maintenance Fee",
            amount = formatRupiah(paymentInfo.maintenanceFee)
        )

        Spacer(modifier = Modifier.height(6.dp))

        HistoryPaymentRow(
            label = "Service Fee",
            amount = formatRupiah(paymentInfo.serviceFee)
        )

        Spacer(modifier = Modifier.height(6.dp))

        HistoryPaymentRow(
            label = "Tax (2.5%)",
            amount = formatRupiah(paymentInfo.tax)
        )

        Spacer(modifier = Modifier.height(10.dp))

        when {
            payment.isLoading -> {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }

            payment.error != null -> {
                Text(
                    text = payment.error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(onClick = onRetryPayment) {
                    Text("Coba Lagi")
                }
            }

            payment.transaction == null -> {
                Text(
                    text = "Belum ada pembayaran untuk order ini",
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            else -> {
                val paid = payment.transaction.amount.roundToLong()
                // Discount is derived from stored values, not hardcoded or re-fetched
                val discount = (price - paid).coerceAtLeast(0L)

                if (discount > 0L) {
                    HistoryPaymentRow(
                        label = "Promo Discount",
                        amount = "- ${formatRupiah(discount)}"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    thickness = 1.dp
                )

                Spacer(modifier = Modifier.height(10.dp))

                HistoryPaymentRow(
                    label = "Total Payment",
                    amount = formatRupiah(paid),
                    isTotal = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                HistoryPaymentRow(
                    label = "Payment Method",
                    amount = payment.transaction.paymentMethod
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        AppButton(
            text = "Kembali",
            onClick = onBackClick
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun DetailLine(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun HistoryPaymentRow(
    label: String,
    amount: String,
    isTotal: Boolean = false
) {
    val textStyle = if (isTotal) {
        MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
    } else {
        MaterialTheme.typography.bodyMedium
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = MaterialTheme.colorScheme.primary, style = textStyle)
        Text(text = amount, color = MaterialTheme.colorScheme.primary, style = textStyle)
    }
}

@Composable
private fun statusColor(status: String): Color =
    when (status.lowercase()) {
        "cancelled", "canceled", "rejected" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

private fun formatDate(raw: String): String =
    runCatching {
        LocalDate.parse(raw.take(10))
            .format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id", "ID")))
    }.getOrDefault(raw)

private fun durationLabel(start: String, end: String): String? =
    runCatching {
        val minutes = Duration.between(
            LocalTime.parse(start.take(8)),
            LocalTime.parse(end.take(8))
        ).toMinutes()

        val hours = minutes / 60
        val rest = minutes % 60

        when {
            minutes <= 0L -> null
            rest == 0L && hours == 1L -> "1 Hour"
            rest == 0L -> "$hours Hours"
            else -> "${hours}h ${rest}m"
        }
    }.getOrNull()

@Preview(showBackground = true)
@Composable
fun OrderDetailHistoryScreenPreview() {
    val sample = BookingWithWorker(
        booking = BookingScheduleDto(
            bookingId = 12,
            bookingDate = "2026-12-10",
            startTime = "13:00:00",
            endTime = "15:00:00",
            status = "completed",
            workerId = 1,
            userId = "preview-user",
            price = 100_000.0,
            photo = "user/booking_12.jpg",
            serviceAddress = "Jl. Example No. 123, Depok"
        ),
        workerName = "Budi Santoso"
    )

    Servis_In_ProjectTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(splashGradientBrush)
        ) {
            OrderDetailHistoryContent(
                order = sample,
                payment = OrderPaymentUiState(
                    transaction = TransactionDto(
                        amount = 90_000.0,
                        paymentMethod = "QRIS",
                        bookingId = 12,
                        promoId = 1
                    ),
                    isLoading = false
                ),
                onRetryPayment = {},
                onBackClick = {}
            )
        }
    }
}