package com.jlccaires.pagsmart.ui.machines

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.jlccaires.pagsmart.domain.model.Machine
import com.jlccaires.pagsmart.ui.theme.Gray100
import com.jlccaires.pagsmart.ui.theme.Gray50
import com.jlccaires.pagsmart.ui.theme.Gray600
import com.jlccaires.pagsmart.ui.theme.Gray700
import com.jlccaires.pagsmart.ui.theme.Gray800
import com.jlccaires.pagsmart.ui.theme.PagBankGreen
import com.jlccaires.pagsmart.ui.theme.SuccessGreenLight
import org.koin.androidx.compose.koinViewModel

@Composable
fun MachinesListScreen(
    onProductSelected: (String) -> Unit,
    viewModel: MachinesViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Gray50)
    ) {
        when (val state = uiState) {
            is MachinesUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = PagBankGreen
                )
            }

            is MachinesUiState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray600
                    )
                    Button(
                        onClick = { viewModel.loadMachines() },
                        colors = ButtonDefaults.buttonColors(containerColor = PagBankGreen)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text("Tentar novamente")
                    }
                }
            }

            is MachinesUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier.padding(bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Escolha sua maquininha",
                                style = MaterialTheme.typography.displayMedium,
                                color = Gray800
                            )
                            Text(
                                text = "Encontre a maquininha perfeita para o seu negócio",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Gray600
                            )
                        }
                    }

                    items(state.machines) { machine ->
                        ProductCard(
                            machine = machine,
                            onBuyClick = { onProductSelected(machine.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    machine: Machine,
    onBuyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Product image
            AsyncImage(
                model = machine.image,
                contentDescription = machine.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Gray100),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = machine.name,
                    style = MaterialTheme.typography.displaySmall,
                    color = Gray800
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "R$ ${String.format("%.2f", machine.price)}",
                        style = MaterialTheme.typography.displayMedium,
                        color = PagBankGreen
                    )
                    Text(
                        text = "ou ${machine.installments}x de R$ ${String.format("%.2f", machine.installmentPrice)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray600
                    )
                }

                // Tax badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SuccessGreenLight, RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Percent,
                        contentDescription = null,
                        tint = PagBankGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Taxa a partir de ${machine.taxRate}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray700
                    )
                }

                // Features
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    machine.features.forEach { feature ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(PagBankGreen, CircleShape)
                            )
                            Text(
                                text = feature,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Gray600
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onBuyClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PagBankGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Comprar agora",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }
        }
    }
}
