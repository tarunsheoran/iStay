package com.tarun.istay

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Starts Hilt when the app launches. Hilt can then create and share
// objects like the database across the whole app.
@HiltAndroidApp
class IStayApp : Application()