package com.example.posttopic

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.posttopic.domain.GeneratePostUseCase
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import android.content.ContentValues
import android.os.Build
import android.provider.MediaStore
import java.io.OutputStream
import android.content.Context
import java.text.SimpleDateFormat
import java.util.*
import android.content.Intent
import android.widget.Toast

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedUrl = intent?.getStringExtra(android.content.Intent.EXTRA_TEXT)

        setContent {
            AppUI(sharedUrl)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)  // update the activity's intent so Compose sees the new shared URL
    }
}

@Composable
fun AppUI(sharedUrl: String?) {
    val scope = rememberCoroutineScope()
    val useCase = remember { GeneratePostUseCase() }
    val context = LocalContext.current

    var url by remember { mutableStateOf(TextFieldValue("")) }
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var subreddit by remember { mutableStateOf("") }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Autofill from Share intent only once
    LaunchedEffect(sharedUrl) {
        if (!sharedUrl.isNullOrBlank()) {
            url = TextFieldValue(sharedUrl)
            title = ""
            author = ""
            subreddit = ""
            bitmap = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("Reddit URL") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                scope.launch {
                    try {
                        val result = useCase.execute(url.text)
                        title = result.post.title ?: ""
                        author = result.post.author ?: ""
                        subreddit = result.post.subreddit ?: ""
                        bitmap = result.bitmap
                    } catch (e: Exception) {
                        title = "ERROR: ${e.message}"
                        author = ""
                        subreddit = ""
                        bitmap = null
                    }
                }
            }
        ) {
            Text("Generate")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Title: $title")
        Text("Author: $author")
        Text("Subreddit: $subreddit")

        bitmap?.let { bmp ->
            Spacer(modifier = Modifier.height(12.dp))
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // ✅ Save Image button
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val success = saveBitmapToGallery(context, bmp)
                    Toast.makeText(
                        context,
                        if (success) "Image saved!" else "Failed to save image",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                Text("Save Image")
            }
        }
    }
}
// ---------------------------
// Save bitmap helper function
// ---------------------------
fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Boolean {
    return try {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val filename = "reddit_post_$timestamp.png"

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/PostToPic")
            }
        }

        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { out: OutputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        } ?: return false

        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}