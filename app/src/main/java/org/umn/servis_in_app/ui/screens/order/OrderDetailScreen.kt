
package org.umn.servis_in_app.ui.screens.order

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.umn.servis_in_app.data.model.BookingDraft
import org.umn.servis_in_app.ui.components.AppButton
import org.umn.servis_in_app.ui.components.TitlePage
import org.umn.servis_in_app.ui.theme.Servis_In_AppTheme
import org.umn.servis_in_app.ui.theme.splashGradientBrush
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OrderDetailScreen(
    booking: BookingDraft,
    onBackClick: () -> Unit = {},
    onBayarClick: () -> Unit = {}
) {

    // PAYMENT CALCULATION
    val maintenanceFee = 10_000L
    val serviceFee = 5_000L

    val subtotal = booking.negotiatedFare +
            maintenanceFee +
            serviceFee

    val tax = (subtotal * 0.025).toLong()

    val total = subtotal + tax

    // CURRENCY FORMAT
    val currencyFormatter = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    )

    fun formatRupiah(amount: Long): String {
        return "Rp ${currencyFormatter.format(amount)}"
    }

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
                .padding(
                    top = 48.dp,
                    start = 10.dp,
                    end = 20.dp
                )
        ) {
            TitlePage(
                title = "Order Detail",
                onClick = onBackClick
            )
        }

        // CONTENT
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

                    // SERVICE CATEGORY
                    // Currently a placeholder because BookingDraft
                    // does not contain the category name yet.
                    Text(
                        text = "AC & Cooling",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // ADDRESS
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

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
                                text = booking.address,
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

                    Text(
                        text = "Date : ${booking.bookingDate}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Time : ${booking.startTime}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Duration : ${booking.durationHours} Hours",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Status : Pending",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    // NOTES
                    if (booking.notes.isNotBlank()) {

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Notes",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = booking.notes,
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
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

            PaymentRow(
                label = "Negotiated Fee",
                amount = formatRupiah(booking.negotiatedFare)
            )

            Spacer(modifier = Modifier.height(6.dp))

            PaymentRow(
                label = "Maintenance Fee",
                amount = formatRupiah(maintenanceFee)
            )

            Spacer(modifier = Modifier.height(6.dp))

            PaymentRow(
                label = "Service Fee",
                amount = formatRupiah(serviceFee)
            )

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onBackground.copy(
                    alpha = 0.5f
                ),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(10.dp))

            PaymentRow(
                label = "Tax (2.5%)",
                amount = formatRupiah(tax)
            )

            Spacer(modifier = Modifier.height(10.dp))

            PaymentRow(
                label = "Total Payment",
                amount = formatRupiah(total),
                isTotal = true
            )

            Spacer(modifier = Modifier.height(28.dp))

            // CONTINUE TO PAYMENT
            AppButton(
                text = "Lanjutkan Pembayaran",
                onClick = onBayarClick
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PaymentRow(
    label: String,
    amount: String,
    isTotal: Boolean = false
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = label,
            color = MaterialTheme.colorScheme.primary,
            style = if (isTotal) {
                MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            } else {
                MaterialTheme.typography.bodyMedium
            }
        )

        Text(
            text = amount,
            color = MaterialTheme.colorScheme.primary,
            style = if (isTotal) {
                MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            } else {
                MaterialTheme.typography.bodyMedium
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderDetailScreenPreview() {

    val sampleBooking = BookingDraft(
        workerId = 1,
        bookingDate = "2026-12-19",
        startTime = "13:00",
        durationHours = 2,
        negotiatedFare = 100_000L,
        address = "Jl. Example No. 123, Depok",
        notes = "Please check the AC in the living room.",
        photoUrl = null
    )

    Servis_In_AppTheme {
        OrderDetailScreen(
            booking = sampleBooking
        )
    }
}
