package com.raktavahini.utils

object Constants {
    // Replace with your Render backend URL after deployment
    const val BASE_URL = "https://rakta-backend-0g5t.onrender.com/"

    // For local development, use:
    // const val BASE_URL = "http://10.0.2.2:3000/" // Android emulator → localhost
    // const val BASE_URL = "http://192.168.x.x:3000/" // Physical device → your IP

    const val PREF_NAME = "rakta_vahini_prefs"
    const val PREF_DONOR_ID = "donor_id"
    const val PREF_DONOR_NAME = "donor_name"
    const val PREF_DONOR_PHONE = "donor_phone"
    const val PREF_DONOR_BLOOD_GROUP = "donor_blood_group"
    const val PREF_IS_LOGGED_IN = "is_logged_in"

    const val LOCATION_PERMISSION_REQUEST = 1001
    const val PHONE_PERMISSION_REQUEST = 1002

    const val DEFAULT_RADIUS = 10.0
    const val ELIGIBILITY_DAYS = 90
}
