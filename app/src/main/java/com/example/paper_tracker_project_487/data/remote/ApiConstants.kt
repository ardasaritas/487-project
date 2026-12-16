package com.example.paper_tracker_project_487.data.remote

// Addresses used by Retrofit. Same idea as Constants.kt in the WEEK13 Retrofit examples.
object ApiConstants {
    // Retrofit needs the base URL to end with "/", otherwise it throws "baseUrl must end in /"
    const val BASE_URL = "https://api.jsonbin.io/"

    // ID of our public bin. The bin is public, so no API key is shipped inside the APK.
    const val PAPERS_BIN_ID = "6b2296011b791d55a1f81815"
}
