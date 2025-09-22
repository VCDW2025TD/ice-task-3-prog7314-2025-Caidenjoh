package com.example.randomjokefetcher

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import kotlinx.coroutines.*
import org.json.JSONObject
import vcmsa.projects.jokemaker.R
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var buttonFetch: Button
    private lateinit var textViewJoke: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        buttonFetch = findViewById(R.id.buttonFetch)
        textViewJoke = findViewById(R.id.textViewJoke)

        buttonFetch.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                val url = URL("https://api.chucknorris.io/jokes/random")
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000

                val joke = try {
                    if (connection.responseCode == 200) {
                        val json = connection.inputStream.bufferedReader().use { it.readText() }
                        JSONObject(json).getString("value")
                    } else {
                        "Error: ${connection.responseCode}"
                    }
                } catch (e: Exception) {
                    "Exception: ${e.message}"
                } finally {
                    connection.disconnect()
                }

                withContext(Dispatchers.Main) {
                    textViewJoke.text = joke
                }
            }
        }
    }
}
