package com.example.implicitintent

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // >>> แก้ตรงนี้เป็นข้อมูลของคุณ <<<
    private val fanTelUri = Uri.parse("tel:0999999999")         // เบอร์แฟน
    private val myWebUri  = Uri.parse("https://th.y8.com/")    // เว็บที่ต้องการ
    private val myHomeGeoUri = Uri.parse("geo:17.190184767717163, 104.08310896716749?q= หอพักของฉัน") // บ้าน
    // ====================================

    private lateinit var imgPreview: ImageView
    private lateinit var cameraPermission: ActivityResultLauncher<String>
    private lateinit var cameraLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imgPreview = findViewById(R.id.imgPreview)

        // รับผลลัพธ์จากกล้อง (thumbnail)
        cameraLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val bmp = result.data?.extras?.get("data") as? Bitmap
            if (bmp != null) {
                imgPreview.setImageBitmap(bmp)
            } else {
                Toast.makeText(this, "ไม่ได้รับรูปจากกล้อง", Toast.LENGTH_SHORT).show()
            }
        }

        // ขอสิทธิ์กล้อง
        cameraPermission = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) openCamera()
            else Toast.makeText(this, "ต้องอนุญาตสิทธิ์กล้องก่อน", Toast.LENGTH_SHORT).show()
        }

        // โทรหาแฟน
        findViewById<Button>(R.id.btnCallFan).setOnClickListener {
            startSafe(Intent(Intent.ACTION_DIAL, fanTelUri))
        }

        // เปิดเว็บ
        findViewById<Button>(R.id.btnOpenWeb).setOnClickListener {
            startSafe(Intent(Intent.ACTION_VIEW, myWebUri))
        }

        // เปิดแผนที่บ้าน
        findViewById<Button>(R.id.btnOpenMap).setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, myHomeGeoUri)
            intent.setPackage("com.google.android.apps.maps")
            startSafe(intent)
        }

        // เปิดกล้อง
        findViewById<Button>(R.id.btnOpenCamera).setOnClickListener {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startSafe(cameraIntent, true)
    }

    private fun startSafe(intent: Intent, isCamera: Boolean = false) {
        try {
            if (isCamera) {
                cameraLauncher.launch(intent)
            } else {
                startActivity(intent)
            }
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "ไม่มีแอปรองรับ Intent นี้", Toast.LENGTH_SHORT).show()
        }
    }
}
