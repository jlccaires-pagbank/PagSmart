package com.jlccaires.pagsmart.ui.delivery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.jlccaires.pagsmart.domain.model.Address
import com.jlccaires.pagsmart.ui.checkout.CheckoutViewModel
import com.jlccaires.pagsmart.ui.theme.ErrorRed
import com.jlccaires.pagsmart.ui.theme.Gray200
import com.jlccaires.pagsmart.ui.theme.Gray300
import com.jlccaires.pagsmart.ui.theme.Gray50
import com.jlccaires.pagsmart.ui.theme.Gray600
import com.jlccaires.pagsmart.ui.theme.Gray700
import com.jlccaires.pagsmart.ui.theme.Gray800
import com.jlccaires.pagsmart.ui.theme.InfoBlue
import com.jlccaires.pagsmart.ui.theme.InfoBlueLight
import com.jlccaires.pagsmart.ui.theme.PagBankGreen
import org.koin.androidx.compose.koinViewModel

private val BR_STATES = listOf(
    "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA",
    "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN",
    "RS", "RO", "RR", "SC", "SP", "SE", "TO"
)

@Composable
fun DeliveryAddressScreen(
    checkoutViewModel: CheckoutViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    viewModel: DeliveryViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            Surface(color = Color.White, shadowElevation = 2.dp) {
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
                            text = "Endereço de Entrega",
                            style = MaterialTheme.typography.displaySmall,
                            color = Gray800
                        )
                        Text(
                            text = "Selecione onde deseja receber",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray600
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Button(
                    onClick = {
                        val selected = viewModel.getSelectedAddress()
                        if (selected != null) {
                            checkoutViewModel.selectAddress(selected)
                            onContinue()
                        }
                    },
                    enabled = uiState.selectedAddressId != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PagBankGreen,
                        contentColor = Color.White,
                        disabledContainerColor = Gray300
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
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PagBankGreen)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Gray50),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.addresses) { address ->
                    AddressCard(
                        address = address,
                        isSelected = uiState.selectedAddressId == address.id,
                        onClick = { viewModel.selectAddress(address.id) }
                    )
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, Gray300, RoundedCornerShape(12.dp))
                            .clickable { viewModel.toggleAddForm() }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = PagBankGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Adicionar novo endereço",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PagBankGreen
                            )
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = uiState.showAddForm,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        NewAddressForm(
                            form = uiState.form,
                            isLoadingZip = uiState.isLoadingZip,
                            onCancel = { viewModel.toggleAddForm() },
                            onSave = { viewModel.saveAddress() },
                            viewModel = viewModel
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(InfoBlueLight, RoundedCornerShape(12.dp))
                            .border(1.dp, InfoBlue, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "📦", style = MaterialTheme.typography.bodyLarge)
                        Column {
                            Text(
                                text = "Frete grátis para todo o Brasil",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = Color(0xFF1E40AF)
                            )
                            Text(
                                text = "Entrega em até 7 dias úteis após confirmação do pedido.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF3B82F6)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddressCard(
    address: Address,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) PagBankGreen else Color.Transparent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(2.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = PagBankGreen)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = PagBankGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = address.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = Gray800
                    )
                }
                val fullAddress = buildString {
                    append(address.street).append(", ").append(address.number)
                    if (address.complement.isNotBlank()) append(" - ${address.complement}")
                }
                Text(text = fullAddress, style = MaterialTheme.typography.bodyMedium, color = Gray700)
                Text(text = address.neighborhood, style = MaterialTheme.typography.bodyMedium, color = Gray600)
                Text(text = "CEP: ${address.zipCode}", style = MaterialTheme.typography.bodyMedium, color = Gray600)
                Text(text = "${address.city} - ${address.state}", style = MaterialTheme.typography.bodyMedium, color = Gray600)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewAddressForm(
    form: NewAddressForm,
    isLoadingZip: Boolean,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    viewModel: DeliveryViewModel
) {
    var stateDropdownExpanded by remember { mutableStateOf(false) }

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
            Text(
                text = "Novo Endereço",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Gray800
            )

            FormTextField(
                label = "Tipo (ex: Casa, Trabalho)",
                value = form.type,
                onValueChange = { viewModel.updateForm { copy(type = it, typeError = null) } },
                error = form.typeError
            )

            FormTextField(
                label = "CEP",
                value = form.zipCode,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(8)
                    val formatted = if (digits.length > 5) "${digits.take(5)}-${digits.drop(5)}" else digits
                    viewModel.updateForm { copy(zipCode = formatted, zipCodeError = null) }
                    if (digits.length == 8) viewModel.lookupZipCode(digits)
                },
                error = form.zipCodeError,
                keyboardType = KeyboardType.Number,
                trailingContent = {
                    if (isLoadingZip) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = PagBankGreen,
                            strokeWidth = 2.dp
                        )
                    }
                }
            )

            FormTextField(
                label = "Rua",
                value = form.street,
                onValueChange = { viewModel.updateForm { copy(street = it, streetError = null) } },
                error = form.streetError
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FormTextField(
                    label = "Número",
                    value = form.number,
                    onValueChange = { viewModel.updateForm { copy(number = it, numberError = null) } },
                    error = form.numberError,
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                FormTextField(
                    label = "Complemento",
                    value = form.complement,
                    onValueChange = { viewModel.updateForm { copy(complement = it) } },
                    modifier = Modifier.weight(1f)
                )
            }

            FormTextField(
                label = "Bairro",
                value = form.neighborhood,
                onValueChange = { viewModel.updateForm { copy(neighborhood = it, neighborhoodError = null) } },
                error = form.neighborhoodError
            )

            FormTextField(
                label = "Cidade",
                value = form.city,
                onValueChange = { viewModel.updateForm { copy(city = it, cityError = null) } },
                error = form.cityError
            )

            Column {
                Text(
                    text = "Estado",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray700,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                ExposedDropdownMenuBox(
                    expanded = stateDropdownExpanded,
                    onExpandedChange = { stateDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = form.state,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PagBankGreen,
                            unfocusedBorderColor = Gray300,
                            errorBorderColor = ErrorRed
                        ),
                        shape = RoundedCornerShape(8.dp),
                        isError = form.stateError != null
                    )
                    ExposedDropdownMenu(
                        expanded = stateDropdownExpanded,
                        onDismissRequest = { stateDropdownExpanded = false }
                    ) {
                        BR_STATES.forEach { uf ->
                            DropdownMenuItem(
                                text = { Text(uf) },
                                onClick = {
                                    viewModel.updateForm { copy(state = uf, stateError = null) }
                                    stateDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
                if (form.stateError != null) {
                    Text(
                        text = form.stateError,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed,
                        modifier = Modifier.padding(top = 4.dp, start = 8.dp)
                    )
                }
            }

            HorizontalDivider(color = Gray200)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text("Cancelar", color = Gray600)
                }
                Button(
                    onClick = onSave,
                    modifier = Modifier.weight(1f).height(44.dp),
                    enabled = !form.isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = PagBankGreen),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (form.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Salvar",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Gray700,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null,
            trailingIcon = trailingContent,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PagBankGreen,
                unfocusedBorderColor = Gray300,
                errorBorderColor = ErrorRed,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp)
        )
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = ErrorRed,
                modifier = Modifier.padding(top = 4.dp, start = 8.dp)
            )
        }
    }
}
