package com.example.gifslideshowwallpaper

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class ManageGifsActivity : AppCompatActivity() {
    private val selectedGifs = mutableListOf<Uri>()
    private lateinit var listViewGifs: ListView
    private lateinit var btnAddGif: Button
    private lateinit var adapter: ArrayAdapter<String>

    private val pickGifLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris != null && uris.isNotEmpty()) {
            selectedGifs.addAll(uris)
            updateList()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.manage_gifs_activity)

        listViewGifs = findViewById(R.id.listViewGifs)
        btnAddGif = findViewById(R.id.btnAddGif)

        val initialGifs = intent.getParcelableArrayListExtra<Uri>("selected_gifs")
        if (initialGifs != null) {
            selectedGifs.addAll(initialGifs)
        }

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
            selectedGifs.map { it.lastPathSegment ?: "GIF" })
        listViewGifs.adapter = adapter

        listViewGifs.setOnItemLongClickListener { parent, view, position, id ->
            selectedGifs.removeAt(position)
            updateList()
            true
        }

        btnAddGif.setOnClickListener {
            pickGifLauncher.launch(arrayOf("image/gif"))
        }
    }

    private fun updateList() {
        adapter.clear()
        adapter.addAll(selectedGifs.map { it.lastPathSegment ?: "GIF" })
        adapter.notifyDataSetChanged()
    }

    override fun onBackPressed() {
        val intent = Intent()
        intent.putParcelableArrayListExtra("selected_gifs", ArrayList(selectedGifs))
        setResult(RESULT_OK, intent)
        finish()
    }
}
