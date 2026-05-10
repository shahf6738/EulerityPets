package com.example.euleritypets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var pets by remember {
                mutableStateOf(listOf<Pet>())
            }

            val focusManager = LocalFocusManager.current

            var searchText by remember {
                mutableStateOf("")
            }

            var isAscending by remember {
                mutableStateOf(true)
            }

            val galleryLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? ->

                uri?.let {

                    val newPet = Pet(
                        title = "My Gallery Image",
                        description = "Added from gallery",
                        url = it.toString(),
                        created = "Local Image"
                    )

                    pets = listOf(newPet) + pets
                }
            }

            var isLoading by remember {
                mutableStateOf(true)
            }

            LaunchedEffect(Unit) {

                try {

                    pets = RetrofitInstance.api.getPets().toMutableList()

                } catch (e: Exception) {

                    e.printStackTrace()

                } finally {

                    isLoading = false
                }
            }

            if (isLoading) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    focusManager.clearFocus()
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            strokeWidth = 3.dp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Loading adorable pets...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

            } else {

                val filteredPets = pets
                    .filter {

                        it.title.contains(searchText, ignoreCase = true) ||
                                it.description.contains(searchText, ignoreCase = true)
                    }
                    .sortedBy {

                        if (isAscending) it.title else null
                    }
                    .let {

                        if (isAscending) it
                        else it.sortedByDescending { pet -> pet.title }
                    }

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {

                    Column {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = "Pets",
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Button(
                                onClick = {
                                    isAscending = !isAscending
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {

                                Text(
                                    text =
                                        if (isAscending)
                                            "Ascending"
                                        else
                                            "Descending"
                                )
                            }
                        }

                        OutlinedTextField(
                            value = searchText,
                            onValueChange = {
                                searchText = it
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            label = {
                                Text("Search pets")
                            }
                        )

                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {

                            items(filteredPets) { pet ->

                                val context = LocalContext.current

                                PetCard(
                                    pet = pet,
                                    onSaveClick = { selectedPet ->

                                        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {

                                            try {

                                                val loader = coil.ImageLoader(context)

                                                val request = coil.request.ImageRequest.Builder(context)
                                                    .data(selectedPet.url)
                                                    .allowHardware(false)
                                                    .build()

                                                val result = loader.execute(request)

                                                val drawable = result.drawable

                                                val bitmap =
                                                    (drawable as? android.graphics.drawable.BitmapDrawable)
                                                        ?.bitmap

                                                if (bitmap != null) {

                                                    val filename =
                                                        "pet_${System.currentTimeMillis()}.jpg"

                                                    val values = android.content.ContentValues().apply {

                                                        put(
                                                            android.provider.MediaStore.Images.Media.DISPLAY_NAME,
                                                            filename
                                                        )

                                                        put(
                                                            android.provider.MediaStore.Images.Media.MIME_TYPE,
                                                            "image/jpeg"
                                                        )

                                                        put(
                                                            android.provider.MediaStore.Images.Media.RELATIVE_PATH,
                                                            android.os.Environment.DIRECTORY_PICTURES
                                                        )
                                                    }

                                                    val uri = context.contentResolver.insert(
                                                        android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                                        values
                                                    )

                                                    uri?.let {

                                                        val outputStream =
                                                            context.contentResolver.openOutputStream(it)

                                                        outputStream?.use { stream ->

                                                            bitmap.compress(
                                                                android.graphics.Bitmap.CompressFormat.JPEG,
                                                                100,
                                                                stream
                                                            )
                                                        }

                                                        kotlinx.coroutines.withContext(
                                                            kotlinx.coroutines.Dispatchers.Main
                                                        ) {

                                                            android.widget.Toast.makeText(
                                                                context,
                                                                "Image saved successfully",
                                                                android.widget.Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    }
                                                }

                                            } catch (e: Exception) {

                                                kotlinx.coroutines.withContext(
                                                    kotlinx.coroutines.Dispatchers.Main
                                                ) {

                                                    android.widget.Toast.makeText(
                                                        context,
                                                        "Failed to save image",
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                                }

                                                e.printStackTrace()
                                            }
                                        }
                                    },
                                    onCardClick = { selectedPet ->

                                        val intent = Intent(context, PetDetailActivity::class.java)

                                        intent.putExtra("title", selectedPet.title)
                                        intent.putExtra("description", selectedPet.description)
                                        intent.putExtra("image", selectedPet.url)
                                        intent.putExtra("date", selectedPet.created)

                                        context.startActivity(intent)
                                    }
                                )
                            }
                        }
                    }

                    FloatingActionButton(
                        onClick = {
                            galleryLauncher.launch("image/*")
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Image"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PetCard(
    pet: Pet,
    onSaveClick: (Pet) -> Unit,
    onCardClick: (Pet) -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable {
                onCardClick(pet)
            }
    ) {

        Column {

            AsyncImage(
                model = pet.url,
                contentDescription = pet.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(12.dp)
            ) {

                Text(
                    text = pet.title,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = pet.description
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = pet.created,
                    style = MaterialTheme.typography.bodySmall
                )

                Button(
                    onClick = {
                        onSaveClick(pet)
                    },
                    modifier = Modifier.padding(top = 12.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save")
                }
            }
        }
    }
}