package com.adversegecko3.cryptofication.ui.view

import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.adversegecko3.cryptofication.R
import com.adversegecko3.cryptofication.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var startDestination = R.id.navigationFragmentMarket
    private var animateThemeChange = false

    override fun onCreate(savedInstanceState: Bundle?) {
        if (CryptOficatioNApp.mPrefs.getScheme()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
        setTheme(R.style.Theme_CryptOficatioNKotlin)

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        // The root owns the insets. Keep Material from adding the IME height to the bar.
        ViewCompat.setOnApplyWindowInsetsListener(binding.navBottom) { _, insets -> insets }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(
                systemBars.left, systemBars.top, systemBars.right, maxOf(systemBars.bottom, ime.bottom)
            )
            insets
        }
        setContentView(binding.root)

        // Initialize navController and bottomNav
        val bottomNavView = binding.navBottom
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        val navGraph = navController.navInflater.inflate(R.navigation.my_nav)
        val cryptoId = if (savedInstanceState == null) {
            intent.getStringExtra("lastActivity")
                ?.takeIf { it.startsWith("alerts") }
                ?.removePrefix("alerts")
                ?.takeIf { it.isNotEmpty() }
        } else {
            null
        }
        startDestination = savedInstanceState?.getInt(STATE_START_DESTINATION, navGraph.startDestinationId)
            ?: if (cryptoId != null) R.id.navigationFragmentAlerts else navGraph.startDestinationId
        navGraph.setStartDestination(startDestination)
        val startArgs = cryptoId?.let { id -> Bundle().apply { putString("cryptoId", id) } }
        navController.setGraph(navGraph, startArgs)
        bottomNavView.setupWithNavController(navController)
        intent.removeExtra("lastActivity")

        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)

        if (savedInstanceState?.getBoolean(STATE_ANIMATE_THEME_CHANGE) == true) {
            binding.root.alpha = 0f
            binding.root.animate().alpha(1f).setDuration(180L).start()
        }
    }

    private fun closeSearchOnBack(): Boolean {
        val navHost = supportFragmentManager.findFragmentById(R.id.navHostFragment) as? NavHostFragment
        return when (val screen = navHost?.childFragmentManager?.primaryNavigationFragment) {
            is FragmentMarket -> screen.closeSearch()
            is FragmentAlerts -> screen.closeSearch()
            else -> false
        }
    }

    private val onBackPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (ViewCompat.getRootWindowInsets(binding.root)?.isVisible(WindowInsetsCompat.Type.ime()) == true) {
                WindowCompat.getInsetsController(window, binding.root).hide(WindowInsetsCompat.Type.ime())
                return
            }
            if (closeSearchOnBack()) return

            // Create dialog to confirm the dismiss
            val builder = AlertDialog.Builder(this@MainActivity, R.style.CustomAlertDialog)
            val titleExit = TextView(this@MainActivity).apply {
                text = getString(R.string.EXIT)
                setTextColor(ResourcesCompat.getColor(resources, R.color.white, null))
                gravity = Gravity.CENTER
                textSize = 25f
                setPadding(
                    lineHeight / 2, lineHeight / 2,
                    lineHeight / 2, lineHeight / 2
                )
            }
            builder.setCustomTitle(titleExit)
                .setMessage(getString(R.string.CONFIRMATION_EXIT))
                .setNegativeButton(
                    getString(R.string.NO)
                ) { dialog, _ -> dialog.cancel() }
                .setPositiveButton(
                    getString(R.string.YES)
                ) { _, _ -> finish() }
                .create()
            val dialog = builder.show()

            // Change the buttons color and weight
            val btnYes = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val btnNo = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            btnYes.setTextColor(
                ResourcesCompat.getColor(
                    resources,
                    R.color.purple_app_accent,
                    null
                )
            )
            btnNo.setTextColor(ResourcesCompat.getColor(resources, R.color.purple_app_accent, null))
            val layoutParams = btnYes.layoutParams as LinearLayout.LayoutParams
            layoutParams.weight = 10f
            btnYes.layoutParams = layoutParams
            btnNo.layoutParams = layoutParams

            // Show the dialog
            dialog.show()
        }
    }

    internal fun applyTheme(darkMode: Boolean) {
        val mode = if (darkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        if (AppCompatDelegate.getDefaultNightMode() == mode) return

        animateThemeChange = true
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_START_DESTINATION, startDestination)
        outState.putBoolean(STATE_ANIMATE_THEME_CHANGE, animateThemeChange)
    }

    private companion object {
        const val STATE_START_DESTINATION = "main.startDestination"
        const val STATE_ANIMATE_THEME_CHANGE = "main.animateThemeChange"
    }
}