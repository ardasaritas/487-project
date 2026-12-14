package com.example.paper_tracker_project_487

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.example.paper_tracker_project_487.databinding.ActivityMainBinding
import com.example.paper_tracker_project_487.ui.MainViewModel
import com.example.paper_tracker_project_487.ui.downloads.DownloadsFragment
import com.example.paper_tracker_project_487.ui.library.LibraryFragment
import com.example.paper_tracker_project_487.ui.papers.DiscoverFragment

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep the content away from the status bar, navigation bar and camera cutout
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        // Inserts the sample papers on first launch
        viewModel.seedSamplePapers()

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            binding.toolbar.title = item.title
            when (item.itemId) {
                R.id.tabDiscover -> showFragment(DiscoverFragment())
                R.id.tabLibrary -> showFragment(LibraryFragment())
                R.id.tabDownloads -> showFragment(DownloadsFragment())
            }
            true
        }
        // Tapping the current tab again does nothing
        binding.bottomNavigation.setOnItemReselectedListener { }

        // After a rotation the FragmentManager restores the fragment by itself
        if (savedInstanceState == null) {
            showFragment(DiscoverFragment())
        }
    }

    // The toolbar title is not saved by the system, so set it again after a rotation
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        val selectedId = binding.bottomNavigation.selectedItemId
        binding.toolbar.title = binding.bottomNavigation.menu.findItem(selectedId).title
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.commit {
            replace(R.id.fragmentContainer, fragment)
        }
    }
}
