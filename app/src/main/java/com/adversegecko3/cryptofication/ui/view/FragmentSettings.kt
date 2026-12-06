package com.adversegecko3.cryptofication.ui.view

import android.Manifest
import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.ImageView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.ActionBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreference
import com.adversegecko3.cryptofication.BuildConfig
import com.adversegecko3.cryptofication.R
import com.adversegecko3.cryptofication.data.Preferences
import com.adversegecko3.cryptofication.data.notification.NotificationAlarmManager
import com.adversegecko3.cryptofication.utilities.Constants
import com.adversegecko3.cryptofication.utilities.setCustomButtonStyle
import com.adversegecko3.cryptofication.utilities.showToast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class FragmentSettings : PreferenceFragmentCompat() {

    @Inject
    lateinit var mPrefs: Preferences

    @Inject
    lateinit var alarmManager: NotificationAlarmManager

    private var lpCurrency: ListPreference? = null
    private var lpFilterOption: ListPreference? = null
    private var lpFilterOrder: ListPreference? = null
    private var lpItemsPage: ListPreference? = null
    private var spScrollOnPageChanged: SwitchPreference? = null
    private var spAlert: SwitchPreference? = null
    private var pAlertTime: Preference? = null
    private var pInfoNotifications: Preference? = null
    private var spScheme: SwitchPreference? = null
    private var pAboutMe: Preference? = null
    private var pCredits: Preference? = null
    private var pVersion: Preference? = null
    private var preferenceChangeListener: SharedPreferences.OnSharedPreferenceChangeListener? = null

    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        requestPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
                if (isGranted) {
                    // Permission is granted.
                    // Now we can safely enable the preference and save it.
                    mPrefs.setAlertEnabled(true)
                    spAlert?.isChecked = true // Update the UI
                    context?.showToast("Notification permission granted. Alerts enabled.")
                } else {
                    // Permission denied.
                    // Keep the preference disabled and inform the user.
                    mPrefs.setAlertEnabled(false)
                    spAlert?.isChecked = false // Ensure UI reflects disabled state
                    context?.showToast("Notification permission denied. Alerts cannot be enabled.")
                    // Optionally, show a more detailed explanation why the feature is disabled.
                    // showDisabledFeatureExplanationDialog()
                }
            }
        super.onCreate(savedInstanceState)
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)
        references()

        // Insert custom toolbar
        (activity as AppCompatActivity).supportActionBar?.apply {
            displayOptions = ActionBar.DISPLAY_SHOW_CUSTOM
            setDisplayShowCustomEnabled(true)
            setCustomView(R.layout.toolbar_home)
            elevation = 10f
        }

        loadPreferences()
        preferenceChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            when (key) {
                Constants.PREF_CURRENCY -> mPrefs.setCurrency(lpCurrency!!.value)
                Constants.PREF_FILTER_OPTION -> mPrefs.setFilterOption(lpFilterOption!!.value)
                Constants.PREF_FILTER_ORDER -> mPrefs.setFilterOrder(lpFilterOrder!!.value)
                Constants.PREF_ITEMS_PAGE -> mPrefs.setItemsPerPage(lpItemsPage!!.value)
                Constants.PREF_ALERT_ENABLED -> mPrefs.setAlertEnabled(spAlert!!.isChecked)
                Constants.PREF_SCROLL_ON_PAGE_CHANGED -> mPrefs.setScrollOnPageChanged(spScrollOnPageChanged!!.isChecked)
            }
        }
        spScheme!!.onPreferenceChangeListener =
            Preference.OnPreferenceChangeListener { _, newValue ->
                val nightModeChecked = newValue as Boolean
                mPrefs.setScheme(nightModeChecked)
                if (nightModeChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                }
                requireActivity().recreate()
                return@OnPreferenceChangeListener true
            }
        spAlert!!.onPreferenceChangeListener =
            Preference.OnPreferenceChangeListener { _, newValue ->
                val isTryingToEnable = newValue as Boolean

                if (isTryingToEnable) {
                    // Check if permission is needed (Android 13+) and not yet granted
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        when {
                            ContextCompat.checkSelfPermission(
                                requireContext(),
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED -> {
                                // Permission already granted
                                mPrefs.setAlertEnabled(true)
                                // spAlert?.isChecked will be true due to newValue
                                return@OnPreferenceChangeListener true // Allow preference change
                            }

                            shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                                // Show an explanation dialog BEFORE requesting again
                                showPermissionRationaleDialog(
                                    "Enable Alerts",
                                    "To receive alerts, this app needs permission to send you notifications. This allows us to keep you updated at your chosen intervals.",
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                                return@OnPreferenceChangeListener false // Prevent preference change for now
                            }

                            else -> {
                                // No rationale needed, request the permission directly
                                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                return@OnPreferenceChangeListener false // Prevent preference change, launcher callback will handle it
                            }
                        }
                    } else {
                        // For Android versions below 13, POST_NOTIFICATIONS permission is not required at runtime
                        // or is granted by default.
                        mPrefs.setAlertEnabled(true)
                        return@OnPreferenceChangeListener true // Allow preference change
                    }
                } else {
                    // User is disabling the alert
                    mPrefs.setAlertEnabled(false)
                    return@OnPreferenceChangeListener true // Allow preference change
                }
            }
        //spAlert!!.onPreferenceChangeListener =
        //    Preference.OnPreferenceChangeListener { preference, newValue ->
        //        if(preference.isEnabled) {
        //            if (ActivityCompat.checkSelfPermission(
        //                    requireContext(),
        //                    Manifest.permission.POST_NOTIFICATIONS
        //                ) != PackageManager.PERMISSION_GRANTED
        //            ) {
        //                if (ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(),
        //                        Manifest.permission.READ_PHONE_STATE)) {
        //                    showExplanation("Permission Needed", "Rationale", Manifest.permission.READ_PHONE_STATE, REQUEST_PERMISSION_PHONE_STATE)
        //                } else {
        //                    ActivityCompat.requestPermissions(requireActivity(),
        //                        arrayOf(Manifest.permission.READ_PHONE_STATE), REQUEST_PERMISSION_PHONE_STATE)
        //                }
        //
        //            }
        //        }
        //        false
        //    }
        pAlertTime!!.onPreferenceClickListener =
            Preference.OnPreferenceClickListener {
                val currentAlertTime = mPrefs.getAlertTime().split(":")

                val timePickerDialog = TimePickerDialog(
                    context, { _, hourOfDay, minute ->
                        val newHour: String = if (hourOfDay < 10) {
                            if (hourOfDay == 0) {
                                "00"
                            } else {
                                "0$hourOfDay"
                            }
                        } else {
                            hourOfDay.toString()
                        }
                        val newMinute: String = if (minute < 10) {
                            if (minute == 0) {
                                "00"
                            } else {
                                "0$minute"
                            }
                        } else {
                            minute.toString()
                        }
                        val newTime = "$newHour:$newMinute"
                        mPrefs.setAlertTime(newTime)
                        if (mPrefs.hasSavedAlerts()) {
                            alarmManager.launchAlarmManager(newTime)
                        }
                        context?.showToast("Alert time set at $newTime")
                        pAlertTime!!.summary = newTime
                    }, currentAlertTime[0].toInt(), currentAlertTime[1].toInt(), true
                )
                timePickerDialog.show()
                false
            }
        pInfoNotifications!!.onPreferenceClickListener =
            Preference.OnPreferenceClickListener {
                val builder = AlertDialog.Builder(requireActivity(), R.style.CustomAlertDialog)
                val inflater = requireActivity().layoutInflater
                val dialogView = inflater.inflate(R.layout.dialog_info_notifications, null)
                builder.setView(dialogView)
                val btnGoToApp =
                    dialogView.findViewById<Button>(R.id.btnDialogInfoNotificationsGoToAppInfo)
                btnGoToApp.setOnClickListener {
                    try {
                        //Open the specific App Info page:
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        intent.data = "package:${requireContext().packageName}".toUri()
                        startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        e.printStackTrace()

                        //Open the generic Apps page:
                        val intent = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                        startActivity(intent)
                    }
                }
                builder.setNeutralButton(getString(R.string.CLOSE)) { dialogInterface, _ ->
                    dialogInterface.dismiss()
                }.create()
                val dialog = builder.show()
                dialog.setCustomButtonStyle()

                // Show the dialog
                dialog.show()
                false
            }
        pAboutMe!!.onPreferenceClickListener =
            Preference.OnPreferenceClickListener {
                // Create dialog to confirm the dismiss
                val builder = AlertDialog.Builder(requireActivity(), R.style.CustomAlertDialog)
                val inflater = requireActivity().layoutInflater
                val dialogView = inflater.inflate(R.layout.dialog_about, null)
                builder.setView(dialogView)
                builder.setNeutralButton(getString(R.string.CLOSE)) { dialogInterface, _ ->
                    dialogInterface.dismiss()
                }.create()
                val dialog = builder.show()
                dialog.setCustomButtonStyle()

                val ivLinkedIn = dialog.findViewById<ImageView>(R.id.ivDialogAboutLinkedIn)
                val ivInstagram = dialog.findViewById<ImageView>(R.id.ivDialogAboutInstagram)
                val ivTwitter = dialog.findViewById<ImageView>(R.id.ivDialogAboutTwitter)
                ivLinkedIn?.setOnClickListener {
                    try {
                        startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                "linkedin://in/eric-barrero".toUri()
                            )
                        )
                    } catch (_: Exception) {
                        startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                "https://www.linkedin.com/in/eric-barrero".toUri()
                            )
                        )
                    }
                }
                ivInstagram?.setOnClickListener {
                    val intentInstagram = Intent(
                        Intent.ACTION_VIEW,
                        "http://instagram.com/_u/adversegecko3".toUri()
                    )
                    intentInstagram.setPackage("com.instagram.android")
                    try {
                        startActivity(intentInstagram)
                    } catch (_: ActivityNotFoundException) {
                        startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                "http://instagram.com/adversegecko3".toUri()
                            )
                        )
                    }
                }
                ivTwitter?.setOnClickListener {
                    try {
                        startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                "twitter://user?screen_name=adversegecko3".toUri()
                            )
                        )
                    } catch (_: Exception) {
                        startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                "https://twitter.com/#!/adversegecko3".toUri()
                            )
                        )
                    }
                }

                // Show the dialog
                dialog.show()
                false
            }
        pCredits!!.onPreferenceClickListener =
            Preference.OnPreferenceClickListener {
                // Create dialog to confirm the dismiss
                val builder = AlertDialog.Builder(requireActivity(), R.style.CustomAlertDialog)
                val inflater = requireActivity().layoutInflater
                val dialogView = inflater.inflate(R.layout.dialog_credits, null)
                builder.setView(dialogView)
                builder.setNeutralButton(getString(R.string.CLOSE)) { dialogInterface, _ ->
                    dialogInterface.dismiss()
                }.create()
                val dialog = builder.show()
                dialog.setCustomButtonStyle()

                // Show the dialog
                dialog.show()
                false
            }
    }

    private fun showPermissionRationaleDialog(title: String, message: String, permission: String) {
        AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog) // Use your custom style
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(getString(R.string.YES)) { _, _ ->
                // User acknowledged rationale, now request the permission via the launcher
                requestPermissionLauncher.launch(permission)
            }
            .setNegativeButton(getString(R.string.NO)) { dialog, _ ->
                dialog.dismiss()
                // Ensure the switch remains off if they cancel the rationale
                spAlert?.isChecked = false
                mPrefs.setAlertEnabled(false)
            }
            .create()
            .apply {
                setCustomButtonStyle() // Your extension function if you have one
                show()
            }
    }

    private fun references() {
        lpCurrency = findPreference(Constants.PREF_CURRENCY)
        lpFilterOption = findPreference(Constants.PREF_FILTER_OPTION)
        lpFilterOrder = findPreference(Constants.PREF_FILTER_ORDER)
        lpItemsPage = findPreference(Constants.PREF_ITEMS_PAGE)
        spScrollOnPageChanged = findPreference(Constants.PREF_SCROLL_ON_PAGE_CHANGED)
        spAlert = findPreference(Constants.PREF_ALERT_ENABLED)
        pAlertTime = findPreference(Constants.PREF_ALERT_TIME)
        pInfoNotifications = findPreference(Constants.PREF_INFO_NOTIFICATIONS)
        spScheme = findPreference(Constants.PREF_SCHEME)
        pAboutMe = findPreference(Constants.PREF_ABOUT)
        pCredits = findPreference(Constants.PREF_CREDITS)
        pVersion = findPreference(Constants.PREF_VERSION)
    }

    private fun loadPreferences() {
        lpCurrency!!.value = mPrefs.getCurrency()
        spScheme!!.isChecked = mPrefs.getScheme()
        lpFilterOption!!.value = mPrefs.getFilterOption()
        lpFilterOrder!!.value = mPrefs.getFilterOrder()
        lpItemsPage!!.value = mPrefs.getItemsPerPage()
        spScrollOnPageChanged!!.isChecked = mPrefs.getScrollOnPageChanged()
        spAlert!!.isChecked = mPrefs.getAlertEnabled()
        pAlertTime!!.summary = mPrefs.getAlertTime()
        pVersion!!.summary = BuildConfig.VERSION_NAME
    }

    override fun onResume() {
        super.onResume()
        preferenceScreen
            .sharedPreferences!!
            .registerOnSharedPreferenceChangeListener(preferenceChangeListener)
    }

    override fun onPause() {
        super.onPause()
        preferenceScreen
            .sharedPreferences!!
            .unregisterOnSharedPreferenceChangeListener(preferenceChangeListener)
    }
}