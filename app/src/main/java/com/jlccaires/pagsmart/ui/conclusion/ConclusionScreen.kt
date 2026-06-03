package com.jlccaires.pagsmart.ui.conclusion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import coil.compose.AsyncImage
import com.jlccaires.pagsmart.ui.checkout.CheckoutViewModel
import com.jlccaires.pagsmart.ui.theme.Gray200
import com.jlccaires.pagsmart.ui.theme.Gray50
import com.jlccaires.pagsmart.ui.theme.Gray600
import com.jlccaires.pagsmart.ui.theme.Gray700
import com.jlccaires.pagsmart.ui.theme.Gray800
import com.jlccaires.pagsmart.ui.theme.InfoBlueLight
import com.jlccaires.pagsmart.ui.theme.PagBankGreen
import com.jlccaires.pagsmart.ui.theme.PagBankGreenDark
import com.jlccaires.pagsmart.ui.theme.SuccessGreen

@Composable
fun ConclusionScreen(
    checkoutViewModel: CheckoutViewModel,
    onBackToHome: () -> Unit,
    viewModel: ConclusionViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val checkoutState by checkoutViewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.placeOrder(checkoutViewModel.state.value)
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Gray50),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(color = PagBankGreen)
                Text(
                    text = "Processando seu pedido...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray600
                )
            }
        }
        return
    }

    val machine = checkoutState.machine ?: return
    val address = checkoutState.selectedAddress ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFECFDF5), Color(0xFFEFF6FF)),
                    start = Offset(0f, 0f),
                    end = Offset(0f, Float.POSITIVE_INFINITY)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Success header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(PagBankGreen, PagBankGreenDark),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, 0f)
                    ),
                    RoundedCornerShape(16.dp)
                )
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val scale = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .scale(scale.value)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = PagBankGreen,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Text(
                    text = "Pedido Confirmado!",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Seu pedido foi realizado com sucesso",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Order number
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Número do pedido",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray600
                )
                Text(
                    text = uiState.orderNumber,
                    style = MaterialTheme.typography.displayLarge,
                    color = Gray800,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Product section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(icon = Icons.Default.ShoppingBag, title = "PRODUTO")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    AsyncImage(
                        model = machine.image,
                        contentDescription = machine.name,
                        modifier = Modifier
                            .size(64.dp)
                            .background(Gray200, RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = machine.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = Gray800
                        )
                        Text(
                            text = "Quantidade: ${checkoutState.quantity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray600
                        )
                    }
                    Text(
                        text = "R$ ${String.format("%.2f", checkoutState.total)}",
                        style = MaterialTheme.typography.displaySmall,
                        color = PagBankGreen
                    )
                }

                HorizontalDivider(color = Gray200)

                SummaryDetailRow("Subtotal", "R$ ${String.format("%.2f", checkoutState.subtotal)}")
                if (checkoutState.discount > 0) {
                    SummaryDetailRow(
                        "Desconto PIX",
                        "-R$ ${String.format("%.2f", checkoutState.discount)}",
                        valueColor = SuccessGreen
                    )
                }
                SummaryDetailRow(
                    "Pagamento",
                    if (checkoutState.paymentMethod is com.jlccaires.pagsmart.domain.model.PaymentMethod.Pix) "PIX" else "Cartão de Crédito"
                )
                SummaryDetailRow("Frete", "GRÁTIS", valueColor = SuccessGreen)
                HorizontalDivider(color = Gray200)
                SummaryDetailRow(
                    "Total",
                    "R$ ${String.format("%.2f", checkoutState.total)}",
                    valueColor = PagBankGreen,
                    valueBold = true
                )
            }
        }

        // Address section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionHeader(icon = Icons.Default.LocationOn, title = "ENDEREÇO DE ENTREGA")
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = address.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Gray800
                )
                val street = buildString {
                    append(address.street).append(", ").append(address.number)
                    if (address.complement.isNotBlank()) append(" - ${address.complement}")
                }
                Text(text = street, style = MaterialTheme.typography.bodyMedium, color = Gray700)
                Text(text = address.neighborhood, style = MaterialTheme.typography.bodyMedium, color = Gray600)
                Text(text = "${address.city} - ${address.state}", style = MaterialTheme.typography.bodyMedium, color = Gray600)
                Text(text = "CEP: ${address.zipCode}", style = MaterialTheme.typography.bodyMedium, color = Gray600)
            }
        }

        // Next steps banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InfoBlueLight, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Próximos passos",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFF1E40AF)
            )
            Text("✓ Pedido registrado com sucesso", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1E40AF))
            Text("✓ Pagamento processado", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1E40AF))
            Text("✓ Entrega em até 7 dias úteis", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1E40AF))
        }

        // Action buttons
        Button(
            onClick = onBackToHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PagBankGreen,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(imageVector = Icons.Default.Home, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text("Voltar para Home", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
        }

        OutlinedButton(
            onClick = { /* placeholder */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Ver Detalhes", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = Gray700)
        }

        // Support footer
        HorizontalDivider(color = Gray200)
        Text(
            text = "Precisa de ajuda? Fale com o suporte",
            style = MaterialTheme.typography.bodySmall,
            color = Gray600,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Gray600, modifier = Modifier.size(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = Gray600
        )
    }
}

@Composable
private fun SummaryDetailRow(
    label: String,
    value: String,
    valueColor: Color = Gray800,
    valueBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Gray600)
        Text(
            text = value,
            style = if (valueBold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            else MaterialTheme.typography.bodyMedium,
            color = valueColor
        )
    }
}
