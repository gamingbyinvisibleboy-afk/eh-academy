package com.ethicalhacking.feature.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun ShopScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: ShopViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    ShopScreenContent(state = state, onBack = onBack, onBuy = vm::buy, modifier = modifier)
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.SHOP".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreenContent(
    state: ShopState,
    onBack: () -> Unit,
    onBuy: (ShopItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.stableId("SCREEN.SHOP"),
        topBar = {
            TopAppBar(
                title = { Text("Shop", fontWeight = FontWeight.Bold, color = Color(0xFFFF9500)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFFFF9500)) } },
                actions = {
                    Text("${state.totalXp} XP", color = Color(0xFF00FF88), fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 16.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf("protection", "boost", "cosmetic").forEach { cat ->
                val catItems = state.items.filter { it.category == cat }
                if (catItems.isNotEmpty()) {
                    item {
                        Text(
                            cat.replaceFirstChar { it.uppercase() },
                            color = Color(0xFF8892B0),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        )
                    }
                    items(catItems) { item ->
                        ShopItemCard(
                            item = item,
                            canAfford = state.totalXp >= item.costXp,
                            owned = item.id in state.ownedItemIds,
                            onBuy = { onBuy(item) },
                        )
                    }
                }
            }
        }

        // Purchase result snackbar
        state.purchaseResult?.let { result ->
            LaunchedEffect(result) {
                // TODO: show snackbar, then vm.clearResult()
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItem,
    canAfford: Boolean,
    owned: Boolean,
    onBuy: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp))
            .clickable(enabled = canAfford && !owned, onClick = onBuy)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(item.icon, fontSize = 28.sp, modifier = Modifier.padding(end = 14.dp))
        Column(Modifier.weight(1f)) {
            Text(item.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(item.description, color = Color(0xFF8892B0), fontSize = 11.sp, maxLines = 2)
        }
        Spacer(Modifier.width(12.dp))
        if (owned) {
            Text("Owned", color = Color(0xFF00FF88), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        } else {
            Button(
                onClick = onBuy,
                enabled = canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF9500),
                    disabledContainerColor = Color(0xFF233554),
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text("${item.costXp} XP", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
