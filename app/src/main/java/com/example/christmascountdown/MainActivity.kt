package com.example.christmascountdown

import android.os.Bundle
import android.widget.Space
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.christmascountdown.ui.theme.ChristmasCountDownTheme
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                ChristmasTheme ()
            }
        }
    }
}

@Composable
fun ChristmasTheme () {

    val christmas = remember {
        val calendar = Calendar.getInstance()

        if(calendar.get(Calendar.MONTH) == Calendar.DECEMBER &&
            calendar.get(Calendar.DAY_OF_MONTH) >= 26){
            calendar.add(Calendar.YEAR, 1)
        }
        calendar.set(Calendar.MONTH, Calendar.DECEMBER)
        calendar.set(Calendar.DAY_OF_MONTH, 24)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.timeInMillis
    }

    var remaining by remember {
        mutableStateOf(calculateRemaining(christmas))
    }

    LaunchedEffect(Unit) {
        while (true) {
            remaining = calculateRemaining(christmas)

            delay(1000)
        }
    }

    val days = remaining / 86400
    val hours = remaining / 3600 % 24
    val minutes = remaining / 60 % 60
    val seconds = remaining % 60

    Box(
        modifier = Modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(52, 58, 235) ,
                        Color(122, 52, 235),
                        Color(149, 16, 156)
                    )
                )
            )
    ){
        SnowFall()

        Column(
            modifier = Modifier.fillMaxSize()
                .systemBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){
            Text(
                text = "Merry Christmas!",
                fontSize = 14.sp,
                color = Color.White,
                letterSpacing = 3.sp
            )
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if(remaining > 0){
                    "Mindjárt Karácsony!"
                } else {
                    "Boldog Karácsonyt!"
                },
                color = Color.Yellow,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "🎄",
                fontSize = 150.sp,
            )
            Text(text = "Már csak ennyit kell várni...",
                color = Color.White,
                fontSize = 16.sp)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TimeCard(
                    value = days,
                    label = "Nap",
                    modifier = Modifier.weight(1f)
                )
                TimeCard(
                    value = hours,
                    label = "Óra",
                    modifier = Modifier.weight(1f)
                )
                TimeCard(
                    value = minutes,
                    label = "Perc",
                    modifier = Modifier.weight(1f)
                )
                TimeCard(
                    value = seconds,
                    label = "Másodperc",
                    modifier = Modifier.weight(1f)
                )
            }
            if(remaining == 0L){
                Text(
                    text = "Boldog Karácsonyt!",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
        }
    }
}
@Composable
fun SnowFall() {
    val snowflakes = remember {
        List(60) {
            Offset(
                x = Random.nextFloat(),
                y = Random.nextFloat()
            )
        }
    }
    var position by remember {
        mutableStateOf(0f)
    }

    LaunchedEffect(Unit) {
        while (true) {
            position += 0.003f
            if (position >= 1f) {
                position -= 1f
            }
            delay(30)
        }
    }

    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        for (snowflake in snowflakes) {
            val x = snowflake.x * size.width
            var y = snowflake.y + position
            if (y >= 1f) {
                y -= 1f
            }
            y *= size.height

            drawCircle(
                color = Color.White.copy(0.7f),
                radius = 3.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun TimeCard(
    value: Long,
    label: String,
    modifier: Modifier = Modifier
){
    Column(
        modifier = modifier
            .background(
                color = Color.White.copy(0.1f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(vertical = 16.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally
    ){
        Text(
            text = value.toString().padStart(2, '0'),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.LightGray
        )
    }
}
fun calculateRemaining(christmas: Long): Long {
    val now = System.currentTimeMillis()
    val difference = christmas - now
    val remaining = (difference+999) / 1000
    return remaining.coerceAtLeast(0L)
}