package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme

private val AppBackground = Color(0xFFF6F7FB)
private val GradientStart = Color(0xFF6A11CB)
private val GradientEnd = Color(0xFF2575FC)

class MainActivity : ComponentActivity() {
    private val viewModel: HabitViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsState()
                HabitTrackerScreen(
                    uiState = uiState,
                    onEvent = viewModel::onEvent
                )
            }
        }
    }
}

@Composable
fun HabitTrackerScreen(
    uiState: HabitUiState,
    onEvent: (HabitEvent) -> Unit
) {
    Scaffold(
        containerColor = AppBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Заголовок
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Трекер привычек Умара",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1A1C29)
                    )
                    Text(
                        text = "Каждый шаг важен",
                        fontSize = 14.sp,
                        color = Color(0xFF6E7191)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(GradientStart, GradientEnd))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "✨", fontSize = 20.sp)
                }
            }

            // Градиентная карточка прогресса
            HeroProgressCard(
                completed = uiState.completedCount,
                total = uiState.totalCount,
                progress = uiState.progress,
                percent = uiState.progressPercent,
                onResetClick = { onEvent(HabitEvent.ResetAll) }
            )

            // Блок добавления привычки с выбором категории
            AddHabitCard(
                inputText = uiState.inputText,
                selectedCategory = uiState.selectedCategory,
                inputError = uiState.inputError,
                onTextChange = { onEvent(HabitEvent.InputChanged(it)) },
                onCategorySelect = { onEvent(HabitEvent.CategorySelected(it)) },
                onAddClick = { onEvent(HabitEvent.AddHabit) }
            )

            // Фильтры
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HabitFilter.entries.forEach { filter ->
                    val selected = uiState.activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onEvent(HabitEvent.FilterSelected(filter)) },
                        label = {
                            Text(
                                text = filter.label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF5B3DF5),
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Color(0xFF4A4D65)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = Color(0xFFE0E2EC),
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // Список или пустое состояние
            val listToShow = uiState.filteredHabits
            if (listToShow.isEmpty()) {
                EmptyHabitsState(
                    isListCompletelyEmpty = uiState.habits.isEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(items = listToShow, key = { it.id }) { habit ->
                        ColorfulHabitCard(
                            habit = habit,
                            onToggle = { onEvent(HabitEvent.ToggleHabit(habit.id)) },
                            onDelete = { onEvent(HabitEvent.DeleteHabit(habit.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeroProgressCard(
    completed: Int,
    total: Int,
    progress: Float,
    percent: Int,
    onResetClick: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 500),
        label = "progressAnim"
    )

    val motivation = when {
        total == 0 -> "Добавь первую привычку!"
        completed == total -> "Идеальный день! Всё готово 🎉"
        percent >= 50 -> "Отличный темп, так держать!"
        else -> "Хорошее начало дня"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(GradientStart, GradientEnd)))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Прогресс за сегодня",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = "Выполнено $completed из $total",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = motivation,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    onClick = onResetClick,
                    enabled = completed > 0,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = if (completed > 0) 0.22f else 0.1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Сбросить",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Сбросить день",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Круговой индикатор с процентом
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White.copy(alpha = 0.22f),
                    strokeWidth = 8.dp
                )
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFFFD54F),
                    strokeWidth = 8.dp
                )
                Text(
                    text = "$percent%",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun AddHabitCard(
    inputText: String,
    selectedCategory: HabitCategory,
    inputError: String?,
    onTextChange: (String) -> Unit,
    onCategorySelect: (HabitCategory) -> Unit,
    onAddClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onTextChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Новая привычка...", fontSize = 14.sp) },
                    isError = inputError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    onClick = onAddClick,
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF5B3DF5)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Добавить привычку",
                        tint = Color.White
                    )
                }
            }

            if (inputError != null) {
                Text(
                    text = inputError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // Горизонтальный выбор категории
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(HabitCategory.entries) { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        onClick = { onCategorySelect(category) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) category.accentColor else category.bgColor
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = category.emoji, fontSize = 13.sp)
                            Text(
                                text = category.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else category.accentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ColorfulHabitCard(
    habit: Habit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val cardBg by animateColorAsState(
        targetValue = if (habit.isCompleted) habit.category.bgColor else Color.White,
        label = "cardBg"
    )
    val checkBg by animateColorAsState(
        targetValue = if (habit.isCompleted) habit.category.accentColor else Color(0xFFF0F1F6),
        label = "checkBg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(
            width = if (habit.isCompleted) 1.5.dp else 1.dp,
            color = if (habit.isCompleted) {
                habit.category.accentColor.copy(alpha = 0.5f)
            } else {
                Color(0xFFECEEF4)
            }
        ),
        shadowElevation = if (habit.isCompleted) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Эмодзи-бейдж категории
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(habit.category.bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(text = habit.category.emoji, fontSize = 20.sp)
            }

            // Название и тег категории
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (habit.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (habit.isCompleted) Color(0xFF6E7191) else Color(0xFF1A1C29)
                )
                Text(
                    text = habit.category.label,
                    fontSize = 12.sp,
                    color = habit.category.accentColor,
                    fontWeight = FontWeight.Medium
                )
            }

            // Кастомная круглая кнопка-галочка
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(checkBg)
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (habit.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Выполнено",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Кнопка удаления
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить привычку",
                    tint = Color(0xFFFF5252),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyHabitsState(
    isListCompletelyEmpty: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isListCompletelyEmpty) "🌱" else "🔍",
                fontSize = 42.sp
            )
            Text(
                text = if (isListCompletelyEmpty) "Список привычек пуст" else "В этом фильтре пусто",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C29)
            )
            Text(
                text = if (isListCompletelyEmpty) {
                    "Добавьте первую привычку выше, чтобы начать день!"
                } else {
                    "Переключите фильтр или выполните привычку."
                },
                fontSize = 13.sp,
                color = Color(0xFF6E7191)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HabitTrackerPreview() {
    MyApplicationTheme {
        HabitTrackerScreen(
            uiState = HabitUiState(
                habits = listOf(
                    Habit(1, "Выпить 2 литра воды", HabitCategory.HEALTH, true),
                    Habit(2, "Утренняя зарядка", HabitCategory.SPORT, false),
                    Habit(3, "Читать книгу 30 минут", HabitCategory.STUDY, true)
                )
            ),
            onEvent = {}
        )
    }
}