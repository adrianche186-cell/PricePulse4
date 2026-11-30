package com.adrian.pricepulse.ui.home

import com.adrian.pricepulse.ui.theme.tr
import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Switch
import androidx.compose.material3.RadioButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.adrian.pricepulse.R
import com.adrian.pricepulse.ui.compare.CompareScreen
import com.adrian.pricepulse.ui.history.ProductHistoryScreen
import com.adrian.pricepulse.ui.theme.PP_Danger
import com.adrian.pricepulse.ui.theme.PP_DarkBorder
import com.adrian.pricepulse.ui.theme.PP_LightBorder
import com.adrian.pricepulse.ui.theme.PP_Text2
import com.adrian.pricepulse.ui.theme.PP_Text2Dark
import kotlinx.coroutines.flow.collectLatest

private val CardShape = RoundedCornerShape(16.dp)
private val ThumbShape = RoundedCornerShape(12.dp)

private val PriceDownColor = Color(0xFF22C55E)
private val PriceUpColor = Color(0xFFEF4444)

private val IntervalOptions = listOf(1, 3, 6, 9, 12)

@Composable
fun HomeScreen(
    initialHistoryProductId: Long = 0L,
    onHistoryIntentConsumed: () -> Unit = {},
    sharedUrl: String? = null,
    onSharedUrlConsumed: () -> Unit = {},
    vm: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedHistoryProductId by remember { mutableLongStateOf(0L) }
    var selectedCompareProductId by remember { mutableLongStateOf(0L) }

    val products by vm.products.collectAsState()
    val sortType by vm.sortType.collectAsState()
    val groups by vm.groups.collectAsState()
    val selectedGroup by vm.selectedGroup.collectAsState()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
        onResult = { uri -> if (uri != null) vm.exportCsv(uri) }
    )
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> if (uri != null) vm.importLinks(uri) }
    )

    val borderColor = PP_DarkBorder
    val subTextColor = PP_Text2Dark

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(Unit) {
        vm.message.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(initialHistoryProductId) {
        if (initialHistoryProductId > 0L) {
            selectedHistoryProductId = initialHistoryProductId
            onHistoryIntentConsumed()
        }
    }

    // "Share" din browser/aplicatii de magazin -> produs nou
    if (!sharedUrl.isNullOrBlank()) {
        AlertDialog(onDismissRequest = onSharedUrlConsumed,
            title = { Text(tr("Add shared product?", "Adaugi produsul distribuit?")) },
            text = { Text(sharedUrl, maxLines = 4, overflow = TextOverflow.Ellipsis) },
            confirmButton = { TextButton(onClick = { vm.addUrl(sharedUrl); onSharedUrlConsumed() }) { Text(tr("Add", "Adaugă")) } },
            dismissButton = { TextButton(onClick = onSharedUrlConsumed) { Text(tr("Cancel", "Anulează")) } })
    }

    // Back de sistem inchide sub-ecranul, nu aplicatia
    BackHandler(enabled = selectedCompareProductId > 0L || selectedHistoryProductId > 0L) {
        selectedCompareProductId = 0L
        selectedHistoryProductId = 0L
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            selectedCompareProductId > 0L -> {
                CompareScreen(
                    productId = selectedCompareProductId,
                    onBack = { selectedCompareProductId = 0L }
                )
            }

            selectedHistoryProductId > 0L -> {
                HistoryHost(
                    productId = selectedHistoryProductId,
                    onBack = { selectedHistoryProductId = 0L }
                )
            }

            else -> {
                HomeContent(
                    products = products,
                    sortType = sortType,
                    groups = groups,
                    selectedGroup = selectedGroup,
                    onGroupSelect = { vm.selectGroup(it) },
                    onExport = { exportLauncher.launch("pricepulse_history.csv") },
                    onImport = { importLauncher.launch(arrayOf("*/*")) },
                    onSaveSettings = { id, target, percent, group ->
                        vm.saveSettings(id, target, percent, group)
                    },
                    borderColor = borderColor,
                    subTextColor = subTextColor,
                    onAdd = { vm.addUrl(it) },
                    onSortChange = { vm.setSortType(it) },
                    onCheckAll = { vm.checkNowAll() },
                    onOpenUrl = { productUrl ->
                        context.startActivity(Intent(Intent.ACTION_VIEW, productUrl.toUri()))
                    },
                    onDelete = { id -> vm.delete(id) },
                    onIntervalChange = { id, hours -> vm.updateInterval(id, hours) },
                    onNow = { id -> vm.checkNow(id) },
                    onHistory = { id -> selectedHistoryProductId = id },
                    onCompare = { id -> selectedCompareProductId = id }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

@Composable
private fun HistoryHost(
    productId: Long,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_3), tint = MaterialTheme.colorScheme.onBackground)
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            ProductHistoryScreen(productId = productId)
        }
    }
}

@Composable
private fun HomeContent(
    products: List<UiProduct>,
    sortType: SortType,
    groups: List<String>,
    selectedGroup: String?,
    onGroupSelect: (String?) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onSaveSettings: (Long, String, String, String) -> Unit,
    borderColor: Color,
    subTextColor: Color,
    onAdd: (String) -> Unit,
    onSortChange: (SortType) -> Unit,
    onCheckAll: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDelete: (Long) -> Unit,
    onIntervalChange: (Long, Int) -> Unit,
    onNow: (Long) -> Unit,
    onHistory: (Long) -> Unit,
    onCompare: (Long) -> Unit
) {
    // textul din camp tinut local: nu mai recompune tot ecranul la fiecare tasta
    var url by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var currencyFilter by remember { mutableStateOf("") }
    var storeFilter by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf(0) }
    var minPrice by remember { mutableStateOf("") }
    var maxPrice by remember { mutableStateOf("") }
    val visibleProducts = products.filter { (query.isBlank() || (it.title + " " + it.url).contains(query, true)) && (currencyFilter.isBlank() || it.currency == currencyFilter) &&
        (storeFilter.isBlank() || runCatching { java.net.URI(it.url).host.orEmpty() }.getOrDefault("").contains(storeFilter, true)) &&
        (when(statusFilter) { 1 -> it.inStock; 2 -> !it.inStock; 3 -> it.priceDrop == true; 4 -> it.priceDrop == false; 5 -> it.targetReached; else -> true }) &&
        (minPrice.toDoubleOrNull()?.let { n -> currencyFilter.isNotBlank() && (it.currentPriceRaw ?: -1) / 100.0 >= n } ?: true) &&
        (maxPrice.toDoubleOrNull()?.let { n -> currencyFilter.isNotBlank() && it.currentPriceRaw != null && it.currentPriceRaw / 100.0 <= n } ?: true) }


    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            HeaderSection(onCheckAll = onCheckAll, onExport = onExport, onImport = onImport)
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

        item(key = "summary") {
            Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_0)); Text(products.size.toString(), style = MaterialTheme.typography.headlineLarge) }
                    Column { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_1)); Text(products.count { it.priceDrop == true }.toString(), style = MaterialTheme.typography.headlineLarge) }
                }
            }
        }
        item(key = "add") {
            AddSection(
                url = url,
                onUrlChange = { url = it },
                borderColor = borderColor,
                onAdd = {
                    val clean = url.trim()
                    if (clean.isNotEmpty()) {
                        onAdd(clean)
                        url = ""
                    }
                }
            )
        }

        if (groups.isNotEmpty()) {
            item(key = "groups") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedGroup == null,
                            onClick = { onGroupSelect(null) },
                            label = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_4)) }
                        )
                    }
                    items(groups) { g ->
                        FilterChip(
                            selected = selectedGroup == g,
                            onClick = { onGroupSelect(if (selectedGroup == g) null else g) },
                            label = { Text(g) }
                        )
                    }
                }
            }
        }

        item(key = "search") {
            var expanded by remember { mutableStateOf(false) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text(tr("Search products…", "Caută produse…")) }, modifier = Modifier.weight(1f), singleLine = true)
                IconButton(onClick = { expanded = !expanded }) { Icon(Icons.Default.Settings, contentDescription = tr("Filters", "Filtre"), tint = MaterialTheme.colorScheme.primary) }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("") + products.map { it.currency }.distinct()) { c -> FilterChip(selected = currencyFilter == c, onClick = { currencyFilter = c; minPrice = ""; maxPrice = "" }, label = { Text(if (c.isBlank()) tr("All", "Toate") else c) }) }
            }

            if (expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(storeFilter, { storeFilter = it }, label = { Text(tr("Store", "Magazin")) }, modifier = Modifier.fillMaxWidth())
                    if (currencyFilter.isNotBlank() && currencyFilter != "XXX") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(minPrice, { minPrice = it.replace(',', '.') }, label = { Text("Min") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(maxPrice, { maxPrice = it.replace(',', '.') }, label = { Text("Max") }, modifier = Modifier.weight(1f))
                        }
                    }
                    val statuses = listOf(tr("All", "Toate"), tr("In stock", "În stoc"), tr("Out of stock", "Stoc epuizat"), tr("Price down", "Preț în scădere"), tr("Price up", "Preț în creștere"), tr("Target reached", "Țintă atinsă"))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) { items(statuses.size) { i -> FilterChip(selected = statusFilter == i, onClick = { statusFilter = i }, label = { Text(statuses[i]) }) } }
                    TextButton(onClick = { query = ""; currencyFilter = ""; storeFilter = ""; statusFilter = 0; minPrice = ""; maxPrice = "" }) { Text(tr("Reset filters", "Resetează filtrele")) }
                }
            }
        }
        item(key = "title") {
            TitleRow(
                count = visibleProducts.size,
                totalText = basketTotal(products, selectedGroup),
                sortType = sortType,
                subTextColor = subTextColor,
                onSortChange = onSortChange
            )
        }

        if (products.isEmpty()) {
            item(key = "empty") {
                EmptyState(borderColor = borderColor, subTextColor = subTextColor)
            }
        } else {
            items(visibleProducts, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    borderColor = borderColor,
                    subTextColor = subTextColor,
                    onOpenUrl = { onOpenUrl(product.url) },
                    onDelete = { onDelete(product.id) },
                    onIntervalChange = { hours -> onIntervalChange(product.id, hours) },
                    onNow = { onNow(product.id) },
                    onHistory = { onHistory(product.id) },
                    onCompare = { onCompare(product.id) },
                    onSaveSettings = { target, percent, group ->
                        onSaveSettings(product.id, target, percent, group)
                    }
                )
            }
        }
    }
}

}

/** Totalul "cosului" (suma preturilor curente) cand e selectat un grup; doar daca moneda e aceeasi. */
private fun basketTotal(products: List<UiProduct>, selectedGroup: String?): String? {
    if (selectedGroup == null) return null
    val priced = products.filter { it.currentPriceRaw != null }
    if (priced.isEmpty()) return null
    val currency = priced.first().currency
    if (currency == "XXX") return null
    if (priced.any { it.currency != currency }) return null
    val total = priced.sumOf { it.currentPriceRaw ?: 0L }
    return String.format("%.2f %s", total / 100.0, currency)
}

@Composable
private fun HeaderSection(
    onCheckAll: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    if (settingsOpen) AppSettingsDialog(onDismiss = { settingsOpen = false }, onExport = onExport, onImport = onImport)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        com.adrian.pricepulse.ui.theme.MiniPulse(Modifier.width(58.dp).height(36.dp))
        Spacer(Modifier.width(2.dp))

        Text(
            text = "PricePulse",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )

        IconButton(onClick = onCheckAll) {
            Icon(Icons.Default.Refresh, contentDescription = androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_6), tint = MaterialTheme.colorScheme.onBackground)
        }

        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_7), tint = MaterialTheme.colorScheme.onBackground)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text(tr("Settings", "Setări")) }, onClick = { menuOpen = false; settingsOpen = true })

                DropdownMenuItem(
                    text = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_8)) },
                    onClick = { menuOpen = false; onExport() }
                )
                DropdownMenuItem(
                    text = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_9)) },
                    onClick = { menuOpen = false; onImport() }
                )
            }
        }
    }
}

@Composable
private fun AddSection(
    url: String,
    onUrlChange: (String) -> Unit,
    borderColor: Color,
    onAdd: () -> Unit
) {
    val clipboard = LocalClipboardManager.current

    Card(
        shape = CardShape,
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = url,
                onValueChange = onUrlChange,
                placeholder = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_10)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onAdd() }),
                trailingIcon = {
                    IconButton(onClick = {
                        clipboard.getText()?.text?.trim()?.takeIf { it.isNotEmpty() }
                            ?.let(onUrlChange)
                    }) {
                        Icon(Icons.Default.ContentPaste, contentDescription = androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_11))
                    }
                }
            )

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onAdd,
                enabled = url.isNotBlank(),
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_12), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TitleRow(
    count: Int,
    totalText: String?,
    sortType: SortType,
    subTextColor: Color,
    onSortChange: (SortType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_2),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = tr(if (count == 1) "1 product" else "$count products", if (count == 1) "1 produs" else "$count produse") +
                    (totalText?.let { " · Total $it" } ?: ""),
                style = MaterialTheme.typography.bodyMedium,
                color = subTextColor
            )
        }

        Box {
            TextButton(onClick = { expanded = true }) {
                Icon(
                    Icons.AutoMirrored.Filled.Sort,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(sortShortLabel(sortType), fontWeight = FontWeight.SemiBold)
            }

            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                SortType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(sortLabel(type)) },
                        onClick = {
                            expanded = false
                            onSortChange(type)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(
    borderColor: Color,
    subTextColor: Color
) {
    Card(
        shape = CardShape,
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_13),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_14),
                style = MaterialTheme.typography.bodyMedium,
                color = subTextColor
            )
        }
    }
}

@Composable
private fun ProductCard(
    product: UiProduct,
    borderColor: Color,
    subTextColor: Color,
    onOpenUrl: () -> Unit,
    onDelete: () -> Unit,
    onIntervalChange: (Int) -> Unit,
    onNow: () -> Unit,
    onHistory: () -> Unit,
    onCompare: () -> Unit,
    onSaveSettings: (String, String, String) -> Unit
) {
    val adaptiveVm: HomeViewModel = viewModel()
    val changeColor = when (product.priceDrop) {
        true -> PriceDownColor
        false -> PriceUpColor
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    if (showSettings) {
        SettingsDialog(
            product = product,
            onDismiss = { showSettings = false },
            onSave = { target, percent, group ->
                showSettings = false
                onSaveSettings(target, percent, group)
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_15)) },
            text = { Text(tr("\"${product.title}\" and its price history will be removed.", "Produsul \"${product.title}\" și istoricul vor fi șterse.")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_16), color = PP_Danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_17)) }
            }
        )
    }

    Card(
        shape = CardShape,
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onHistory) // tap pe card = istoric
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Thumbnail(
                    imageUrl = product.imageUrl,
                    borderColor = borderColor,
                    title = product.title
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(runCatching { java.net.URI(product.url).host?.removePrefix("www.") }.getOrNull() ?: "", style = MaterialTheme.typography.labelSmall, color = subTextColor)
                    Text(
                        text = product.title,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = product.currentPrice,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        product.priceConfidence?.let { score ->
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Default.VerifiedUser, contentDescription = tr("Price confidence", "Încredere în preț"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                            Text("$score/100", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    product.priceChangeText?.let { change ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = changeColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = change,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = changeColor,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    product.oldPrice?.let { old ->
                        Text(
                            text = tr("was $old", "anterior $old"),
                            style = MaterialTheme.typography.bodySmall,
                            color = subTextColor,
                            maxLines = 1
                        )
                    }

                    val hasBadges = product.lowestEver || product.targetText != null ||
                        !product.inStock || !product.groupName.isNullOrBlank()
                    if (hasBadges) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (!product.inStock) {
                                item { StatusPill(tr("Out of stock", "Stoc epuizat"), PP_Danger) }
                            }
                            if (product.lowestEver) {
                                item { StatusPill(tr("Lowest price", "Preț minim"), PriceDownColor) }
                            }
                            product.targetText?.let { t ->
                                item {
                                    if (product.targetReached) {
                                        StatusPill(tr("Target hit", "Țintă atinsă"), MaterialTheme.colorScheme.primary)
                                    } else {
                                        StatusPill(tr("Target $t", "Țintă $t"), subTextColor)
                                    }
                                }
                            }
                            product.groupName?.takeIf { it.isNotBlank() }?.let { g ->
                                item { StatusPill(g, subTextColor) }
                            }
                        }
                    }
                }

                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_35))
                    }

                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_18)) },
                            onClick = { menuOpen = false; onOpenUrl() }
                        )
                        if (product.hasCompareResults) {
                            DropdownMenuItem(
                                text = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_19)) },
                                onClick = { menuOpen = false; onCompare() }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_20)) },
                            onClick = { menuOpen = false; onNow() }
                        )
                        DropdownMenuItem(
                            text = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_21)) },
                            onClick = { menuOpen = false; showSettings = true }
                        )

                        DropdownMenuItem(
                            text = { Text(tr("Adaptive checks", "Verificare adaptivă")) },
                            trailingIcon = { Switch(checked = product.adaptive, onCheckedChange = { adaptiveVm.setAdaptive(product.id, it) }) },
                            onClick = { adaptiveVm.setAdaptive(product.id, !product.adaptive) }
                        )
                        HorizontalDivider()

                        IntervalOptions.forEach { h ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = tr("Check every $h h", "Verifică la $h ore"),
                                        fontWeight = if (h == product.checkIntervalHours) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = { menuOpen = false; onIntervalChange(h) }
                            )
                        }

                        HorizontalDivider()

                        DropdownMenuItem(
                            text = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_16), color = PP_Danger) },
                            onClick = { menuOpen = false; confirmDelete = true }
                        )
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (product.countdownText.contains(':')) tr("Check in", "Verificare în") + " ${product.countdownText}" else product.countdownText, style = MaterialTheme.typography.labelSmall, color = subTextColor)
                Text(tr("Every ${product.checkIntervalHours}h", "La ${product.checkIntervalHours} ore"), style = MaterialTheme.typography.labelSmall, color = subTextColor)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onOpenUrl, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text(tr("Open store", "Deschide"), maxLines = 1) }
                Button(onClick = onCompare, enabled = product.url.isNotBlank(), modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text(tr("Compare", "Compară"), maxLines = 1) }
            }
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SettingsDialog(
    product: UiProduct,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var target by remember { mutableStateOf(product.targetInput) }
    var percent by remember { mutableStateOf(product.notifyDropPercent.toString()) }
    var group by remember { mutableStateOf(product.groupName.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_22)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text(tr("Target price (${product.currency})", "Preț țintă (${product.currency})")) },
                    placeholder = { Text(tr("e.g. 2999.00", "ex. 2999,00")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = percent,
                    onValueChange = { percent = it.filter(Char::isDigit).take(2) },
                    label = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_33)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = group,
                    onValueChange = { group = it.take(24) },
                    label = { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_34)) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(target, percent, group) }) { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_23)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(androidx.compose.ui.res.stringResource(com.adrian.pricepulse.R.string.ui_17)) }
        }
    )
}

@Composable
private fun Thumbnail(
    imageUrl: String?,
    borderColor: Color,
    title: String
) {
    Surface(
        shape = ThumbShape,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.size(66.dp)
    ) {
        if (imageUrl.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun sortLabel(type: SortType): String {
    return when (type) {
        SortType.RECENTLY_ADDED -> tr("Recently added", "Adăugate recent")
        SortType.NEXT_CHECK -> tr("Next check", "Următoarea verificare")
        SortType.LATEST_CHECK -> tr("Latest check", "Ultima verificare")
        SortType.BIGGEST_DROP -> tr("Biggest drop", "Cea mai mare scădere")
        SortType.BIGGEST_INCREASE -> tr("Biggest increase", "Cea mai mare creștere")
    }
}

@Composable
private fun sortShortLabel(type: SortType): String {
    return when (type) {
        SortType.RECENTLY_ADDED -> tr("Recent", "Recent")
        SortType.NEXT_CHECK -> tr("Next", "Următoarea")
        SortType.LATEST_CHECK -> tr("Latest", "Ultima")
        SortType.BIGGEST_DROP -> tr("Drop", "Scădere")
        SortType.BIGGEST_INCREASE -> tr("Rise", "Creștere")
    }
}
@Composable
private fun AppSettingsDialog(onDismiss: () -> Unit, onExport: () -> Unit, onImport: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = ctx.getSharedPreferences("ui", android.content.Context.MODE_PRIVATE)
    val language = prefs.getString("language", "ro") ?: "ro"
    val locked = prefs.getBoolean("lock", false)
    var alerts by remember { mutableStateOf(prefs.getBoolean("notifications", true)) }
    var activityContext: android.content.Context? = ctx
    while (activityContext is android.content.ContextWrapper && activityContext !is com.adrian.pricepulse.MainActivity) {
        val next = activityContext.baseContext
        if (next === activityContext) break
        activityContext = next
    }
    val activity = activityContext as? com.adrian.pricepulse.MainActivity
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Settings", "Setări")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr("App language", "Limba aplicației"), fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = language == "ro", onClick = { if (language != "ro") { onDismiss(); activity?.setAppLanguage("ro") } })
                    Text("Română")
                    RadioButton(selected = language == "en", onClick = { if (language != "en") { onDismiss(); activity?.setAppLanguage("en") } })
                    Text("English")
                }
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Biometric lock", "Blocare biometrică"))
                        Text(if (locked) tr("Enabled", "Activată") else tr("Disabled", "Dezactivată"), style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(checked = locked, onCheckedChange = { onDismiss(); activity?.toggleLock() })
                }
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Notifications", "Notificări"), modifier = Modifier.weight(1f))
                    Switch(checked = alerts, onCheckedChange = { alerts = it; prefs.edit().putBoolean("notifications", it).apply() })
                }
                TextButton(onClick = {
                    ctx.startActivity(Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, ctx.packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }) { Text(tr("Android notification settings", "Setări notificări Android")) }
                HorizontalDivider()
                TextButton(onClick = { onDismiss(); onExport() }) { Text(tr("Export history (CSV)", "Exportă istoricul (CSV)")) }
                TextButton(onClick = { onDismiss(); onImport() }) { Text(tr("Import links", "Importă linkuri")) }
                HorizontalDivider()
                Text(tr("About PricePulse", "Despre PricePulse"), fontWeight = FontWeight.Bold)
                Text("3.1.2", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Close", "Închide")) } }
    )
}
