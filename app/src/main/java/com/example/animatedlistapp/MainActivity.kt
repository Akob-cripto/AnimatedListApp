package com.example.animatedlistapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.animatedlistapp.ui.theme.AnimatedListAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AnimatedListAppTheme {
                val allItems = remember {
                    listOf(
                        "Akob",
                        "Petya",
                        "Gavriil",
                        "Anna",
                        "David",
                        "Mariam",
                        "Kotlin",
                        "Compose",
                        "Android",
                        "Room"
                    )
                }


                var displayedItems by remember{
                    mutableStateOf(allItems.take(4))
                }

                ListAnimatedItemsExample(
                    displayedItems,

                    onAddItem = {
                        val nextItem = allItems.firstOrNull { item ->
                            item !in displayedItems
                        }

                        if (nextItem != null) {
                            displayedItems = displayedItems + nextItem
                        }
                    },

                    onRemoveItem = {
                        if(displayedItems.isNotEmpty()){
                            displayedItems = displayedItems.dropLast(1)
                        }
                    },
                    resetOrder = {
                        displayedItems = displayedItems.sortedBy{ item ->
                            allItems.indexOf(item)
                        }
                    },

                    onSortAlphabetically = {
                        displayedItems = displayedItems.sorted()
                    },

                    onSortByLength = {
                        displayedItems = displayedItems.sortedBy{item ->
                            item.length
                        }
                    }

                )

            }
        }
    }
}

@Composable
fun ListAnimatedItems(
    items: List<String>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(
            items = items,
            key = { item -> item }
        ) { item ->
            ListItem(
                headlineContent = {
                    Text(item)
                },
                modifier = Modifier
                    .animateItem()
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun ListAnimatedItemsExample(
    data: List<String>,
    modifier: Modifier = Modifier,
    onAddItem: () -> Unit = {},
    onRemoveItem: () -> Unit = {},
    resetOrder: () -> Unit = {},
    onSortAlphabetically: () -> Unit = {},
    onSortByLength: () -> Unit = {},
) {
    val canAddItem = data.size < 10
    val canRemoveItem = data.isNotEmpty()

    Scaffold(modifier) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            AddRemoveButtons(
                canAddItem = canAddItem,
                canRemoveItem = canRemoveItem,
                onAddItem = onAddItem,
                onRemoveItem = onRemoveItem
            )

            OrderButtons(
                resetOrder = resetOrder,
                orderAlphabetically = onSortAlphabetically,
                orderByLength = onSortByLength
            )

            ListAnimatedItems(
                items = data,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AddRemoveButtons(
    canAddItem: Boolean,
    canRemoveItem: Boolean,
    onAddItem: () -> Unit,
    onRemoveItem: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Button(
            enabled = canAddItem,
            onClick = onAddItem
        ) {
            Text("Add Item")
        }

        Spacer(modifier = Modifier.width(16.dp))

        Button(
            enabled = canRemoveItem,
            onClick = onRemoveItem
        ) {
            Text("Delete Item")
        }
    }
}

@Composable
private fun OrderButtons(
    resetOrder: () -> Unit,
    orderAlphabetically: () -> Unit,
    orderByLength: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        var selectedIndex by remember { mutableIntStateOf(0) }
        val options = listOf("Reset", "Alphabetical", "Length")

        SingleChoiceSegmentedButtonRow {
            options.forEachIndexed { index, label ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size
                    ),
                    selected = index == selectedIndex,
                    onClick = {
                        selectedIndex = index
                        Log.d("AnimatedOrderedList", "selectedIndex: $selectedIndex")

                        when (label) {
                            "Reset" -> resetOrder()
                            "Alphabetical" -> orderAlphabetically()
                            "Length" -> orderByLength()
                        }
                    }
                ) {
                    Text(label)
                }
            }
        }
    }
}