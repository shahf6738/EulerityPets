package com.example.euleritypets

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import coil.load

class PetDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_pet_detail)

        val image = findViewById<ImageView>(R.id.detailImage)
        val title = findViewById<TextView>(R.id.detailTitle)
        val description = findViewById<TextView>(R.id.detailDescription)
        val date = findViewById<TextView>(R.id.detailDate)

        val petTitle = intent.getStringExtra("title")
        val petDescription = intent.getStringExtra("description")
        val petImage = intent.getStringExtra("image")
        val petDate = intent.getStringExtra("date")

        image.load(petImage)

        title.text = petTitle
        description.text = petDescription
        date.text = petDate
    }
}