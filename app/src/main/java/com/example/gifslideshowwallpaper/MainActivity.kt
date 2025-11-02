package com.example.gifslideshowwallpaper

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide

class MainActivity : AppCompatActivity() {
    private var imageView: ImageView? = null

    // Register permission launcher for runtime requests
    private var permissionLauncher: ActivityResultLauncher<String>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageView = findViewById<ImageView>(R.id.imageView) // Your GIF/ImageView preview

        permissionLauncher = registerForActivityResult(
            RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                openImagePicker()
            } else {
                Toast.makeText(this, "Permission denied.", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<View>(R.id.buttonPickGif).setOnClickListener { v: View? -> checkPermissionAndPickGif() }
    }

    private fun checkPermissionAndPickGif() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
            // Use Photo Picker; NO PERMISSION NEEDED!
            openImagePicker()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher!!.launch(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                openImagePicker()
            }
        } else { // Android 12 and lower
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher!!.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            } else {
                openImagePicker()
            }
        }
    }

    private fun openImagePicker() {
        val intent: Intent
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+ Photo Picker
            intent = Intent(MediaStore.ACTION_PICK_IMAGES)
            intent.setType("image/*")
            intent.putExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, 1)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            // Fallback for Android 13 and below
            intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            intent.setType("image/*")
        } else {
            // Legacy fallback (should rarely be needed now)
            intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.setType("image/*")
        }
        startActivityForResult(intent, REQUEST_CODE_PICK_IMAGES)
    }

    @Suppress("deprecation")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_PICK_IMAGES && resultCode == RESULT_OK && data != null) {
            var uri: Uri? = null

            // Prefer multi-select for modern pickers
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2 && data.clipData != null) {
                val clipData = data.clipData
                if (clipData!!.itemCount > 0) {
                    uri =
                        clipData.getItemAt(0).uri // Use the first image, you can loop for multiple
                }
            } else if (data.data != null) {
                uri = data.data
            }

            if (uri != null) {
                displayGif(uri)
            } else {
                Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayGif(uri: Uri) {
        Glide.with(this)
            .asGif()
            .load(uri)
            .into(imageView)
    }

    companion object {
        private const val REQUEST_CODE_PICK_IMAGES = 101
    }
}