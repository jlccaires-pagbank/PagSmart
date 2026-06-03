package com.jlccaires.pagsmart.ui.confirmation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.jlccaires.pagsmart.ui.checkout.CheckoutViewModel
import com.jlccaires.pagsmart.ui.machines.MachinesViewModel
import com.jlccaires.pagsmart.ui.theme.Gray100
import com.jlccaires.pagsmart.ui.theme.Gray200
import com.jlccaires.pagsmart.ui.theme.Gray300
import com.jlccaires.pagsmart.ui.theme.Gray50
import com.jlccaires.pagsmart.ui.theme.Gray600
import com.jlccaires.pagsmart.ui.theme.Gray800
import com.jlccaires.pagsmart.ui.theme.PagBankGreen
import com.jlccaires.pagsmart.ui.theme.SuccessGreen

@Composable
fun ProductConfirmationScreen(
    machineId: String,
    checkoutViewModel: CheckoutViewModel,
    machinesViewModel: MachinesViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val checkoutState by checkoutViewModel.state.collectAsState()
    val machinesState by machinesViewModel.uiState.collectAsState()

    // Set the selected machine when screen loads
    LaunchedEffect(machineId) {
        val machines = (machinesState as? com.jlccaires.pagsmart.ui.machines.MachinesUiState.Success)?.machines
        val machine = machines?.find { it.id == machineId }
        if (machine != null && checkoutState.machine?.id != machineId) {
            checkoutViewModel.selectMachine(machine)
        }
    }

    val state = checkoutState
    val machine = state.machine

    if (machine == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Carregando...", color = Gray600)
        }
        return
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Gray800
                        )
                    }
                    Column {
                        Text(
                            text = "Confirmação do Pedido",
                            style = MaterialTheme.typography.displaySmall,
                            color = Gray800
                        )
                        Text(
                            text = "Revise seu pedido antes de continuar",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray600
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray600
                        )
                        Text(
                            text = "R$ ${String.format("%.2f", state.total)}",
                            style = MaterialTheme.typography.displayMedium,
                            color = PagBankGreen
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = onContinue,
                        modifier = Modifier
                            .widthIn(min = 140.dp)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PagBankGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Continuar",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Gray50),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Product card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AsyncImage(
                            model = machine.image,
                            contentDescription = machine.name,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Gray100),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = machine.name,
                                style = MaterialTheme.typography.displaySmall,
                                color = Gray800
                            )
                            Text(
                                text = "Taxa: ${machine.taxRate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Gray600
                            )
                            Text(
                                text = "R$ ${String.format("%.2f", machine.price)}",
                                style = MaterialTheme.typography.displayMedium,
                                color = PagBankGreen,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            // Quantity
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Quantidade",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Gray800
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { checkoutViewModel.decrementQuantity() },
                                enabled = state.quantity > 1,
                                modifier = Modifier
                                    .size(40.dp)
                                    .border(1.dp, Gray300, RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Diminuir",
                                    tint = if (state.quantity > 1) Gray800 else Gray300
                                )
                            }
                            Text(
                                text = state.quantity.toString(),
                                style = MaterialTheme.typography.displayMedium,
                                modifier = Modifier
                                    .widthIn(min = 64.dp)
                                    .padding(horizontal = 16.dp),
                                textAlign = TextAlign.Center,
                                color = Gray800
                            )
                            IconButton(
                                onClick = { checkoutViewModel.incrementQuantity() },
                                enabled = state.quantity < 10,
                                modifier = Modifier
                                    .size(40.dp)
                                    .border(1.dp, Gray300, RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Aumentar",
                                    tint = if (state.quantity < 10) Gray800 else Gray300
                                )
                            }
                        }
                    }
                }
            }

            // Payment method
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Forma de Pagamento",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Gray800
                        )
                        PaymentOptionCard(
                            icon = Icons.Default.CreditCard,
                            title = "Cartão de Crédito",
                            subtitle = "${machine.installments}x de R$ ${String.format("%.2f", machine.installmentPrice)}",
                            isSelected = state.paymentMethod is com.jlccaires.pagsmart.domain.model.PaymentMethod.Credit,
                            onClick = { checkoutViewModel.selectPaymentMethod(com.jlccaires.pagsmart.domain.model.PaymentMethod.Credit) }
                        )
                        PaymentOptionCard(
                            icon = Icons.Default.Bolt,
                            title = "PIX",
                            subtitle = "5% de desconto à vista",
                            isSelected = state.paymentMethod is com.jlccaires.pagsmart.domain.model.PaymentMethod.Pix,
                            onClick = { checkoutViewModel.selectPaymentMethod(com.jlccaires.pagsmart.domain.model.PaymentMethod.Pix) }
                        )
                    }
                }
            }

            // Order summary
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Resumo do Pedido",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Gray800,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        SummaryRow(label = "Subtotal", value = "R$ ${String.format("%.2f", state.subtotal)}")
                        if (state.discount > 0) {
                            SummaryRow(
                                label = "Desconto (PIX 5%)",
                                value = "-R$ ${String.format("%.2f", state.discount)}",
                                valueColor = SuccessGreen
                            )
                        }
                        SummaryRow(label = "Frete", value = "GRÁTIS", valueColor = SuccessGreen)

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = Gray200
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Gray800
                            )
                            Text(
                                text = "R$ ${String.format("%.2f", state.total)}",
                                style = MaterialTheme.typography.displayMedium,
                                color = PagBankGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) PagBankGreen else Color.Transparent

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = PagBankGreen)
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Gray600,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Gray800
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray600
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = Gray800
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Gray600
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor
        )
    }
}
