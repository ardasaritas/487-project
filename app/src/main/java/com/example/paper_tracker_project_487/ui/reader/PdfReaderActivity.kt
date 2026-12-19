package com.example.paper_tracker_project_487.ui.reader

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.databinding.ActivityPdfReaderBinding
import com.rajat.pdfviewer.PdfRendererView
import java.io.File

// Shows a downloaded PDF inside the app.
// PdfRendererView comes from our external library (Pdf-Viewer). It scrolls and zooms the pages.
class PdfReaderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPdfReaderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPdfReaderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep the content away from the status bar, navigation bar and camera cutout
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        binding.toolbar.title = intent.getStringExtra(EXTRA_TITLE)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // The library calls these functions, like a click listener
        binding.pdfView.statusListener = object : PdfRendererView.StatusCallBack {
            override fun onPageChanged(currentPage: Int, totalPage: Int) {
                binding.toolbar.subtitle = getString(R.string.pdf_page, currentPage, totalPage)
            }

            override fun onError(error: Throwable) {
                binding.tvError.isVisible = true
            }
        }

        val path = intent.getStringExtra(EXTRA_PATH).orEmpty()
        binding.pdfView.initWithFile(File(path))
    }

    override fun onDestroy() {
        binding.pdfView.closePdfRender()   // closes the file
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_PATH = "path"

        fun newIntent(context: Context, title: String, path: String): Intent =
            Intent(context, PdfReaderActivity::class.java)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_PATH, path)
    }
}
