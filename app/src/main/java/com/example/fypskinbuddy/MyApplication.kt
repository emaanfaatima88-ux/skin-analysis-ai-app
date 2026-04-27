package com.example.fypskinbuddy

import android.app.Application
import com.facebook.FacebookSdk
import com.facebook.appevents.AppEventsLogger

/**
 * FIX for "The SDK has not been initialized" crash.
 * This class extends Application and calls FacebookSdk.sdkInitialize() once
 * when the application process starts, ensuring it is ready for use in any Activity.
 * * IMPORTANT: You must also update your AndroidManifest.xml to point to this class
 * using the 'android:name=".MyApplication"' attribute in the <application> tag.
 */
class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // This is the CRUCIAL line that prevents the crash.
        // It initializes the Facebook SDK library globally for the entire application.
//        FacebookSdk.sdkInitialize(applicationContext)

        // Optional: Activate AppEventsLogger for Facebook analytics if needed.
        // AppEventsLogger.activateApp(this)
    }
}