package com.example.paper_tracker_project_487

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.paper_tracker_project_487.data.model.ViewMode
import com.example.paper_tracker_project_487.databinding.ActivityMainBinding
import com.example.paper_tracker_project_487.ui.common.DisplayModeViewModel
import com.example.paper_tracker_project_487.ui.downloads.DownloadsFragment
import com.example.paper_tracker_project_487.ui.library.LibraryFragment
import com.example.paper_tracker_project_487.ui.papers.DiscoverFragment
import com.example.paper_tracker_project_487.ui.papers.PapersViewModel
import com.example.paper_tracker_project_487.util.NetworkMonitor
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding

    // List / grid choice (#8). The paper fragments get this same instance with activityViewModels().
    private val displayModeViewModel: DisplayModeViewModel by viewModels()

    // The same object as in DiscoverFragment, which gets it with activityViewModels()
    private val papersViewModel: PapersViewModel by viewModels()

    private lateinit var networkMonitor: NetworkMonitor
    private var wasOffline = false

    // The tab on screen, so the toggle is only shown on tabs that have a paper list
    private var currentTabId = R.id.tabDiscover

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

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            binding.toolbar.title = item.title
            currentTabId = item.itemId
            binding.toolbar.invalidateMenu()   // show or hide the list / grid toggle
            when (item.itemId) {
                R.id.tabDiscover -> showFragment(DiscoverFragment())
                R.id.tabLibrary -> showFragment(LibraryFragment())
                R.id.tabDownloads -> showFragment(DownloadsFragment())
            }
            true
        }
        // Tapping the current tab again does nothing
        binding.bottomNavigation.setOnItemReselectedListener { }

        addViewModeToggle()
        networkMonitor = NetworkMonitor(this) { isOnline -> onNetworkChange(isOnline) }

        // After a rotation the FragmentManager restores the fragment by itself
        if (savedInstanceState == null) {
            showFragment(DiscoverFragment())
        }
    }

    // Listen to the network only while the app is on screen
    override fun onStart() {
        super.onStart()
        networkMonitor.start()
    }

    override fun onStop() {
        networkMonitor.stop()
        super.onStop()
    }

    // Shows or hides the offline banner. When the internet comes back, loads new papers.
    private fun onNetworkChange(isOnline: Boolean) {
        binding.tvOffline.isVisible = !isOnline
        if (isOnline && wasOffline) papersViewModel.refresh()
        wasOffline = !isOnline
    }

    // The toolbar title is not saved by the system, so set it again after a rotation
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        val selectedId = binding.bottomNavigation.selectedItemId
        binding.toolbar.title = binding.bottomNavigation.menu.findItem(selectedId).title
        currentTabId = selectedId
        binding.toolbar.invalidateMenu()
    }

    // The list / grid button in the toolbar. The icon shows the mode you switch TO.
    private fun addViewModeToggle() {
        binding.toolbar.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.main_actions, menu)
                val item = menu.findItem(R.id.actionToggleViewMode)
                item.isVisible = currentTabId != R.id.tabDownloads
                val showingGrid = displayModeViewModel.viewMode.value == ViewMode.GRID
                item.setIcon(if (showingGrid) R.drawable.ic_view_list else R.drawable.ic_view_grid)
                item.setTitle(if (showingGrid) R.string.view_mode_show_list else R.string.view_mode_show_grid)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId != R.id.actionToggleViewMode) return false
                displayModeViewModel.toggle()   // saved; the lists and this icon update from the Flow
                return true
            }
        }, this)

        // Redraw the toolbar icon whenever the mode changes
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                displayModeViewModel.viewMode.collect { binding.toolbar.invalidateMenu() }
            }
        }
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.commit {
            replace(R.id.fragmentContainer, fragment)
        }
    }
}
