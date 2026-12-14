package com.example.paper_tracker_project_487.ui.library

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.commit
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.databinding.ActivityCollectionBinding

// The papers of one collection, with its name in the toolbar
class CollectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        binding.toolbar.title = intent.getStringExtra(EXTRA_NAME)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // After a rotation the FragmentManager restores the fragment by itself
        if (savedInstanceState == null) {
            val id = intent.getLongExtra(EXTRA_ID, 0)
            supportFragmentManager.commit {
                replace(R.id.collectionContainer, LibraryPapersFragment.forCollection(id))
            }
        }
    }

    companion object {
        private const val EXTRA_ID = "collectionId"
        private const val EXTRA_NAME = "collectionName"

        fun newIntent(context: Context, id: Long, name: String): Intent =
            Intent(context, CollectionActivity::class.java)
                .putExtra(EXTRA_ID, id)
                .putExtra(EXTRA_NAME, name)
    }
}
