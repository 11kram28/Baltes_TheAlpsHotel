package ph.edu.comteq.thealpshotel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.gson.Gson
import ph.edu.comteq.thealpshotel.ui.theme.TheAlpsHotelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TheAlpsHotelTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "home") {
                    composable("home") { Homepage(navController) }
                    composable("profile") { ProfileScreen(navController) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Homepage(navController: NavController) {
    val context = LocalContext.current
    var hotels by remember { mutableStateOf(emptyList<Hotel>()) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredHotels = hotels.filter {
        it.hotel_name.contains(searchQuery, ignoreCase = true)
    }

    // Load JSON from assets
    LaunchedEffect(Unit) {
        val json = context.assets.open("hotels.json").bufferedReader().use { it.readText() }
        hotels = Gson().fromJson(json, Array<Hotel>::class.java).toList()
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color(0xFF4CAF50),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "The Alps Hotel",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White // text readable on green
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Image(
                            painter = painterResource(R.drawable.france_national_flag),
                            contentDescription = "Flag Logo",
                            modifier = Modifier.width(40.dp)
                        )
                    }

                    // Clickable User Icon
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "User Icon",
                        modifier = Modifier
                            .size(32.dp)
                            .clickable {
                                navController.navigate("profile")
                            },
                        tint = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // Search Box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search...") },
                singleLine = true
            )

            // Hotel List
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredHotels) { hotel ->
                    HotelCard(hotel)
                }
            }
        }
    }
}

@Composable
fun HotelCard(hotel: Hotel) {
    val singleRating = hotel.hotel_rating.toInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("file:///android_asset/${hotel.hotel_cover_image}")
                    .crossfade(true)
                    .build(),
                contentDescription = hotel.hotel_name,
                placeholder = painterResource(R.drawable.ic_launcher_background),
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hotel.hotel_name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = hotel.hotel_rating.toString(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    repeat(singleRating) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Stars",
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFFFC107)
                        )
                    }
                }
                Text(
                    text = "${hotel.hotel_to_ski_distance} km to ski left",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

//Profile Screen with Back Button
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "The Alps Hotel",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Image(
                            painter = painterResource(R.drawable.france_national_flag),
                            contentDescription = "Flag Logo",
                            modifier = Modifier.width(40.dp)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }

    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // Profile Image
            Image(
                painter = painterResource(R.drawable.img20230711100511), // replace with your image resource
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .size(130.dp)
                    .clip(RoundedCornerShape(100.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Name
            Text(
                text = "Mark Vincent Baltes",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Role
            Text(
                text = "Developer",
                fontSize = 18.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            Text(
                text = "A developer who wants creating modern, functional, and visually appealing Android applications using Kotlin and Jetpack Compose.",
                fontSize = 16.sp,
                color = Color.DarkGray,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelDetailsScreen(navController: NavController, hotel: Hotel) {
    val context = LocalContext.current
    var details by remember { mutableStateOf<HotelDetails?>(null) }
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Guest Review", "Room Selection")

    // Load hotel_details.<hotel_id>.json
    LaunchedEffect(hotel.hotel_id) {
        try {
            val fileName = "hotel_details.${hotel.hotel_id}.json"
            val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
            details = Gson().fromJson(json, HotelDetails::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(hotel.hotel_name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> GuestReviewTab(details)
                1 -> RoomSelectionTab(details)
            }
        }
    }
}




@Composable
fun GuestReviewTab(details: HotelDetails?) {
    if (details == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Ratings section
        item {
            Text(
                text = "Ratings",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            details.guest_reviews.ratings_categories.forEach { category ->
                val entry = category.entries.first()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(entry.key)
                    Text(entry.value.toString())
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Guest Reviews",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
        }

        // Reviews section
        items(details.guest_reviews.reviews_objects) { review ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8))
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("${review.username} (${review.country})", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(review.review_text)
                }
            }
        }
    }
}



@Composable
fun RoomSelectionTab(details: HotelDetails?) {
    if (details == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(details.rooms) { room ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8))
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(room.room_type, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("🛏 ${room.room_bed_type}")
                    Text("👥 Guests: ${room.room_total_number_of_guests}")
                    Spacer(Modifier.height(4.dp))
                    Text("Features:", fontWeight = FontWeight.SemiBold)
                    room.room_features.forEach { feature ->
                        Text("• $feature")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "₱${room.room_price_for_one_night} / night",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { /* TODO: Booking action */ },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Book Now")
                    }
                }
            }
        }
    }
}




@Preview(showBackground = true)
@Composable
fun HomepagePreview() {
    TheAlpsHotelTheme {
        Homepage(rememberNavController())
    }
}



data class HotelDetails(
    val hotel_id: Int,
    val hotel_name: String,
    val guest_reviews: GuestReviews,
    val rooms: List<Room>
)

data class GuestReviews(
    val ratings_categories: List<Map<String, Double>>,
    val reviews_objects: List<ReviewObject>
)

data class ReviewObject(
    val username: String,
    val country: String,
    val review_text: String
)

data class Room(
    val room_id: Int,
    val room_type: String,
    val room_bed_type: String,
    val room_total_number_of_guests: Int,
    val room_features: List<String>,
    val room_price_for_one_night: Double
)
