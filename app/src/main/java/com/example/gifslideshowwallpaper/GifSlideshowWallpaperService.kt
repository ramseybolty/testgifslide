package com.example.gifslideshowwallpaper

import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import android.os.Handler
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import pl.droidsonroids.gif.GifDrawable
import java.util.*

class GifSlideshowWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine {
        return SlideshowEngine()
    }

    inner class SlideshowEngine : Engine() {
        private val handler = Handler()
        private var gifs: List<Uri> = emptyList()
        private var gifDrawables: List<GifDrawable> = emptyList()
        private var currentIndex = 0
        private var intervalMillis = 60000L
        private var shuffle = false
        private var running = true

        private val paint = Paint()

        private val slideshowRunnable = object : Runnable {
            override fun run() {
                if (!running || gifs.isEmpty()) return

                currentIndex = (currentIndex + 1) % gifs.size
                drawFrame()
                handler.postDelayed(this, intervalMillis)
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            // You need to pass data via preferences/static class/shared storage.
            // For simplicity, you can use SharedPreferences or pass data using a singleton.
            // Here, hard-coded example GIFs:
            // gifs = ... (retrieve from SharedPreferences)
            // intervalMillis = ... (retrieve)
            // shuffle = ... (retrieve)
            // For the demo, you may have to hardcode URI paths until full passing implemented

            // TODO: For real app, load chosen GIF paths, interval, and shuffle value

            // Shuffle list if needed
            if (shuffle) {
                gifs = gifs.shuffled()
            }
            gifDrawables = gifs.map {
                // Load GIF from uri (handle exceptions)
                GifDrawable(contentResolver.openInputStream(it)!!)
            }

            handler.post(slideshowRunnable)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            running = visible
            if (visible) {
                handler.post(slideshowRunnable)
            } else {
                handler.removeCallbacks(slideshowRunnable)
            }
        }

        override fun onDestroy() {
            running = false
            handler.removeCallbacks(slideshowRunnable)
            gifDrawables.forEach { it.recycle() }
            super.onDestroy()
        }

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            val canvas: Canvas = holder.lockCanvas() ?: return
            canvas.drawColor(android.graphics.Color.BLACK)
            if (gifDrawables.isNotEmpty()) {
                val gif = gifDrawables[currentIndex]
                gif.seekToFrame(0)
                val bitmap = gif.currentFrame
                val cx = (canvas.width - bitmap.width) / 2
                val cy = (canvas.height - bitmap.height) / 2
                canvas.drawBitmap(bitmap, cx.toFloat(), cy.toFloat(), paint)
            }
            holder.unlockCanvasAndPost(canvas)
        }
    }
}
