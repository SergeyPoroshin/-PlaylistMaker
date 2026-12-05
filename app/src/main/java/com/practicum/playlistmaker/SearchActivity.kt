package com.practicum.playlistmaker

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.bottomnavigation.BottomNavigationView

class SearchActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_search)

        val root = findViewById<View>(R.id.searchRoot)
        val query = findViewById<EditText>(R.id.searchQuery)
        val clearButton = findViewById<View>(R.id.clearSearchButton)
        val navigation = findViewById<View>(R.id.searchNavigation)
        val navigationMenu = findViewById<BottomNavigationView>(R.id.searchNavigationMenu)

        val insetsController = WindowCompat.getInsetsController(window, root)
        val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        insetsController.isAppearanceLightStatusBars = !isDark
        insetsController.isAppearanceLightNavigationBars = !isDark

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.updatePadding(
                left = safeArea.left,
                top = safeArea.top,
                right = safeArea.right,
                bottom = maxOf(safeArea.bottom, ime.bottom)
            )
            navigation.isVisible = !insets.isVisible(WindowInsetsCompat.Type.ime())
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(root)

        if (savedInstanceState == null) root.requestFocus()
        clearButton.isVisible = query.text.isNotEmpty()
        query.doAfterTextChanged { text ->
            clearButton.isVisible = !text.isNullOrEmpty()
            // TODO: search for tracks when the search data source is added.
        }

        clearButton.setOnClickListener {
            query.text.clear()
            root.requestFocus()
            insetsController.hide(WindowInsetsCompat.Type.ime())
        }

        navigationMenu.setItemActiveIndicatorEnabled(false)
        navigationMenu.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.searchNavigationSearch -> true
                R.id.searchNavigationLibrary -> {
                    startActivity(Intent(this, MediaLibraryActivity::class.java))
                    false
                }
                R.id.searchNavigationSettings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }
}
