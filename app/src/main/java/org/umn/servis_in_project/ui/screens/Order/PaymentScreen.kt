package org.umn.servis_in_project.ui.screens.Order

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.model.BookingDraft
import org.umn.servis_in_project.data.model.PaymentInfo
import org.umn.servis_in_project.data.repository.PromoCodeRepository
import org.umn.servis_in_project.ui.component.TitlePage
import org.umn.servis_in_project.ui.theme.mainGradientBrush
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.withTimeout
import org.umn.servis_in_project.ui.components.InsertBooking
import org.umn.servis_in_project.viewmodel.Order.BookingViewModel
import java.time.LocalDate

@Composable
fun PaymentScreen(
    booking: BookingDraft,
    onBackClick: () -> Unit = {},
    onOrderClick: (String, Long) -> Unit,
    viewModel: BookingViewModel = viewModel()
) {
    val context = LocalContext.current

    val isSubmitting by viewModel.isSubmittingBooking.collectAsState()
    val submissionError by viewModel.bookingSubmissionError.collectAsState()
    val bookingSubmitted by viewModel.bookingSubmitted.collectAsState()

    val paymentMethods = listOf("Cash", "QRIS", "Credit")

    var selectedMethod by remember {
        mutableStateOf("Cash")
    }

    var promoCode by remember {
        mutableStateOf("")
    }

    var appliedPromoId by remember {
        mutableStateOf<Int?>(null)
    }

    var promoDiscount by remember {
        mutableStateOf(0L)
    }

    var promoMessage by remember {
        mutableStateOf<String?>(null)
    }

    var isPromoApplied by remember {
        mutableStateOf(false)
    }

    var isApplyingPromo by remember {
        mutableStateOf(false)
    }

    val paymentInfo = remember(booking.negotiatedFare) {
        PaymentInfo(booking.negotiatedFare)
    }
    val totalPrice = paymentInfo.total
    val discountedPrice = (totalPrice - promoDiscount).coerceAtLeast(0L)

    LaunchedEffect(bookingSubmitted) {
        if (bookingSubmitted) {
            onOrderClick(selectedMethod, discountedPrice)
        }
    }

    val promoRepository = remember {
        PromoCodeRepository()
    }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainGradientBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
        ) {
            TitlePage(
                title = "Payment",
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                paymentMethods.forEach { method ->
                    val isSelected = selectedMethod == method

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable(role = Role.RadioButton) {
                                selectedMethod = method
                            },
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(MaterialTheme.colorScheme.secondary)
                                )
                                Text(
                                    text = method,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = MaterialTheme.shapes.medium
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(MaterialTheme.shapes.medium)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                        }
                    }


                }

//                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Promo Code",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary
                    )
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        androidx.compose.material3.TextField(
                            value = promoCode,
                            onValueChange = {
                                promoCode = it
                                appliedPromoId = null
                                promoDiscount = 0L
                                isPromoApplied = false
                                promoMessage = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .clip(MaterialTheme.shapes.small),
                            placeholder = {
                                Text(
                                    text = "Enter promo code",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium,
                            colors = androidx.compose.material3.TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                                unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                                focusedTextColor = MaterialTheme.colorScheme.primary,
                                unfocusedTextColor = MaterialTheme.colorScheme.primary
                            )
                        )

                        Button(
                            onClick = {
                                val enteredCode = promoCode.trim().uppercase()

                                if (enteredCode.isBlank()) {
                                    promoMessage = "Please enter a promo code."
                                    promoDiscount = 0L
                                    isPromoApplied = false
                                }
                                else {
                                    coroutineScope.launch {
                                        isApplyingPromo = true
                                        promoMessage = null

                                        try {
                                            Log.d("PromoCode", "Checking code: $enteredCode")

                                            val promo = withTimeout(10000L) {
                                                promoRepository.getPromoCode(enteredCode)
                                            }

                                            Log.d("PromoCode", "Supabase response: $promo")

                                            when {
                                                promo == null -> {
                                                    appliedPromoId = null
                                                    promoDiscount = 0L
                                                    isPromoApplied = false
                                                    promoMessage = "Invalid promo code."
                                                }

                                                promo.expiredDate != null &&
                                                        runCatching {
                                                            LocalDateTime.parse(
                                                                promo.expiredDate,
                                                                DateTimeFormatter.ISO_LOCAL_DATE_TIME
                                                            ).isBefore(LocalDateTime.now())
                                                        }.getOrElse { true } -> {
                                                    appliedPromoId = null
                                                    promoDiscount = 0L
                                                    isPromoApplied = false
                                                    promoMessage = "This promo code has expired."
                                                }

                                                else -> {
                                                    promoDiscount =
                                                        (totalPrice * promo.discount.toLong()) / 100L
                                                    appliedPromoId = promo.promoId
                                                    isPromoApplied = true
                                                    promoMessage =
                                                        "${promo.name} applied! ${promo.discount}% discount."
                                                }
                                            }

                                        } catch (e: TimeoutCancellationException) {
                                            Log.e("PromoCode", "Promo request timed out", e)

                                            promoDiscount = 0L
                                            isPromoApplied = false
                                            promoMessage = "Request timed out. Please try again."

                                        } catch (e: Exception) {
                                            Log.e("PromoCode", "Promo request failed", e)

                                            promoDiscount = 0L
                                            isPromoApplied = false
                                            promoMessage = "Error: ${e.message}"

                                        } finally {
                                            isApplyingPromo = false
                                        }
                                    }
                                }
                            },
                            enabled = !isApplyingPromo,
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text(
                                text = if (isApplyingPromo) "Checking..." else "Apply",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                promoMessage?.let { message ->
                    Text(
                        text = message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        color = if (isPromoApplied) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Payment Summary",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailsRow(
                        label = "Subtotal:",
                        amount = formatRupiah(paymentInfo.subtotal)
                    )

                    DetailsRow(
                        label = "Tax (2.5%):",
                        amount = formatRupiah(paymentInfo.tax)
                    )

                    DetailsRow(
                        label = "Promo Discount:",
                        amount = formatRupiah(promoDiscount)
                    )

                    DetailsRow(
                        label = "Total Price:",
                        amount = formatRupiah(totalPrice)
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                        thickness = 1.dp
                    )

                    DetailsRow(
                        label = "Discounted Price:",
                        amount = formatRupiah(discountedPrice),
                        isTotal = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            submissionError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
            }

            InsertBooking(
                text = if (isSubmitting) "Processing..." else "Bayar Sekarang",
                onClick = {
                    if (!isSubmitting) {
                        viewModel.submitBooking(
                            context = context,
                            workerId = booking.workerId,
                            bookingDate = LocalDate.parse(booking.bookingDate),
                            startTime = booking.startTime,
                            durationHours = booking.durationHours,
                            negotiatedFare = booking.negotiatedFare,
                            paymentMethod = selectedMethod,
                            finalAmount = discountedPrice,
                            promoId = if (isPromoApplied) appliedPromoId else null,
                            address = booking.address,
                            latitude = booking.latitude,
                            longitude = booking.longitude,
                            photoUri = booking.photoUri?.let { Uri.parse(it) }
                        )
                    }
                },
                enabled = !isSubmitting
            )
        }
    }
}

fun formatRupiah(amount: Long): String {
    return "Rp ${NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(amount)}"
}

@Composable
fun DetailsRow(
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
//@Preview(showBackground = true)
//@Composable
//fun PaymentScreenPreview() {
//    Servis_In_AppTheme {
//        PaymentScreen()
//    }
//}