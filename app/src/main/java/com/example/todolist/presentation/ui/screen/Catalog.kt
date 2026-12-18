package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.todolist.R
import com.example.todolist.presentation.ui.component.Heading
import com.example.todolist.ui.theme.Slate

data class Product(val title: String, val description: String, val image: Int)

val goods = listOf(
    Product("Бинт стерильный", "Рулон в индивидуальной упаковке", R.drawable.bandage),
    Product("Пластырь", "Коробка из 20 полосок", R.drawable.patch),
    Product("Маски", "Пачка из 10 масок", R.drawable.mask),
    Product("Салфетки", "Пакет из 30 салфеток", R.drawable.wipes),
    Product("Термометр", "Один прибор в футляре", R.drawable.meter),
    Product("Ватные диски", "Туба из 80 дисков", R.drawable.cotton),
    Product("Мыло", "Флакон с дозатором, 250 мл", R.drawable.soap),
    Product("Марля", "Отрез длиной 3 метра", R.drawable.gauze),
    Product("Контейнер", "Пластиковый бокс, 500 мл", R.drawable.box)
)

@Composable
fun Catalog(back: () -> Unit) {
    Column {
        Heading("Каталог", back)
        LazyColumn(Modifier.testTag("goods"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(goods) { product ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(product.image), null, Modifier.size(58.dp))
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(product.title, style = MaterialTheme.typography.titleMedium)
                            Text(product.description, color = Slate, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
